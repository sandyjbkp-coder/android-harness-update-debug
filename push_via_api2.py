import os, base64, json, sys

# Read GitHub token
with open('/data/user/0/com.androidharness.app.debug/files/linux/home/.gh-token') as f:
    TOKEN = f.read().strip()

REPO = "sandyjbkp-coder/android-harness-update-debug"
HEADERS = {
    "Authorization": f"token {TOKEN}",
    "Accept": "application/vnd.github.v3+json"
}

# Current main SHA from previous step
main_sha = "86cc807399d6b871893db7dac793c58cd45054b6"

# Get current tree
import urllib.request
req = urllib.request.Request(f"https://api.github.com/repos/{REPO}/git/trees/{main_sha}?recursive=1", headers=HEADERS)
with urllib.request.urlopen(req) as resp:
    tree_data = json.load(resp)

# Blob SHAs from previous step
blob_shas = {
    "KnowledgeBase_RAG_Complete_Project_Phase_7.12.4/backend/app/services/document_processor.py": "aa6c281615952f7858b3cf8280e51badbba4aed2",
    "KnowledgeBase_RAG_Complete_Project_Phase_7.12.4/backend/app/routers/query.py": "c2e3dac18e91a99e33aba6416eb347c37f4dbe06",
    "KnowledgeBase_RAG_Complete_Project_Phase_7.12.4/backend/app/routers/chat.py": "14f9f1d73921c401d7658a12c771eb9d16975167",
}

# Build new tree: replace the 3 files, keep everything else
new_tree = []
for entry in tree_data['tree']:
    path = entry['path']
    if path in blob_shas:
        new_tree.append({
            "path": path,
            "mode": entry['mode'],
            "type": "blob",
            "sha": blob_shas[path]
        })
    else:
        # Keep existing entry
        new_tree.append({
            "path": path,
            "mode": entry['mode'],
            "type": entry['type'],
            "sha": entry['sha']
        })

# Create new tree
tree_data_post = {"tree": new_tree, "base_tree": main_sha}
req = urllib.request.Request(
    f"https://api.github.com/repos/{REPO}/git/trees",
    data=json.dumps(tree_data_post).encode(),
    headers={**HEADERS, "Content-Type": "application/json"},
    method="POST"
)
with urllib.request.urlopen(req) as resp:
    new_tree_sha = json.load(resp)['sha']
    print(f"New tree SHA: {new_tree_sha}")

# Create new commit
commit_data = {
    "message": "feat: stabilize BM25 vocabulary cache (Phase 7.12.4 item 1)\n\n- Added get_fitted_embedder() with corpus-fingerprint cache in document_processor.py\n- Updated query.py and chat.py to use cached embedder\n- Stabilizes BM25 vocabulary across requests when corpus unchanged",
    "tree": new_tree_sha,
    "parents": [main_sha]
}
req = urllib.request.Request(
    f"https://api.github.com/repos/{REPO}/git/commits",
    data=json.dumps(commit_data).encode(),
    headers={**HEADERS, "Content-Type": "application/json"},
    method="POST"
)
with urllib.request.urlopen(req) as resp:
    new_commit_sha = json.load(resp)['sha']
    print(f"New commit SHA: {new_commit_sha}")

# Update main branch ref
ref_data = {
    "sha": new_commit_sha,
    "force": False
}
req = urllib.request.Request(
    f"https://api.github.com/repos/{REPO}/git/refs/heads/main",
    data=json.dumps(ref_data).encode(),
    headers={**HEADERS, "Content-Type": "application/json"},
    method="PATCH"
)
with urllib.request.urlopen(req) as resp:
    result = json.load(resp)
    print(f"Ref updated: {result}")

print("SUCCESS: Push complete via GitHub API")
