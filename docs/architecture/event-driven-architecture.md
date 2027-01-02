# What starts preparation?

An event tells another part of the system that something happened. Here the saved order triggers preparation. The waiter still has to confirm delivery.

```mermaid
sequenceDiagram
  participant Staff
  participant Counter
  participant DB as DynamoDB
  participant Pipe
  participant Bus as EventBridge
  participant Prep as Preparation
  Staff->>Counter: Submit A for two
  Counter->>DB: Save PLACED and reserve two together
  DB-->>Counter: Committed
  Counter-->>Staff: 201
  DB-->>Pipe: New ticket inserted
  Pipe->>Bus: OrderCreated with ID A
  Bus->>Prep: Forward detail
  Prep->>DB: Change PLACED to PREPARING
  Staff->>Counter: Mark cup 1 and try delivery
  Counter-->>Staff: 409
  Staff->>Counter: Mark cup 2 and deliver
  Counter-->>Staff: DELIVERED
```

The stream and response can race after the write. [The pipe](../../terraform/events.tf) selects INSERT records whose new stage is PLACED. The rule passes the detail object, for example `{"id":"A"}`, to [Counter.Preparation](../../sources/coffeeshop/kata/src/main/java/bcn/Counter.java). Later updates do not start a new order. Replaying a start leaves an advanced ticket alone.

Try [the integration tests](../hands-on/integration-testing.md). If the ticket never advances, [inspect the failure path](../hands-on/monitoring-and-recovery.md). The [memory implementation](../../sources/coffeeshop/kata/src/main/java/bcn/Store.java) calls start during insertion, so that run cannot test event routing.
