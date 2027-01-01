terraform {
  required_version = ">= 1.6"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }
}

variable "team" {
  type = string
  validation {
    condition     = can(regex("^[a-z0-9-]{1,24}$", var.team))
    error_message = "Use 1–24 lowercase letters, digits or hyphens."
  }
}

locals {
  name   = "cafe-${var.team}"
  bundle = "${path.module}/cafe.zip"
}

resource "aws_iam_role" "cafe" {
  name = local.name
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "lambda.amazonaws.com" }
    }]
  })
}

resource "aws_lambda_function" "quote" {
  function_name    = local.name
  filename         = local.bundle
  source_code_hash = filebase64sha256(local.bundle)
  runtime          = "java25"
  handler          = "bcn.Cafe$Handler"
  role             = aws_iam_role.cafe.arn
  memory_size      = 1024
  timeout          = 30
}

output "function_name" {
  value = aws_lambda_function.quote.function_name
}

resource "aws_dynamodb_table" "cafe" {
  name         = local.name
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "pk"
  attribute {
    name = "pk"
    type = "S"
  }
  stream_enabled   = true
  stream_view_type = "NEW_IMAGE"
}

locals {
  handlers = {
    counter     = "bcn.Counter$Api"
    preparation = "bcn.Counter$Preparation"
  }
}

resource "aws_iam_role" "worker" {
  for_each           = local.handlers
  name               = "${local.name}-${each.key}"
  assume_role_policy = aws_iam_role.cafe.assume_role_policy
}

resource "aws_cloudwatch_log_group" "worker" {
  for_each          = local.handlers
  name              = "/aws/lambda/${local.name}-${each.key}"
  retention_in_days = 1
}

resource "aws_iam_role_policy" "worker" {
  for_each = local.handlers
  role     = aws_iam_role.worker[each.key].id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = each.key == "counter" ? ["dynamodb:GetItem", "dynamodb:PutItem", "dynamodb:UpdateItem"] : ["dynamodb:GetItem", "dynamodb:PutItem"]
      Resource = aws_dynamodb_table.cafe.arn
      }, {
      Effect   = "Allow"
      Action   = ["logs:CreateLogStream", "logs:PutLogEvents"]
      Resource = "${aws_cloudwatch_log_group.worker[each.key].arn}:*"
    }]
  })
}

resource "aws_lambda_function" "worker" {
  for_each         = local.handlers
  function_name    = "${local.name}-${each.key}"
  role             = aws_iam_role.worker[each.key].arn
  runtime          = "java25"
  handler          = each.value
  filename         = local.bundle
  source_code_hash = filebase64sha256(local.bundle)
  memory_size      = 1536
  timeout          = 28
  environment {
    variables = { CAFE_TABLE = aws_dynamodb_table.cafe.name }
  }
  depends_on = [aws_iam_role_policy.worker]
}

resource "aws_apigatewayv2_api" "counter" {
  name          = local.name
  protocol_type = "HTTP"
}
resource "aws_apigatewayv2_integration" "counter" {
  api_id                 = aws_apigatewayv2_api.counter.id
  integration_type       = "AWS_PROXY"
  integration_uri        = aws_lambda_function.worker["counter"].invoke_arn
  payload_format_version = "2.0"
}
resource "aws_apigatewayv2_route" "counter" {
  api_id             = aws_apigatewayv2_api.counter.id
  route_key          = "$default"
  authorization_type = "AWS_IAM"
  target             = "integrations/${aws_apigatewayv2_integration.counter.id}"
}
resource "aws_apigatewayv2_stage" "counter" {
  api_id      = aws_apigatewayv2_api.counter.id
  name        = "$default"
  auto_deploy = true
}
resource "aws_lambda_permission" "counter" {
  action        = "lambda:InvokeFunction"
  function_name = aws_lambda_function.worker["counter"].function_name
  principal     = "apigateway.amazonaws.com"
  source_arn    = "${aws_apigatewayv2_api.counter.execution_arn}/*"
}
resource "aws_ssm_parameter" "counter" {
  name  = "/${local.name}/counter-url"
  type  = "String"
  value = aws_apigatewayv2_api.counter.api_endpoint
}
output "endpoint_parameter" {
  value = aws_ssm_parameter.counter.name
}
output "counter_function" {
  value = aws_lambda_function.worker["counter"].function_name
}
