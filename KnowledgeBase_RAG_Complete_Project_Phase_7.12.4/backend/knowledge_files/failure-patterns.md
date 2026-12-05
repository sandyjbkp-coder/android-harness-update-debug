# Failure Patterns Knowledge Base

Documented failure patterns with taxonomy, root causes, and verified fixes.
Used by the self-healing loop for pattern matching and fix suggestion.

## Pattern Format
```
## PATTERN-<ID>: <Name>
**Signature**: <command pattern> + <error pattern>
**Classification**: <1 of 12 types>
**Frequency**: <HIGH/MEDIUM/LOW>
**Root Causes**: ≥2 hypotheses
**Verified Fixes**: <fix commands>
**Success Rate**: <percentage>
**Last Seen**: <ISO8601>
```

---

## PATTERN-001: Permission Denied on Script Execution
**Signature**: `./script.sh` + `Permission denied` or `bad interpreter`
**Classification**: PERMISSION / WRONG_SYNTAX
**Frequency**: HIGH
**Root Causes**:
1. Script lacks execute bit (`chmod +x`)
2. Wrong shebang (`#!/bin/bash` vs `#!/system/bin/sh`)
3. SELinux blocking execution from app data directory
4. Filesystem mounted noexec
**Verified Fixes**:
```sh
chmod +x script.sh
# Fix shebang
sed -i '1s|.*|#!/system/bin/sh|' script.sh
# Or run with explicit interpreter
bash script.sh
# Check mount options
mount | grep $(dirname $(readlink -f script.sh))
```
**Success Rate**: 95%
**Last Seen**: 2025-01-15T10:30:00Z

---

## PATTERN-002: Command Not Found in PATH
**Signature**: `<command>` + `command not found` or `not found`
**Classification**: WRONG_PATH / MISSING_DEPENDENCY
**Frequency**: HIGH
**Root Causes**:
1. Tool not installed (needs `pkg_install`)
2. Tool installed but not in PATH
3. Wrong binary name (e.g., `python` vs `python3`)
4. Root vs app tier PATH difference
**Verified Fixes**:
```sh
# Find actual location
find / -name "<command>" 2>/dev/null | head -5
which <command> || type <command>
# Install if missing
pkg_install <package>
# Use absolute path
/data/.../linux/bin/<command>
# Check tier
echo $PATH
```
**Success Rate**: 90%
**Last Seen**: 2025-01-14T15:22:00Z

---

## PATTERN-003: GitHub API Rate Limited (429)
**Signature**: `gh api` or `curl github.com` + `429` or `rate limit`
**Classification**: RATE_LIMIT
**Frequency**: MEDIUM
**Root Causes**:
1. Too many requests in time window
2. Unauthenticated requests (lower limit)
3. Concurrent sessions sharing token
4. No retry-after handling
**Verified Fixes**:
```sh
# Wait for reset (parse headers)
retry_after=$(curl -I -s https://api.github.com | grep -i retry-after | cut -d' ' -f2)
sleep $((retry_after + 1))
# Use authenticated requests
gh auth status
# Reduce frequency
sleep 2  # between calls
# Use conditional requests (ETag/If-None-Match)
```
**Success Rate**: 85%
**Last Seen**: 2025-01-13T09:15:00Z

---

## PATTERN-004: Network Timeout / Connection Failed
**Signature**: `curl`, `wget`, `git clone` + `timeout` or `connection refused` or `network unreachable`
**Classification**: NETWORK / TIMEOUT
**Frequency**: MEDIUM
**Root Causes**:
1. No internet connectivity
2. Firewall/proxy blocking
3. DNS resolution failure
4. Server-side timeout
5. IPv6 vs IPv4 mismatch
**Verified Fixes**:
```sh
# Increase timeout
curl --max-time 60 --connect-timeout 10
# Use IPv4 explicitly
curl -4 https://...
# Check connectivity
ping -c 3 8.8.8.8
# Use local mirror
git config --global url."https://github.com/".insteadOf git://github.com/
# Retry with backoff
for i in 1 2 4; do cmd && break || sleep $i; done
```
**Success Rate**: 80%
**Last Seen**: 2025-01-12T14:45:00Z

---

## PATTERN-005: Gradle Build Failed - Missing SDK/NDK
**Signature**: `./gradlew build` + `SDK location not found` or `NDK not configured`
**Classification**: CONFIGURATION / MISSING_DEPENDENCY
**Frequency**: MEDIUM
**Root Causes**:
1. `local.properties` missing or wrong
2. ANDROID_HOME not set
3. SDK/NDK not installed
4. Version mismatch
**Verified Fixes**:
```sh
# Create local.properties
echo "sdk.dir=/path/to/android/sdk" > local.properties
echo "ndk.dir=/path/to/android/ndk" >> local.properties
# Set environment
export ANDROID_HOME=/path/to/sdk
export ANDROID_NDK_HOME=/path/to/ndk
# Install via sdkmanager
sdkmanager "platforms;android-34" "ndk;26.1.10909125"
# Use Gradle wrapper with correct version
./gradlew --version
```
**Success Rate**: 88%
**Last Seen**: 2025-01-11T11:20:00Z

---

