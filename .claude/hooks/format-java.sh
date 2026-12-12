#!/bin/sh
# Claude Code PostToolUse hook (Write|Edit): formats the edited .java file with Spotless.
# Never blocks: if formatting fails, the git pre-commit hook and ./mvnw verify still catch it.

input=$(cat)
file=$(printf '%s' "$input" \
    | sed -n 's/.*"file_path"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' \
    | head -n 1 \
    | sed 's/\\\\/\\/g')

case "$file" in
    *.java) ;;
    *) exit 0 ;;
esac

# spotlessFiles takes regexes matched against absolute paths (\ on Windows, / elsewhere).
pattern=".*$(printf '%s' "$file" \
    | tr '\\' '/' \
    | sed -e 's#^[A-Za-z]:##' -e 's#[^A-Za-z0-9_/-]#\\&#g' -e 's#/#[\\\\/]#g')"

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
./mvnw -q spotless:apply "-DspotlessFiles=$pattern" >/dev/null 2>&1
exit 0
