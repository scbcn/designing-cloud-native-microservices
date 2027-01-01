# Two Americanos, one café

Two independent workshops for Software Crafters Barcelona. [Open the slides](https://scbcn.github.io/designing-cloud-native-microservices/) or open [slides/index.html](slides/index.html) locally in a browser with internet access for Reveal.js. Use the arrow keys to advance and Esc for overview.

## 1 · Introduction to EventStorming

[Facilitator pack, original requirements and printable challenges](docs/README.md)

Runroom, Barcelona · 13 January 2027 · 18:30–20:30 CET

Provide a paper roll, markers, orange, blue and lilac notes for each team of 4–6. Everyone models the same visit. A customer orders two Americanos, a barista prepares them, a waiter delivers them to table 7, a friend joins the customer and the table is cleared after they leave. Leave payment timing open.

| Minutes | Activity |
| --- | --- |
| 0–20 | Form teams, read the story, agree on scope |
| 20–50 | Write past-tense events silently, then order them |
| 50–80 | Add commands, actors and rules |
| 80–95 | Test partial delivery. Advanced teams can add aggregates and bounded contexts |
| 95–115 | Compare boards and challenge assumptions |
| 115–120 | Save one decision and one question |

No laptop or AWS account required. Avoid showing the code before teams compare their models.

## 2 · Architecture kata

[Open the kata](https://softwarecrafters.barcelona/designing-cloud-native-microservices/kata.html). No prior session required. A customer orders two Americanos for table 7. The waiter must deliver both together. Teams design the journey from quote to delivery. The runnable example reserves stock, tracks individual cups and blocks partial delivery.

| Minutes | Activity |
| --- | --- |
| 0–15 | Welcome, café challenge and teams |
| 15–27 | Write testable functional requirements |
| 27–39 | Choose measurable non-functional requirements |
| 39–50 | Group responsibilities into components |
| 50–75 | Draw one diagram and swap sketches |
| 75–110 | Deploy with [Floci](#floci-workshop), test a ticket and clean up |
| 110–120 | Compare the sketches with the repository’s C4 context, container and component diagrams |

Use Space for every slide, left/right for chapters and up/down for details. The six community slides are shared with EventStorming. The final chapter uses the Reveal.js Mermaid plugin to render C4 from the diagram text in [kata.html](slides/kata.html).

### Local exercise

Before the session, install JDK 25, Maven 3.9+, Bash, zip and Python 3.10+. From the repository root, build and start Spring Boot 4.2.1 on localhost port 8080. Leave CAFE_TABLE unset locally.

```bash
./package.sh
java -cp 'sources/coffeeshop/kata/target/*:sources/coffeeshop/kata/target/dependency/*' bcn.Cafe
```

Open [the café counter](http://127.0.0.1:8080/) in your browser. Refill beans and milk, place a ticket and mark each cup ready. For a scripted run, in another terminal run `python3 exercise.py`. The client stocks the café if needed, submits the same order twice and checks that it reserves only two portions. With one drink ready it expects HTTP 409 on delivery. With both ready it expects DELIVERED and €5.00. Stop the server with Ctrl+C. Local storage resets on exit and preparation starts synchronously.

For the optional persistence integration test, start DynamoDB Local on 127.0.0.1 port 8000, then run `TEST_DYNAMO_LOCAL=true ./package.sh`. The test uses dummy credentials and a disposable test table.

### HTTP contract

| Method and path | Request or result |
| --- | --- |
| GET /coffee | Americano at €2.50 |
| GET /quote/2 | Total for 1–10 drinks, without reserving stock |
| GET /inventory | Remaining portions |
| PUT /inventory | Set a count with `{"expected":0,"quantity":10}`. A stale count returns 409 |
| POST /order | `{"id":"table7-001","table":7,"quantity":2}`. Reuse the same ID and payload to retry |
| GET /order/{id} | Stage, price, table, quantity and readyCount |
| PUT /coffee/{id}/{cup} | Mark cup 1 through quantity ready. Repeating a cup is safe |
| PUT /order/{id}/deliver | Deliver a READY order. Repeating delivery is safe |

Use a unique ID per order (1–48 letters, digits, underscores or hyphens). Refresh after a conflict. An order cannot be changed by reusing its ID. Each ticket covers one to ten identical drinks. Payments and cancellations remain discussion cards. GET /menu lists the four base prices in euro cents. POST /order accepts an optional drink selection.

```json
{"id":"oat-1","table":0,"quantity":2,"drink":{"product":"LATTE","size":"LARGE","milk":"OAT","takeaway":true}}
```

Dine-in uses tables 1–999. Takeaway uses 0. STANDARD or LARGE adds €0 or €0.50 per drink. LATTE and CAPPUCCINO require DAIRY or OAT (+€0.30 for oat). ESPRESSO and AMERICANO use NONE. Each cup reserves one bean portion and, when needed, one milk portion in the same transaction. Use GET or PUT /inventory/beans, /inventory/OAT and /inventory/DAIRY. Each holds 100 portions and displays a low-stock warning below 30. The original /inventory route still addresses beans.

### Floci workshop

Use one disposable Linux Docker host per team with the Compose plugin and port 4566 free. The emulator has access to the Docker socket. Use only a trusted checkout. No AWS credentials are needed. Before class, check out workshop-series and install the local build tools above, Terraform 1.14.3 and curl. From the repository root, prepare the dependencies and package.

```bash
python3 -m venv $HOME/.cafe-venv
source $HOME/.cafe-venv/bin/activate
python3 -m pip install boto3
docker compose -f local/compose.yaml pull
docker pull public.ecr.aws/lambda/java:25
./package.sh
```

[Open the deployment chapter](https://softwarecrafters.barcelona/designing-cloud-native-microservices/kata.html#/7). Keep the virtual environment active. Start Floci and wait for UP. Retry the health check if Docker is still starting.

```bash
docker compose -f local/compose.yaml up -d
curl -fsS http://127.0.0.1:4566/_floci/health
local/floci.sh init
local/floci.sh validate
local/floci.sh plan
```

Locate the counter, table and event routing. Review the local plan again when prompted by apply.

```bash
local/floci.sh apply
local/floci.sh output
python3 local/lambda_test.py && echo 'Delivered'
```

Expect stock to drop from 10 to 8, HTTP 409 after the first cup and DELIVERED after the second. The script checks these responses silently. For failures inspect `docker compose -f local/compose.yaml logs --tail=80 floci`.

Always clean up, including after a partial apply. Confirm destroy and check that state is empty before running down.

```bash
local/floci.sh destroy
terraform -chdir=local/.stack state list
docker compose -f local/compose.yaml down -v
```

### Floci integration

The native and Docker tests use dummy credentials. Keep your local emulator disposable and separate from any AWS sandbox. With Maven, Docker and Java 25, run `TEST_FLOCI=true ./package.sh` to run the Testcontainers persistence contract. For native Floci 2.8.0 listening on 127.0.0.1 port 4566, run `TEST_FLOCI_NATIVE=true ./package.sh` and `python3 local/events_test.py` with boto3 installed. The latter observes the transformed EventBridge payload in a temporary SQS queue. It does not execute Lambda.

For the full local run, use a dedicated Linux Docker host with the Compose plugin, Terraform, boto3 and curl. Run `local/ci.sh` from the root. The Floci container mounts the Docker socket for Java Lambda execution, granting it control of that Docker daemon. Use trusted code on a disposable runner. Stop any existing emulator on port 4566 first. The script starts a fresh stack, tests events, provisions the same Terraform resources against Floci, invokes the counter Lambda and checks that preparation happens asynchronously. It then destroys the local resources. The Lambda test bypasses HTTP signing and SSM. Exercise those separately in the sandbox.

For manual inspection run `docker compose -f local/compose.yaml up -d` after packaging, then `local/floci.sh init`, `local/floci.sh validate`, `local/floci.sh plan` and `local/floci.sh apply`. State lives in local/.stack. Finish with `local/floci.sh destroy` and `docker compose -f local/compose.yaml down -v`.

### Optional AWS sandbox

The Terraform deployment replaces the CDK serverless path. API Gateway requires IAM-signed HTTP requests. The client discovers its URL in SSM Parameter Store. The counter Lambda writes the ticket and stock deduction together in DynamoDB. A filtered EventBridge Pipe sends new PLACED tickets from DynamoDB Streams to the team bus as OrderCreated. An EventBridge rule invokes the preparation Lambda, which moves PLACED to PREPARING. Duplicate events cannot reset progress. Barista updates move the order to READY and a waiter confirms DELIVERED. A separate numeric quote Lambda retains the first exercise. All use the same Java bundle.

Use one operator and one unique team name per sandbox. Use temporary credentials with permissions for the listed services, Lambda execution roles, PassRole and CloudWatch Logs. The client needs ssm:GetParameter and execute-api:Invoke. Anyone with full API access can perform all café roles. Keep credentials, plans and local state private. AWS charges may apply. This is a disposable workshop stack. Destroying it deletes the tickets and stock.

Before class, run the build above and install Terraform 1.6+, AWS CLI v2 and boto3 in a Python virtual environment. Allow time for provisioning. Run from the repository root.

```bash
export AWS_REGION=eu-west-1 TF_VAR_team=table7
aws sts get-caller-identity
terraform -chdir=terraform init
terraform -chdir=terraform validate
terraform -chdir=terraform plan -out=cafe.tfplan
```

Confirm the account, region and team. Review the resources described above and their IAM policies. Stop on unexpected changes. Apply only the reviewed plan.

```bash
terraform -chdir=terraform apply cafe.tfplan
python3 exercise.py --team "$TF_VAR_team"
```

The client polls for preparation before marking cups ready. If a ticket stays PLACED, inspect the pipe, rule and preparation logs. Use the same ID when investigating retries. The team CloudWatch dashboard shows invocations, errors, duration and pending failures. Alarms flag Lambda errors, durations over 20 seconds and visible failed events. These are console alarms with no external subscriptions. Include CloudWatch, Logs and SQS permissions in the sandbox plan.

#### Recover a failed preparation

1. Inspect the team queue from `terraform -chdir=terraform output -raw failure_queue_url`. It retains failed Pipe, EventBridge target and asynchronous Lambda deliveries for four days. A stream failure can contain only a stream reference. Resolve the ticket ID from the source record or order history.
2. Fix the cause first. Verify the account, region and ticket. With DynamoDB read and preparation invocation permission run `python3 local/recover.py TEAM TICKET --account ACCOUNT_ID`. For local Floci use `python3 local/recover.py local TICKET --floci`.
3. Recovery checks PLACED and invokes preparation without reserving stock again. Confirm the new stage before deleting only the matching message. Replaying a completed ticket cannot reopen it.

Always clean up, including after a partial apply. Use the same account, directory, team and region. Review the destroy plan before confirming and verify the state list is empty.

```bash
terraform -chdir=terraform destroy
terraform -chdir=terraform state list
```

Adapted from [AWS Samples](https://github.com/aws-samples/designing-cloud-native-microservices-on-aws) under the [original license](LICENSE).