## PATTERN-006: Root Access Denied / su Failed
**Signature**: `su -c "cmd"` + `permission denied` or `not found` or `1`
**Classification**: PERMISSION / PERMANENT
**Frequency**: HIGH (on non-rooted devices)
**Root Causes**:
1. Device not rooted (no KernelSU/Magisk)
2. Root not granted to this app
3. Wrong su binary path
4. KernelSU daemon not running
5. SELinux enforcing blocking
**Verified Fixes**:
```sh
# Check what's available
ls -la /system/bin/su /system/bin/magisk /system/xbin/su
# Test each
/system/bin/su -c "id"
/system/bin/magisk -c "id"
# Check KernelSU
ls -la /data/adb/ksu/
# Check Magisk
ls -la /data/adb/magisk/
# Grant root in Settings → Terminal
# Check SELinux
getenforce
# If no root: run in app tier only
```
**Success Rate**: 60% (depends on device root status)
**Last Seen**: 2025-01-10T16:00:00Z

---

## PATTERN-007: Python ModuleNotFoundError
**Signature**: `python3 -c "import x"` + `ModuleNotFoundError: No module named 'x'`
**Classification**: MISSING_DEPENDENCY
**Frequency**: MEDIUM
**Root Causes**:
1. Package not installed
2. Wrong Python environment
3. Package installed for different Python version
4. PATH issue with pip
**Verified Fixes**:
```sh
# Install with pip
python3 -m pip install <package>
# Or use pkg_install if available
pkg_install python3-<package>
# Check Python path
python3 -c "import sys; print('\n'.join(sys.path))"
# Check pip list
python3 -m pip list | grep <package>
# Use virtual environment
python3 -m venv venv && source venv/bin/activate
```
**Success Rate**: 92%
**Last Seen**: 2025-01-09T13:30:00Z

---

## PATTERN-008: JSON Parse Error / Invalid JSON
**Signature**: `jq`, `python -m json.tool` + `parse error` or `Expecting value`
**Classification**: VALIDATION / WRONG_SYNTAX
**Frequency**: LOW
**Root Causes**:
1. Output not actually JSON (HTML error page)
2. Truncated output
3. Multiple JSON objects concatenated
4. BOM or encoding issues
**Verified Fixes**:
```sh
# Validate first
curl -s ... | head -c 500
# Use jq with error output
jq . 2>&1 || echo "Invalid JSON"
# Fix truncated
curl -s ... | jq -R 'fromjson? // .'
# Handle multiple objects
jq -s .
# Check content-type
curl -I ... | grep content-type
```
**Success Rate**: 85%
**Last Seen**: 2025-01-08T10:00:00Z

---

## PATTERN-009: Disk Space Full / No Space Left
**Signature**: Any write + `No space left on device` or `ENOSPC`
**Classification**: PERMANENT / CONFIGURATION
**Frequency**: LOW
**Root Causes**:
1. Workspace full (logs, cache, builds)
2. Shared storage full
3. Temporary files not cleaned
4. Large files in .harness/
**Verified Fixes**:
```sh
# Check usage
df -h /storage/emulated/0/Android/data/com.androidharness.app.debug/files/workspace
# Clean logs
find .harness/logs -name "*.log" -mtime +7 -delete
find .harness/screenshots -name "*.jpg" -mtime +7 -delete
# Clean gradle cache
rm -rf ~/.gradle/caches/
# Clean npm cache
npm cache clean --force
# Check large files
du -sh * | sort -hr | head -20
```
**Success Rate**: 95%
**Last Seen**: 2025-01-07T12:00:00Z

---

## PATTERN-010: Shebang Bad Interpreter
**Signature**: `./script.sh` + `bad interpreter: No such file or directory`
**Classification**: WRONG_SYNTAX
**Frequency**: HIGH
**Root Causes**:
1. `#!/bin/bash` used (doesn't exist on Android)
2. `#!/usr/bin/env python` (env not in PATH)
3. Windows line endings (CRLF)
4. Path typo
**Verified Fixes**:
```sh
# Fix shebang for Android
sed -i '1s|#!/bin/bash|#!/system/bin/sh|' script.sh
sed -i '1s|#!/usr/bin/env python|#!/data/.../linux/bin/python3|' script.sh
# Or run with explicit interpreter
bash script.sh
python3 script.py
# Fix line endings
sed -i 's/\r$//' script.sh
dos2unix script.sh  # if available
```
**Success Rate**: 98%
**Last Seen**: 2025-01-06T09:45:00Z

---

## Index
| ID | Name | Classification | Frequency |
|----|------|----------------|-----------|
| 001 | Permission Denied on Script Execution | PERMISSION/WRONG_SYNTAX | HIGH |
| 002 | Command Not Found in PATH | WRONG_PATH/MISSING_DEPENDENCY | HIGH |
| 003 | GitHub API Rate Limited (429) | RATE_LIMIT | MEDIUM |
| 004 | Network Timeout / Connection Failed | NETWORK/TIMEOUT | MEDIUM |
| 005 | Gradle Build Failed - Missing SDK/NDK | CONFIGURATION/MISSING_DEPENDENCY | MEDIUM |
| 006 | Root Access Denied / su Failed | PERMISSION/PERMANENT | HIGH |
| 007 | Python ModuleNotFoundError | MISSING_DEPENDENCY | MEDIUM |
| 008 | JSON Parse Error / Invalid JSON | VALIDATION/WRONG_SYNTAX | LOW |
| 009 | Disk Space Full / No Space Left | PERMANENT/CONFIGURATION | LOW |
| 010 | Shebang Bad Interpreter | WRONG_SYNTAX | HIGH |

**Total Patterns**: 10
**Last Index Update**: 2025-01-15T10:30:00Z
