"""Contract test on a disposable Floci instance. SQS observes the preparation input."""
from contextlib import ExitStack
import json
import time
import uuid
import boto3

def client(service):
    return boto3.client(service, endpoint_url="http://127.0.0.1:4566", region_name="eu-west-1",
                        aws_access_key_id="test", aws_secret_access_key="test")

db, bus, pipes, sqs = map(client, ["dynamodb", "events", "pipes", "sqs"])
name = "cafe-" + uuid.uuid4().hex[:10]
with ExitStack() as cleanup:
    db.create_table(TableName=name, BillingMode="PAY_PER_REQUEST",
                    KeySchema=[dict(AttributeName="pk", KeyType="HASH")],
                    AttributeDefinitions=[dict(AttributeName="pk", AttributeType="S")],
                    StreamSpecification=dict(StreamEnabled=True, StreamViewType="NEW_IMAGE"))
    cleanup.callback(db.delete_table, TableName=name)
    db.get_waiter("table_exists").wait(TableName=name, WaiterConfig={"Delay": 1})
    stream = db.describe_table(TableName=name)["Table"]["LatestStreamArn"]
    arn = bus.create_event_bus(Name=name)["EventBusArn"]
    cleanup.callback(bus.delete_event_bus, Name=name)
    url = sqs.create_queue(QueueName=name)["QueueUrl"]
    cleanup.callback(sqs.delete_queue, QueueUrl=url)
    queue = sqs.get_queue_attributes(QueueUrl=url, AttributeNames=["QueueArn"])["Attributes"]["QueueArn"]
    rule = dict(EventBusName=name, Name=name)
    bus.put_rule(**rule, EventPattern=json.dumps({"source":["workshop.cafe"], "detail-type":["OrderCreated"]}))
    cleanup.callback(bus.delete_rule, **rule)
    bus.put_targets(EventBusName=name, Rule=name, Targets=[dict(Id="observer", Arn=queue, InputPath="$.detail")])
    cleanup.callback(bus.remove_targets, EventBusName=name, Rule=name, Ids=["observer"])
    pattern = {"eventName":["INSERT"], "dynamodb":{"NewImage":{"stage":{"S":["PLACED"]}}}}
    pipes.create_pipe(Name=name, Source=stream, Target=arn,
        RoleArn="arn:aws:iam::000000000000:role/local-test",
        SourceParameters=dict(DynamoDBStreamParameters=dict(StartingPosition="TRIM_HORIZON", BatchSize=1),
                              FilterCriteria=dict(Filters=[dict(Pattern=json.dumps(pattern))])),
        TargetParameters=dict(InputTemplate='{"id": <$.dynamodb.NewImage.orderId.S>}',
                              EventBridgeEventBusParameters=dict(Source="workshop.cafe", DetailType="OrderCreated")))
    cleanup.callback(pipes.delete_pipe, Name=name)
    db.put_item(TableName=name, Item={"pk":{"S":"stock"},"available":{"N":"4"}})
    db.transact_write_items(TransactItems=[
        dict(Update=dict(TableName=name, Key={"pk":{"S":"stock"}}, UpdateExpression="SET available = :n",
                         ExpressionAttributeValues={":n":{"N":"2"}})),
        dict(Put=dict(TableName=name, Item={"pk":{"S":"order#t7"}, "orderId":{"S":"t7"}, "stage":{"S":"PLACED"}}))])
    for _ in range(30):
        messages = sqs.receive_message(QueueUrl=url, WaitTimeSeconds=1).get("Messages", [])
        if messages:
            assert json.loads(messages[0]["Body"]) == {"id":"t7"}, messages
            print("OrderCreated reached preparation with ticket t7")
            break
        time.sleep(0.25)
    else:
        raise RuntimeError("No matching OrderCreated event")
