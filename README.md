# Two Americanos, one café

**Software Crafters Barcelona** · Two independent, two-hour workshops

[![Café integration](https://github.com/scbcn/designing-cloud-native-microservices/actions/workflows/cafe.yml/badge.svg)](https://github.com/scbcn/designing-cloud-native-microservices/actions/workflows/cafe.yml) [![Pages](https://img.shields.io/badge/Pages-workshops-075e54)](https://softwarecrafters.barcelona/designing-cloud-native-microservices/) ![Java 25](https://img.shields.io/badge/Java-25-96401b) ![Spring Boot 4](https://img.shields.io/badge/Spring_Boot-4-357522) ![Terraform](https://img.shields.io/badge/Terraform-IaC-6840ab) ![Floci](https://img.shields.io/badge/Floci-local-075e54)

A customer orders two Americanos for table 7. The first is ready. Can the waiter leave?

| Start here | What you will make | Slides |
| --- | --- | --- |
| [Introduction to EventStorming](docs/eventstorming/README.md) | A timeline showing who acts, what happens and which rules matter | [EventStorming](https://softwarecrafters.barcelona/designing-cloud-native-microservices/events.html) |
| [Architecture kata](docs/architecture-kata/README.md) | A design you can test against a lost response and a late drink | [Kata](https://softwarecrafters.barcelona/designing-cloud-native-microservices/kata.html) |

Working alone? Start with [the first five minutes](docs/getting-started.md). Both guides include hints, worked examples and self-checks. Bring paper and pens to either session. In the kata, teams present their designs before the facilitator demonstrates one possible implementation. Participants need no laptop or setup. Neither workshop requires an AWS account.

## Run the café

With JDK 25, Maven 3.9+, Bash, zip and Python 3.10+ installed, run from the repository root in a Unix shell.

```bash
unset CAFE_TABLE
./package.sh
java -cp 'sources/coffeeshop/kata/target/*:sources/coffeeshop/kata/target/dependency/*' bcn.Cafe
```

Open [the counter](http://127.0.0.1:8080/) or run `python3 exercise.py` in another terminal. Look for a 409 refusal followed by DELIVERED. Stop with Ctrl+C. [Local walkthrough](docs/hands-on/local-development.md) · [API examples](docs/hands-on/api-examples.md)

## Floci workshop

For self-study or presenter preparation, follow the [35-minute deployment lab](docs/hands-on/floci-deployment.md) on a prepared Docker host. See [the architecture](docs/architecture/README.md) to trace a ticket through the code.

## One order on AWS

[![From a signed counter request through DynamoDB and EventBridge to preparation, monitoring and recovery](docs/architecture/cafe-infrastructure.svg)](docs/architecture/cafe-infrastructure.svg)

[Read the diagram](docs/architecture/README.md) to compare the AWS entry point with the local Floci test.

## Explore further

[All guides](docs/README.md) · [Facilitator pack](docs/facilitators/README.md) · [Original workshop archive](docs/reference/original-workshop/README.md) · [Contributing](CONTRIBUTING.md)

Adapted from [AWS Samples](https://github.com/aws-samples/designing-cloud-native-microservices-on-aws) under the [original license](LICENSE).
