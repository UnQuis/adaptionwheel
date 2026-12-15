#!/bin/bash
# usage: run-all.sh <list-file> ; each line: TAG WORKDIR
set -u
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "${SMOKE_WORKDIR:-/mnt/Barracuda/tmp/opencode/smoke}"
while IFS=' ' read -r tag wd; do
  [ -z "$tag" ] && continue
  case "$tag" in \#*) continue;; esac
  echo "======== $tag ========"
  python3 -u smoke.py --workdir "$wd" --tag "$tag" --stage all --display :92 --join-timeout 240 > "logs/$tag-driver.out" 2>&1
  rc=$?
  echo "$tag exit=$rc"
done < "$1"
