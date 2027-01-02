"""Re-drive one confirmed PLACED ticket. Never delete queue messages automatically."""
import argparse
import json
import os
import re
import boto3

parser = argparse.ArgumentParser()
parser.add_argument("team")
parser.add_argument("ticket")
parser.add_argument("--floci", action="store_true")
parser.add_argument("--account", help="Expected sandbox account ID. Required for AWS.")
args = parser.parse_args()
if not re.fullmatch("[a-z0-9-]{1,24}", args.team) or not re.fullmatch("[A-Za-z0-9_-]{1,48}", args.ticket):
    parser.error("Invalid team or ticket ID")
config = {"region_name": "eu-west-1" if args.floci else os.environ["AWS_REGION"]}
if args.floci:
    config.update(endpoint_url="http://127.0.0.1:4566", aws_access_key_id="test", aws_secret_access_key="test")
elif not args.account or boto3.client("sts", **config).get_caller_identity()["Account"] != args.account:
    parser.error("Supply the expected account ID for the active sandbox")
name = "cafe-" + args.team
db = boto3.client("dynamodb", **config)
def stage():
    row = db.get_item(TableName=name, Key={"pk":{"S":"order#" + args.ticket}}, ConsistentRead=True)
    return row.get("Item", {}).get("stage", {}).get("S", "UNKNOWN")
before = stage()
if before != "PLACED":
    raise SystemExit("No replay for " + before)
result = boto3.client("lambda", **config).invoke(FunctionName=name + "-preparation",
    Payload=json.dumps({"id":args.ticket}).encode())
if result.get("FunctionError") or stage() not in ("PREPARING", "READY", "DELIVERED"):
    raise SystemExit("Replay failed. Keep the queue message for investigation.")
print("Preparation confirmed. Verify the associated message before acknowledging it.")
