# Show one implementation after the design review

Only the presenter operates the laptop. Before the session, rehearse the [Floci lab](../hands-on/floci-deployment.md) on one disposable host. Prepare the bundle, start Floci, apply and verify the stack before the audience arrives. Keep the lab open for cleanup. Hide the architecture until every team has shared a decision. Do not project credentials or state files.

| Elapsed | Presenter | Teams |
| --- | --- | --- |
| 01:15–01:20 | Ask what happens if the same two-cup order arrives twice | Predict remaining portions and when the waiter may leave |
| 01:20–01:30 | Show the [infrastructure diagram](../architecture/cafe-infrastructure.svg). Follow the green entry and the blue return path | Match each job to a box on your sketch |
| 01:30–01:40 | Run the prepared demo below, then show the expected trace | Compare one outcome with your predictions |
| 01:40–01:45 | Ask what could leave a ticket waiting | Identify one failure and one trade-off |
| 01:45–01:55 | Compare context, containers and components | Locate the delivery decision |
| 01:55–02:00 | Collect one change and one untested target | Explain what evidence you still need |

From the repository root with the lab environment active, run the following against the prepared emulator.

```bash
python3 local/lambda_test.py && echo 'Delivered'
```

The test prints no intermediate responses. The slide is an expected trace. Only announce success if the command succeeds. It sends the same order twice, checks that ten portions became eight, polls for preparation and checks refusal after cup one (HTTP 409) and DELIVERED after cup two. It invokes the counter directly. It does not exercise signed HTTP, simulate a real outage, test duplicate cup taps or measure response time.

**Fallback** If setup or the run fails, label the walkthrough as a simulation. Draw ten portions, ticket A and two boxes on paper. Cross out two portions once, replay A, then tick one box at a time. Ask for the waiter’s decision after each tick. Use the [worked example](../architecture-kata/worked-example.md) for extra cases.

After the demo, even on failure, follow the [lab cleanup steps](../hands-on/floci-deployment.md). Confirm empty Terraform state and stop the disposable emulator.
