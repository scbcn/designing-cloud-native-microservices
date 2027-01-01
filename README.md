# Two Americanos, one café

Two independent workshops for Software Crafters Barcelona. [Open the slides](https://scbcn.github.io/designing-cloud-native-microservices/) or open [slides/index.html](slides/index.html) locally in a browser with internet access for Reveal.js. Use the arrow keys to advance and Esc for overview.

## 1 · Introduction to EventStorming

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

[Open the kata](https://softwarecrafters.barcelona/designing-cloud-native-microservices/kata.html). No prior session required. A customer orders two Americanos for table 7. The waiter must deliver both together. Teams design the journey from quote to delivery. The runnable example covers pricing only.

| Minutes | Activity |
| --- | --- |
| 0–15 | Welcome, café challenge and teams |
| 15–27 | Write testable functional requirements |
| 27–39 | Choose measurable non-functional requirements |
| 39–50 | Group responsibilities into components |
| 50–75 | Draw one diagram and swap sketches |
| 75–110 | Run locally, deploy in a sandbox, invoke and clean up |
| 110–120 | Compare the sketches with the repository’s C4 context, container and component diagrams |

Use Space for every slide, left/right for chapters and up/down for details. The six community slides are shared with EventStorming. The final chapter uses the Reveal.js Mermaid plugin to render C4 from the diagram text in [kata.html](slides/kata.html).

### Local exercise

Before the session, install JDK 25, Maven 3.9+, Bash and zip. Run from the repository root.

```bash
./package.sh
java -cp 'sources/coffeeshop/kata/target/*:sources/coffeeshop/kata/target/dependency/*' bcn.Cafe 2
```

Expect 5.00 for two Americanos. Try 0 to see rejection. The Spring Boot 4.2.1 handler reuses the order aggregate to quote 1–10 drinks at €2.50 each. No orders are stored or sent to a barista. Discuss what would change if retries caused side effects.

### Sandbox

One operator per team needs Terraform 1.6+, AWS CLI v2 and temporary credentials in an authorised sandbox with IAM role creation, PassRole and Lambda permissions. Use a unique team name. AWS charges may apply. Keep state local and use the same directory, account and region through cleanup.

```bash
cd terraform
export AWS_REGION=eu-west-1 TF_VAR_team=table7
aws sts get-caller-identity
terraform init
terraform validate
terraform plan -out=cafe.tfplan
```

Check the account and plan. Expect only a Lambda execution role without attached permissions and one private Java 25 function. Stop if anything else changes.

```bash
terraform apply cafe.tfplan
aws lambda invoke --function-name "$(terraform output -raw function_name)" \
  --cli-binary-format raw-in-base64-out --payload '2' /tmp/cafe-result.json
cat /tmp/cafe-result.json
```

Check for no FunctionError and a numeric result of 5. Repeat the invocation. Explain why two equal quotes say nothing about duplicate tickets. Without sandbox access, repeat the local command and review [main.tf](terraform/main.tf) instead.

Always clean up, including after a partial apply. Review the destroy plan before confirming.

```bash
terraform destroy
terraform state list
```

An empty list indicates no remaining managed resources in this state.

Adapted from [AWS Samples](https://github.com/aws-samples/designing-cloud-native-microservices-on-aws) under the [original license](LICENSE).
