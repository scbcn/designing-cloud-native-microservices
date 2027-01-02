# From a request to a delivered ticket

Start with the [C4 views](c4-model.md). Follow [one ticket](domain-model.md), then [trace the preparation event](event-driven-architecture.md). Read [the decisions](decisions/README.md) to compare trade-offs.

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
