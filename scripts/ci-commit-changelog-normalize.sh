#!/usr/bin/env bash
# Collapse MD012 blanks in CHANGELOG.md and fold the fix into the tip commit when
# that tip is Release Please / a prior normalize — so cuts do not leave a permanent
# `chore(changelog): collapse consecutive blank lines` tip on release/main/dev.
# https://github.com/googleapis/release-please/issues/2085
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

CHANGELOG="${1:-CHANGELOG.md}"
python3 "$ROOT/scripts/normalize-changelog-blanks.py" "$CHANGELOG"

if git diff --quiet -- "$CHANGELOG"; then
  echo "CHANGELOG already clean"
  exit 0
fi

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add -- "$CHANGELOG"

TIP_SUBJECT="$(git log -1 --format=%s)"
TIP_EMAIL="$(git log -1 --format=%ae)"
NORMALIZE_SUBJECT="chore(changelog): collapse consecutive blank lines"

amend_tip() {
  # Keep author/date of the tip (usually the release-please commit).
  git commit --amend --no-edit --no-verify
}

if [ "$TIP_SUBJECT" = "$NORMALIZE_SUBJECT" ]; then
  # Prior normalize tip: soft-reset and amend into its parent (chore(release): …).
  if ! git rev-parse --verify HEAD^ >/dev/null 2>&1; then
    echo "::error::Normalize tip has no parent; refusing orphan amend."
    exit 1
  fi
  git reset --soft HEAD^
  amend_tip
  echo "Folded CHANGELOG normalize into $(git log -1 --oneline)"
elif [[ "$TIP_SUBJECT" == chore\(release\):* ]] \
  || [[ "$TIP_EMAIL" == *github-actions\[bot\]* ]]; then
  amend_tip
  echo "Amended CHANGELOG normalize into $(git log -1 --oneline)"
else
  git commit --no-verify -m "$NORMALIZE_SUBJECT"
  echo "Created standalone normalize commit $(git log -1 --oneline)"
fi
