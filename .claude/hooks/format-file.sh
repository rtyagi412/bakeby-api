#!/usr/bin/env bash
# PostToolUse hook (Edit|MultiEdit|Write). Formats the file Claude just changed, deterministically.
#  - *.java, pom.xml : Spotless (google-java-format / sortPom, versions pinned in pom.xml), this file only
#  - *.sql *.yml *.yaml *.properties *.sh *.json *.xml *.md : strip trailing whitespace
#    (not for .md), LF line endings, exactly one final newline
# Exit 2 = formatter failed (stderr goes back to Claude, e.g. a Java syntax error).
set -u
. "$(dirname "$0")/lib.sh"

input="$(cat)"
file="$(json_field "$input" "file_path")"
[ -z "$file" ] && exit 0
[ -f "$file" ] || exit 0

cd "${CLAUDE_PROJECT_DIR:-.}" 2>/dev/null || exit 0
norm="$(to_slashes "$file")"
name="${norm##*/}"

normalise_text() {
  local f="$1" strip_trailing="$2"
  # CRLF -> LF
  sed -i 's/\r$//' "$f"
  [ "$strip_trailing" = "yes" ] && sed -i 's/[[:space:]]*$//' "$f"
  # remove trailing blank lines, then ensure exactly one final newline
  if [ -s "$f" ]; then
    sed -i -e ':a' -e '/^\n*$/{$d;N;ba' -e '}' "$f"
    [ -n "$(tail -c1 "$f")" ] && printf '\n' >> "$f"
  fi
  return 0
}

case "$name" in
  *.java|pom.xml)
    [ -f pom.xml ] || exit 0
    if ! grep -q 'spotless-maven-plugin' pom.xml; then
      exit 0   # the Stop hook reports the missing plugin once per turn
    fi
    mvn="$(pick_mvn)"; [ -z "$mvn" ] && exit 0
    # Spotless matches spotlessFiles (regex) against absolute paths; match on the file name with
    # either separator so it works on Windows too.
    re=".*[\\\\/]$(printf '%s' "$name" | sed 's/[.[\*^$()+?{|]/\\&/g')"
    if ! out="$($mvn -q -B spotless:apply -DspotlessFiles="$re" 2>&1)"; then
      {
        echo "Formatting failed for $name (Spotless). Usually a syntax error. Fix it:"
        printf '%s\n' "$out" | grep -E '\[ERROR\]|error:' | head -20
      } >&2
      exit 2
    fi
    ;;
  *.md)
    normalise_text "$file" no ;;
  *.sql|*.yml|*.yaml|*.properties|*.sh|*.json|*.xml|*.txt|.gitignore|Dockerfile|*.dockerfile)
    normalise_text "$file" yes ;;
esac
exit 0
