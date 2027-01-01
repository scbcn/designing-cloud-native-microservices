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
