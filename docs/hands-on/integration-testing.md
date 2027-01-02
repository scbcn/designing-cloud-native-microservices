# Integration tests

Start with [the local build](local-development.md). The default tests check business rules without a cloud account. Use the [Floci prerequisites](floci-deployment.md) before the full run.

The native and Docker tests use dummy credentials. Keep your local emulator disposable and separate from any AWS sandbox. With Maven, Docker and Java 25, run `TEST_FLOCI=true ./package.sh` to run the Testcontainers persistence contract. For native Floci 2.8.0 listening on 127.0.0.1 port 4566, run `TEST_FLOCI_NATIVE=true ./package.sh` and `python3 local/events_test.py` with boto3 installed. The latter observes the transformed EventBridge payload in a temporary SQS queue. It does not execute Lambda.

For the full local run, use a dedicated Linux Docker host with the Compose plugin, Terraform, boto3 and curl. Run `local/ci.sh` from the root. The Floci container mounts the Docker socket for Java Lambda execution, granting it control of that Docker daemon. Use trusted code on a disposable runner. Stop any existing emulator on port 4566 first. The script starts a fresh stack, tests events, provisions the same Terraform resources against Floci, invokes the counter Lambda and checks that preparation happens asynchronously. It then destroys the local resources. The Lambda test bypasses HTTP signing and SSM. Exercise those separately in the sandbox.

For manual inspection run `docker compose -f local/compose.yaml up -d` after packaging, then `local/floci.sh init`, `local/floci.sh validate`, `local/floci.sh plan` and `local/floci.sh apply`. State lives in local/.stack. Finish with `local/floci.sh destroy` and `docker compose -f local/compose.yaml down -v`.

[Optional AWS sandbox](aws-deployment.md) · [Guides](../README.md)
