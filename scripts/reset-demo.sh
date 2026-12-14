#!/usr/bin/env bash
# Prepares a pull request that brings main back to the demo-baseline tag.
#
# Creates a branch from main, makes its files identical to demo-baseline
# (restoring changed files and removing files added since) and commits.
# Nothing is force-pushed: the branch is merged through a normal pull request.
#
# Usage: scripts/reset-demo.sh          create the branch and commit locally
#        scripts/reset-demo.sh --push   also push it and open the pull request (needs gh)
set -euo pipefail

BASELINE=demo-baseline
push=false
[[ "${1:-}" == "--push" ]] && push=true

die() { echo "reset-demo: $*" >&2; exit 1; }

cd "$(git rev-parse --show-toplevel)"
[[ -z "$(git status --porcelain)" ]] || die "the working tree has uncommitted changes; commit or stash them first"

base=main
if git remote get-url origin >/dev/null 2>&1; then
  git fetch --quiet origin main
  git fetch --quiet origin "refs/tags/$BASELINE:refs/tags/$BASELINE" 2>/dev/null || true
  base=origin/main
fi
git rev-parse --quiet --verify "refs/tags/$BASELINE" >/dev/null || die "tag $BASELINE not found"

if git diff --quiet "$base" "$BASELINE" --; then
  echo "main already matches $BASELINE; nothing to do."
  exit 0
fi

branch="chore/reset-demo-$(date +%Y%m%d-%H%M%S)"
git switch --quiet -c "$branch" "$base"
git read-tree --reset -u "$BASELINE"
git commit --quiet -m "chore: reset demo environment to $BASELINE"

echo "Created $branch with these changes:"
git diff --stat "$base" HEAD

if $push; then
  git push --quiet -u origin "$branch"
  gh pr create --base main --head "$branch" \
    --title "chore: reset demo environment" \
    --body "Restores every file to the \`$BASELINE\` tag."
else
  echo
  echo "Next: git push -u origin $branch && gh pr create --base main --fill"
fi
