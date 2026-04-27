#!/usr/bin/env bash
# Generates steady storefront traffic through the API gateway: browse the
# catalog, sign in and place orders. With FAULTS=on it also orders the
# partner-only gift card, which exercises a known billing bug.
#
# Usage: scripts/traffic.sh            (settings from .env)
#        FAULTS=on TRAFFIC_DURATION_SECONDS=120 scripts/traffic.sh
set -euo pipefail

cd "$(dirname "$0")/.."

# Values already set in the environment win over .env.
faults_override=${FAULTS-}
duration_override=${TRAFFIC_DURATION_SECONDS-}
if [[ -f .env ]]; then
  set -a
  # shellcheck disable=SC1091
  . ./.env
  set +a
fi
FAULTS=${faults_override:-${FAULTS:-off}}
DURATION=${duration_override:-${TRAFFIC_DURATION_SECONDS:-60}}
GATEWAY_URL=${GATEWAY_URL:-http://localhost:8080}
EMAIL=${AUTH_DEMO_EMAIL:-shopper@example.com}
PASSWORD=${AUTH_DEMO_PASSWORD:?set AUTH_DEMO_PASSWORD in .env}

SKUS=(ACME-MUG-01 ACME-TEE-02 ACME-CAP-03 ACME-BAG-04 ACME-BTL-05 ACME-NTB-06)
FAULTY_SKU=ACME-GIFT-1999

# Prints the HTTP status of a request; the body goes to the file in $body_file.
body_file=$(mktemp)
trap 'rm -f "$body_file"' EXIT
call() {
  curl -s -o "$body_file" -w '%{http_code}' --max-time 10 "$@" || echo 000
}

login() {
  local status
  status=$(call -X POST "$GATEWAY_URL/api/auth/login" -H 'Content-Type: application/json' \
    -d "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}")
  if [[ "$status" != 200 ]]; then
    echo "login failed with HTTP $status (is the stack up? is AUTH_DEMO_PASSWORD right?)" >&2
    exit 1
  fi
  sed -E 's/.*"token":"([^"]+)".*/\1/' "$body_file"
}

random_items() {
  local count=$((RANDOM % 3 + 1)) items="" i sku
  for ((i = 0; i < count; i++)); do
    sku=${SKUS[$((RANDOM % ${#SKUS[@]}))]}
    items+="${items:+,}{\"sku\":\"$sku\",\"quantity\":$((RANDOM % 3 + 1))}"
  done
  echo "[$items]"
}

place_order() {
  call -X POST "$GATEWAY_URL/api/orders" -H 'Content-Type: application/json' \
    -H "Authorization: Bearer $1" -d "{\"items\":$2}"
}

token=$(login)
echo "Sending traffic to $GATEWAY_URL for ${DURATION}s (FAULTS=$FAULTS)"

ok=0 failed=0 faults=0 iteration=0
end=$((SECONDS + DURATION))
while ((SECONDS < end)); do
  iteration=$((iteration + 1))

  status=$(call "$GATEWAY_URL/api/inventory")
  if [[ "$status" == 200 ]]; then ok=$((ok + 1)); else failed=$((failed + 1)); echo "inventory: HTTP $status" >&2; fi

  status=$(place_order "$token" "$(random_items)")
  if [[ "$status" == 201 ]]; then ok=$((ok + 1)); else failed=$((failed + 1)); echo "order: HTTP $status" >&2; fi

  if [[ "$FAULTS" == on && $((iteration % 4)) -eq 0 ]]; then
    status=$(place_order "$token" "[{\"sku\":\"$FAULTY_SKU\",\"quantity\":1}]")
    faults=$((faults + 1))
    echo "fault: ordered $FAULTY_SKU -> HTTP $status"
  fi

  sleep 1
done

echo "Done: $ok successful requests, $failed unexpected failures, $faults fault requests."
((failed == 0))
