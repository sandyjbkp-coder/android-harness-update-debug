import os, base64, json, sys

# Read GitHub token
with open('/data/user/0/com.androidharness.app.debug/files/linux/home/.gh-token') as f:
    TOKEN = f.read().strip()

REPO = "sandyjbkp-coder/android-harness-update-debug"
HEADERS = {
    "Authorization": f"token {TOKEN}",
    "Accept": "application/vnd.github.v3+json"
}

# Get current commit SHA of main branch
import urllib.request
req = urllib.request.Request(f"https://api.github.com/repos/{REPO}/git/ref/heads/main", headers=HEADERS)
with urllib.request.urlopen(req) as resp:
    ref_data = json.load(resp)
    main_sha = ref_data['object']['sha']
    print(f"Current main SHA: {main_sha}")

# Get tree of current HEAD
req = urllib.request.Request(f"https://api.github.com/repos/{REPO}/git/trees/{main_sha}?recursive=1", headers=HEADERS)
with urllib.request.urlopen(req) as resp:
    tree_data = json.load(resp)
    print(f"Current tree has {len(tree_data.get('tree', []))} entries")

# Read local files to push
changed_files = [
    "KnowledgeBase_RAG_Complete_Project_Phase_7.12.4/backend/app/services/document_processor.py",
    "KnowledgeBase_RAG_Complete_Project_Phase_7.12.4/backend/app/routers/query.py",
    "KnowledgeBase_RAG_Complete_Project_Phase_7.12.4/backend/app/routers/chat.py",
]

# Create blobs
blob_shas = {}
for fpath in changed_files:
    full_path = f"/storage/emulated/0/Download/github-upload/{fpath}"
    with open(full_path, 'rb') as f:
        content = f.read()
    
    blob_data = {
        "content": base64.b64encode(content).decode('utf-8'),
        "encoding": "base64"
    }
    req = urllib.request.Request(
        f"https://api.github.com/repos/{REPO}/git/blobs",
        data=json.dumps(blob_data).encode(),
        headers={**HEADERS, "Content-Type": "application/json"},
        method="POST"
    )
    with urllib.request.urlopen(req) as resp:
        blob_shas[fpath] = json.load(resp)['sha']
        print(f"Created blob for {fpath}: {blob_shas[fpath]}")

print("Blobs created. Next: create tree, commit, update ref...")
