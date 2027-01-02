# Optional AWS sandbox

The Terraform deployment replaces the CDK serverless path. API Gateway requires IAM-signed HTTP requests. The client discovers its URL in SSM Parameter Store. The counter Lambda writes the ticket and stock deduction together in DynamoDB. A filtered EventBridge Pipe sends new PLACED tickets from DynamoDB Streams to the team bus as OrderCreated. An EventBridge rule invokes the preparation Lambda, which moves PLACED to PREPARING. Duplicate events cannot reset progress. Barista updates move the order to READY and a waiter confirms DELIVERED. A separate numeric quote Lambda retains the first exercise. All use the same Java bundle.

Use one operator and one unique team name per sandbox. Use temporary credentials with permissions for the listed services, Lambda execution roles, PassRole and CloudWatch Logs. The client needs ssm:GetParameter and execute-api:Invoke. Anyone with full API access can perform all café roles. Keep credentials, plans and local state private. AWS charges may apply. This is a disposable workshop stack. Destroying it deletes the tickets and stock.

Before class, run [the local build](local-development.md) and install Terraform 1.6+, AWS CLI v2 and boto3 in a Python virtual environment. Allow time for provisioning. Run from the repository root.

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

[Recover failed preparation](monitoring-and-recovery.md) before cleanup.

## Cleanup

Always clean up, including after a partial apply. Use the same account, directory, team and region. Review the destroy plan before confirming and verify the state list is empty.

```bash
terraform -chdir=terraform destroy
terraform -chdir=terraform state list
```
