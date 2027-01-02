"""Invoke the packaged Lambda through Floci and wait for real asynchronous preparation."""
import json
import time
import uuid
import boto3

client = boto3.client("lambda", region_name="eu-west-1", endpoint_url="http://127.0.0.1:4566",
                      aws_access_key_id="test", aws_secret_access_key="test")


def call(method, path, body=None, status=200):
    event = {"rawPath": path, "requestContext":{"http":{"method":method}}, "body":json.dumps(body)}
    response = client.invoke(FunctionName="cafe-local-counter", Payload=json.dumps(event).encode())
    data = json.load(response["Payload"])
    assert data.get("statusCode") == status, data
    return json.loads(data["body"])


ticket = uuid.uuid4().hex
order = {"table":7, "quantity":2, "id":ticket}
stock = call("GET", "/inventory")["quantity"]
call("PUT", "/inventory", {"expected":stock, "quantity":10})
assert call("POST", "/order", order, 201)["stage"] == "PLACED"
call("POST", "/order", order, 201)
assert call("GET", "/inventory")["quantity"] == 8
for _ in range(60):
    if call("GET", "/order/" + ticket)["stage"] == "PREPARING":
        break
    time.sleep(2)
else:
    raise RuntimeError("OrderCreated never started preparation")
call("PUT", f"/coffee/{ticket}/1")
call("PUT", f"/order/{ticket}/deliver", status=409)
call("PUT", f"/coffee/{ticket}/2")
assert call("PUT", f"/order/{ticket}/deliver")["stage"] == "DELIVERED"
