# Deploy locally with Floci

This optional lab is for independent study or presenter preparation. Participants spend the live session designing on paper. Floci simulates AWS services. Terraform describes the resources to create. Allow 35 minutes after preparation. [Build prerequisites](local-development.md) · [Architecture kata](../architecture-kata/README.md)

Use one disposable Linux Docker host for the person running the lab with the Compose plugin and port 4566 free. The emulator has access to the Docker socket. Use only a trusted checkout. No AWS credentials are needed. Before running the lab, install the local build tools, Terraform 1.14.3 and curl. From the repository root, prepare the dependencies and package.

```bash
python3 -m venv $HOME/.cafe-venv
source $HOME/.cafe-venv/bin/activate
python3 -m pip install boto3
docker compose -f local/compose.yaml pull
docker pull public.ecr.aws/lambda/java:25
./package.sh
```

[Open the presenter showcase](https://softwarecrafters.barcelona/designing-cloud-native-microservices/kata.html#/7). Keep the virtual environment active. Start Floci and wait for UP. Retry the health check if Docker is still starting.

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

If the ticket stays PLACED, follow the [event path](../architecture/event-driven-architecture.md). Compare this run with [integration coverage](integration-testing.md).
