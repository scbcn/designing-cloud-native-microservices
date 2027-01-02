# Recover a failed preparation

In the [AWS sandbox](aws-deployment.md), check the dashboard for Lambda errors, duration and waiting messages. A stuck order alone does not identify the failing service.

```mermaid
flowchart TD
  A[Inspect failure and ticket] --> B{Still PLACED?}
  B -->|Yes| C[Repair route or handler]
  C --> D[Invoke preparation with same ID]
  D --> E[Verify stage and stock]
  B -->|Already advanced| E
  B -->|Unknown ticket| F[Keep message and investigate]
  E --> G[Remove matching failure only after confirmation]
```

1. Inspect the team queue from `terraform -chdir=terraform output -raw failure_queue_url`. It retains failed Pipe, EventBridge target and asynchronous Lambda deliveries for four days. A stream failure can contain only a stream reference. Resolve the ticket ID from the source record or order history.
2. Fix the cause first. Verify the account, region and ticket. With DynamoDB read and preparation invocation permission run `python3 local/recover.py TEAM TICKET --account ACCOUNT_ID`. For local Floci use `python3 local/recover.py local TICKET --floci`.
3. Recovery checks PLACED and invokes preparation without reserving stock again. Confirm the new stage before deleting only the matching message. Replaying a completed ticket cannot reopen it.

Inspect [the recovery script](../../local/recover.py). Returning to the original order request with a new ID would reserve ingredients again.
