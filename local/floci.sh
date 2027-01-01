#!/usr/bin/env bash
# Keep the emulator completely separate from any AWS state or credentials.
set -euo pipefail
cd "$(dirname "$0")/.."
case "${1:-}" in
  init|validate|plan|apply|destroy|output) ;;
  *) echo "Usage: $0 init|validate|plan|apply|destroy|output" >&2; exit 2 ;;
esac
dir=local/.stack
mkdir -p "$dir"
cp terraform/*.tf terraform/.terraform.lock.hcl terraform/cafe.zip "$dir/"
cp local/provider.tf.local "$dir/provider.tf"
exec env -i PATH="$PATH" HOME="$HOME" AWS_EC2_METADATA_DISABLED=true \
  AWS_CONFIG_FILE=/dev/null AWS_SHARED_CREDENTIALS_FILE=/dev/null \
  AWS_ACCESS_KEY_ID=test AWS_SECRET_ACCESS_KEY=test AWS_REGION=eu-west-1 \
  AWS_ENDPOINT_URL=http://127.0.0.1:4566 TF_VAR_team=local \
  terraform -chdir="$dir" "$@"
