#!/usr/bin/env bash
# Deterministic gate for the feature hand-off (no model involved).
# Usage: scripts/handoff-next.sh <changed file>...   (paths like docs/features/001-x/spec.md)
# Prints ONE line for the first file that triggers a next step:
#   STEP=spec  DIR=docs/features/001-x     accepted intent.md and no spec.md yet
#   STEP=plan  DIR=docs/features/001-x     approved spec.md (intent accepted) and no plan.md yet
#   STEP=ready DIR=docs/features/001-x     approved plan.md: a human starts /build-feature
#   STEP=none  REASON=...                  nothing to do
# Humans decide: a Status line must say accepted/approved (and not draft) before the next stage starts.
# Override the repo root for tests with HANDOFF_ROOT.
set -u

root="${HANDOFF_ROOT:-$(cd "$(dirname "$0")/.." && pwd)}"
cd "$root" || exit 1

# approved <file>: first line that mentions "status" says approved/accepted and not draft
approved() {
  local line
  line="$(grep -im1 'status' "$1" 2>/dev/null)" || return 1
  printf '%s' "$line" | grep -Eiq 'approved|accepted' && ! printf '%s' "$line" | grep -Eiq 'draft'
}

reason="no matching file changed"
for f in "$@"; do
  n="$(printf '%s' "$f" | sed 's#\\#/#g')"
  case "$n" in
    docs/features/*/intent.md|docs/features/*/spec.md|docs/features/*/plan.md) ;;
    *) continue ;;
  esac
  dir="$(dirname "$n")"
  base="$(basename "$n")"
  [ -f "$n" ] || { reason="$n was removed"; continue; }

  case "$base" in
    intent.md)
      if ! approved "$n"; then reason="$n is not accepted yet"; continue; fi
      if [ -f "$dir/spec.md" ]; then reason="$dir/spec.md already exists"; continue; fi
      echo "STEP=spec DIR=$dir"; exit 0 ;;
    spec.md)
      if ! approved "$n"; then reason="$n is not approved yet"; continue; fi
      if [ ! -f "$dir/intent.md" ] || ! approved "$dir/intent.md"; then reason="$dir/intent.md is missing or not accepted"; continue; fi
      if [ -f "$dir/plan.md" ]; then reason="$dir/plan.md already exists"; continue; fi
      echo "STEP=plan DIR=$dir"; exit 0 ;;
    plan.md)
      if ! approved "$n"; then reason="$n is not approved yet"; continue; fi
      echo "STEP=ready DIR=$dir"; exit 0 ;;
  esac
done

echo "STEP=none REASON=$reason"
