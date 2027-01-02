#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TEST_FLOCI=true ./package.sh
compose=(docker compose -f local/compose.yaml)
cleanup() {
  local rc=$?
  if (( rc != 0 )); then "${compose[@]}" logs --tail=80 floci || true; fi
  if [[ -f local/.stack/terraform.tfstate ]]; then
    local/floci.sh destroy -auto-approve || rc=1
  fi
  "${compose[@]}" down -v || rc=1
  exit "$rc"
}
trap cleanup EXIT
"${compose[@]}" up -d
curl -fsS --retry 20 --retry-delay 2 --retry-all-errors --max-time 5 http://127.0.0.1:4566/_floci/health
python3 local/events_test.py
local/floci.sh init
local/floci.sh validate
local/floci.sh apply -auto-approve
python3 local/lambda_test.py
