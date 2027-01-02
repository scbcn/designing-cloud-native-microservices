"""Run one ticket through the local server or a team's IAM-protected sandbox."""
import argparse
import json
import os
import re
import time
import urllib.error
import urllib.request
import uuid

parser = argparse.ArgumentParser()
parser.add_argument("--team", help="AWS sandbox team name. Omit for localhost.")
team = parser.parse_args().team
endpoint = "http://127.0.0.1:8080"
if team:
    import boto3
    from botocore.auth import SigV4Auth
    from botocore.awsrequest import AWSRequest
    region = os.environ["AWS_REGION"]
    session = boto3.Session(region_name=region)
    endpoint = session.client("ssm").get_parameter(Name=f"/cafe-{team}/counter-url")["Parameter"]["Value"]
    if not re.fullmatch(r"https://[a-z0-9]+\.execute-api\." + re.escape(region) + r"\.amazonaws\.com", endpoint):
        raise ValueError("Unexpected API Gateway endpoint")


def call(method, path, body=None, expected=200):
    url = endpoint + path
    data = json.dumps(body).encode() if body is not None else b""
    headers = {"Content-Type": "application/json"}
    if team:
        request = AWSRequest(method=method, url=url, data=data, headers=headers)
        creds = session.get_credentials().get_frozen_credentials()
        SigV4Auth(creds, "execute-api", region).add_auth(request)
        headers = dict(request.headers)
    req = urllib.request.Request(url, data=data or None, headers=headers, method=method)
    try:
        response = urllib.request.urlopen(req, timeout=35)
    except urllib.error.HTTPError as error:
        response = error
    with response:
        payload = response.read().decode()
        print(method, path, response.status, payload)
        if response.status != expected:
            raise RuntimeError(f"Expected HTTP {expected}")
        return json.loads(payload)


stock = call("GET", "/inventory")["quantity"]
if stock < 2:
    stock = call("PUT", "/inventory", {"expected": stock, "quantity": 10})["quantity"]
ticket = uuid.uuid4().hex[:12]
order = {"table": 7, "quantity": 2, "id": ticket}
call("POST", "/order", order, 201)
call("POST", "/order", order, 201)
if call("GET", "/inventory")["quantity"] != stock - 2:
    raise RuntimeError("Unexpected reservation count")
path = "/order/" + ticket
for attempt in range(45):
    if call("GET", path)["stage"] == "PREPARING":
        break
    time.sleep(2)
else:
    raise RuntimeError("Check the stream, pipe, event rule and preparation function")
call("PUT", f"/coffee/{ticket}/1")
call("PUT", path + "/deliver", expected=409)
call("PUT", f"/coffee/{ticket}/2")
result = call("PUT", path + "/deliver")
if result["stage"] != "DELIVERED" or result["total"] != 5:
    raise RuntimeError("Unexpected delivery")
