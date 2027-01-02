# From a request to a delivered ticket

Start with the [C4 views](c4-model.md). Follow [one ticket](domain-model.md), then [trace the preparation event](event-driven-architecture.md). Read [the decisions](decisions/README.md) to compare trade-offs.

## Follow one ticket through Terraform

[![AWS café infrastructure with separate paths for requests, asynchronous preparation and failure recovery](cafe-infrastructure.svg)](cafe-infrastructure.svg)

1. **Accept the order.** [The AWS client](../../exercise.py) reads the endpoint from Systems Manager Parameter Store and signs its own API Gateway request. [The counter](../../terraform/main.tf) writes the ticket and reserves ingredients in one DynamoDB transaction. The dashed green route shows how [the Floci test](../../local/lambda_test.py) invokes that same handler directly in a separate local deployment.
2. **Start preparation.** Read the blue row from right to left. [The Pipe](../../terraform/events.tf) selects only inserted PLACED tickets. It sends the ticket ID to the team bus as OrderCreated. The rule passes the event detail to the preparation Lambda. The second DynamoDB symbol represents the same table. Updating the ticket cannot trigger a second insertion.
3. **Investigate a delay.** [CloudWatch](../../terraform/monitoring.tf) monitors all three functions and the failure queue. The red paths lead to [one SQS queue](../../terraform/recovery.tf). The Pipe and rule target each allow three retries, and asynchronous preparation allows two. A failed stream record may contain only a reference. Resolve the ID and [check the ticket before replay](../hands-on/monitoring-and-recovery.md).

The standalone quote Lambda is a separate exercise. The counter handles HTTP quotes itself. Terraform provisions the infrastructure, while the Java 25 handlers share the build from [package.sh](../../package.sh).

[Full-size editable SVG](cafe-infrastructure.svg) · [AWS service icons from AWS Icons for PlantUML](https://github.com/awslabs/aws-icons-for-plantuml/tree/e26e2c05daf8b6bc4c764669fc2be04c314ccb8c/dist)

## Where the code runs

```mermaid
flowchart TD
  Browser[Browser or exercise.py] --> Spring[Spring Boot on localhost]
  Spring --> Memory[MemoryStore]
  Test[Floci Lambda test] --> Counter[Counter Lambda]
  Client[AWS exercise.py] -->|Find endpoint| SSM[Parameter Store]
  Client -->|Signed HTTP| API[API Gateway]
  API --> Counter
  Counter --> Table[(DynamoDB)]
  Table -->|Stream| Pipe[EventBridge Pipe]
  Pipe --> Bus[EventBridge bus and rule]
  Bus --> Prep[Preparation Lambda]
  Prep --> Table
  Quote[Separate quote Lambda] --> Pricing[Quote calculation]
```

The two Lambda entry paths represent separate installations of the same Terraform configuration. [Floci](../hands-on/floci-deployment.md) targets a local emulator. The [AWS sandbox](../hands-on/aws-deployment.md) uses real services. The in-memory server needs neither. Its data disappears on exit.

Inspect [the entry points](../../sources/coffeeshop/kata/src/main/java/bcn/Cafe.java), [Terraform resources](../../terraform/main.tf) and [the local provider](../../local/provider.tf.local). [Back to the library](../README.md).
