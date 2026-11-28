#!/usr/bin/env bash
# Stop hook. When Claude finishes a turn that changed Java or Maven files,
# format them (Spotless, if configured) and compile. A compile failure is fed
# back to Claude (exit 2) so it fixes the error before handing back.
# Runs once per turn instead of after every edit, because Maven start-up is slow.
set -u

input="$(cat)"

# Avoid loops: if this Stop was triggered by a previous Stop hook, let it end.
if printf '%s' "$input" | tr -d ' \n' | grep -q '"stop_hook_active":true'; then
  exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-.}" 2>/dev/null || exit 0
[ -f pom.xml ] || exit 0
git rev-parse --git-dir >/dev/null 2>&1 || exit 0

changed="$( { git diff --name-only HEAD 2>/dev/null; git ls-files --others --exclude-standard; } \
  | grep -E '(\.java|pom\.xml)$' || true)"
[ -z "$changed" ] && exit 0

if [ -x ./mvnw ]; then mvn=./mvnw; elif command -v mvn >/dev/null 2>&1; then mvn=mvn; else exit 0; fi

goals="compile"
if grep -q 'spotless-maven-plugin' pom.xml; then
  goals="spotless:apply compile"
fi

log="$(mktemp 2>/dev/null || echo /tmp/bakeby-compile.log)"
if ! $mvn -q -B $goals >"$log" 2>&1; then
  {
    echo "Compile check failed after your changes ($mvn $goals). Fix these errors:"
    grep -E '\[ERROR\]' "$log" | head -40
  } >&2
  rm -f "$log"
  exit 2
fi
rm -f "$log"
exit 0
