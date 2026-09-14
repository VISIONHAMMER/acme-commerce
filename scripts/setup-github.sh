#!/usr/bin/env bash
# One-off GitHub setup for this repository. Run it once after creating the repo.
#
# Adds a ruleset to main that:
#   - blocks direct pushes, force pushes and deletion (changes go through pull requests);
#   - requires 1 approval, including the code owners listed in .github/CODEOWNERS;
#   - requires the Build, Tests and Security scan checks to pass.
# Repository admins may merge a pull request that does not meet the rules, but
# cannot push to main directly.
#
# Usage: scripts/setup-github.sh [owner/repo]   (needs gh with admin rights)
set -euo pipefail

repo=${1:-$(gh repo view --json nameWithOwner --jq .nameWithOwner)}
name="Protect main"

ruleset=$(cat <<'JSON'
{
  "name": "Protect main",
  "target": "branch",
  "enforcement": "active",
  "conditions": { "ref_name": { "include": ["refs/heads/main"], "exclude": [] } },
  "bypass_actors": [
    { "actor_type": "RepositoryRole", "actor_id": 5, "bypass_mode": "pull_request" }
  ],
  "rules": [
    { "type": "deletion" },
    { "type": "non_fast_forward" },
    {
      "type": "pull_request",
      "parameters": {
        "required_approving_review_count": 1,
        "require_code_owner_review": true,
        "dismiss_stale_reviews_on_push": true,
        "require_last_push_approval": false,
        "required_review_thread_resolution": false
      }
    },
    {
      "type": "required_status_checks",
      "parameters": {
        "strict_required_status_checks_policy": true,
        "required_status_checks": [
          { "context": "Build" },
          { "context": "Tests" },
          { "context": "Security scan" }
        ]
      }
    }
  ]
}
JSON
)

existing=$(gh api "repos/$repo/rulesets" --jq ".[] | select(.name == \"$name\") | .id")
if [[ -n "$existing" ]]; then
  gh api --method PUT "repos/$repo/rulesets/$existing" --input - <<<"$ruleset" >/dev/null
  echo "Updated ruleset \"$name\" on $repo"
else
  gh api --method POST "repos/$repo/rulesets" --input - <<<"$ruleset" >/dev/null
  echo "Created ruleset \"$name\" on $repo"
fi

echo "Code owners are read from .github/CODEOWNERS; check it for errors at:"
echo "  https://github.com/$repo/blob/main/.github/CODEOWNERS"
