#!/bin/bash
#
# Prints the CHANGELOG.md section of one version, without its heading. Fails when
# the section is missing or empty.
#
#   .github/scripts/release-notes.sh 0.5.0

set -euo pipefail
cd "$(dirname "$0")/../.."

section=${1:?usage: .github/scripts/release-notes.sh <version>}
notes=$(awk -v section="$section" '
  /^## / { inside = ($2 == section); next }
  inside && (started || NF) { started = 1; print }
' CHANGELOG.md)

if [ -z "$notes" ]; then
  echo "error: CHANGELOG.md has no notes for $section" >&2
  exit 1
fi
printf '%s\n' "$notes"
