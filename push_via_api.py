#!/usr/bin/env python3
import subprocess
import json
import base64
import urllib.request
import urllib.error
import sys
import os
import ssl
import hashlib

_SSL_CTX = ssl._create_unverified_context()

OWNER = "sandyjbkp-coder"
REPO = "android-harness-update-debug"
API = f"https://api.github.com/repos/{OWNER}/{REPO}"
TOKEN = os.environ.get("GITHUB_TOKEN", "")

HEADERS = {
    "Authorization": f"Bearer {TOKEN}",
    "Accept": "application/vnd.github+json",
    "User-Agent": "AndroidHarness-push-script",
}

def api(method, path, data=None, raw=False):
    url = f"{API}/{path.lstrip('/')}"
    body = None
    headers = dict(HEADERS)
    if data is not None:
        if raw:
            body = data
            headers["Content-Type"] = "application/json"
        else:
            body = json.dumps(data).encode()
            headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=body, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, context=_SSL_CTX) as resp:
            return resp.read()
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors="replace")
        print(f"API ERROR {method} {path}: {e.code} {body}", file=sys.stderr)
        raise

def get_local_files():
    exclude_dirs = {'.git', '.harness', '__pycache__', 'build', '.gradle'}
    exclude_files = {'.DS_Store', 'push_via_api.py', 'push_via_api2.py'}
    files = {}
    for root, dirs, filenames in os.walk('.'):
        dirs[:] = [d for d in dirs if d not in exclude_dirs]
        for fname in filenames:
            if fname in exclude_files:
                continue
            fpath = os.path.join(root, fname).replace('./', '')
            files[fpath] = fpath
    return files

def get_file_sha(path):
    with open(path, 'rb') as f:
        content = f.read()
    header = f"blob {len(content)}\0".encode()
    return hashlib.sha1(header + content).hexdigest()

def get_remote_files():
    tree_resp = api("GET", "/git/trees/main?recursive=1")
    tree_data = json.loads(tree_resp)
    files = {}
    for entry in tree_data.get('tree', []):
        if entry.get('type') == 'blob':
            files[entry['path']] = entry['sha']
    return files

def create_blob(path):
    with open(path, 'rb') as f:
        content = f.read()
    data = json.dumps({
        "content": base64.b64encode(content).decode(),
        "encoding": "base64"
    }).encode()
    return api("POST", "/git/blobs", data=data)

def create_tree(entries):
    data = json.dumps({"tree": entries}).encode()
    return api("POST", "/git/trees", data=data)

def create_commit(tree_sha, parent_sha, message):
    data = json.dumps({
        "message": message,
        "tree": tree_sha,
        "parents": [parent_sha]
    }).encode()
    return api("POST", "/git/commits", data=data)

def update_ref(ref, sha):
    data = json.dumps({"sha": sha, "force": True}).encode()
    return api("PATCH", f"/git/refs/heads/{ref}", data=data)

def main():
    print("Getting local files...")
    local_files = get_local_files()
    print(f"  {len(local_files)} files")

    print("Getting remote files...")
    remote_files = get_remote_files()
    print(f"  {len(remote_files)} files")

    to_upload = []
    for path, fpath in local_files.items():
        remote_sha = remote_files.get(path)
        local_sha = get_file_sha(fpath)
        if remote_sha != local_sha:
            to_upload.append((path, fpath, local_sha))

    print(f"  {len(to_upload)} files to upload")

    blob_map = {}
    for path, fpath, sha in to_upload:
        try:
            new_sha = create_blob(fpath)
            blob_map[path] = new_sha
            print(f"  uploaded: {path}")
        except Exception as e:
            print(f"  FAILED: {path}: {e}")

    tree_entries = []
    for path, fpath in local_files.items():
        if path in blob_map:
            tree_entries.append({"path": path, "mode": "100644", "type": "blob", "sha": blob_map[path]})
        else:
            tree_entries.append({"path": path, "mode": "100644", "type": "blob", "sha": get_file_sha(fpath)})

    tree_entries.sort(key=lambda e: e["path"])

    print(f"Creating tree with {len(tree_entries)} entries...")
    tree_sha = create_tree(tree_entries)
    print(f"  Tree SHA: {tree_sha}")

    ref_resp = api("GET", "/git/refs/heads/main")
    parent_sha = json.loads(ref_resp)["object"]["sha"]
    print(f"  Parent SHA: {parent_sha}")

    message = "Update project"
    print(f"  Commit message: {message[:80]}")

    print("Creating commit...")
    commit_sha = create_commit(tree_sha, parent_sha, message)
    print(f"  Commit SHA: {commit_sha}")

    print("Updating ref...")
    update_ref("main", commit_sha)
    print("  Done!")

if __name__ == "__main__":
    main()
