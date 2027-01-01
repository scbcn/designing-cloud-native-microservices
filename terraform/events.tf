resource "aws_cloudwatch_event_bus" "cafe" {
  name = local.name
}

resource "aws_iam_role" "pipe" {
  name = "${local.name}-pipe"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "pipes.amazonaws.com" }
      Action    = "sts:AssumeRole"
    }]
  })
}

resource "aws_iam_role_policy" "pipe" {
  role = aws_iam_role.pipe.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = ["dynamodb:DescribeStream", "dynamodb:GetRecords", "dynamodb:GetShardIterator", "dynamodb:ListStreams"]
      Resource = aws_dynamodb_table.cafe.stream_arn
      }, {
      Effect   = "Allow"
      Action   = "events:PutEvents"
      Resource = aws_cloudwatch_event_bus.cafe.arn
      }, {
      Effect   = "Allow"
      Action   = "sqs:SendMessage"
      Resource = aws_sqs_queue.failed.arn
    }]
  })
}

resource "aws_pipes_pipe" "orders" {
  name     = local.name
  role_arn = aws_iam_role.pipe.arn
  source   = aws_dynamodb_table.cafe.stream_arn
  target   = aws_cloudwatch_event_bus.cafe.arn
  source_parameters {
    dynamodb_stream_parameters {
      starting_position      = "TRIM_HORIZON"
      batch_size             = 1
      maximum_retry_attempts = 3
      dead_letter_config {
        arn = aws_sqs_queue.failed.arn
      }
    }
    filter_criteria {
      filter {
        pattern = jsonencode({
          eventName = ["INSERT"]
          dynamodb  = { NewImage = { stage = { S = ["PLACED"] } } }
        })
      }
    }
  }
  target_parameters {
    input_template = <<-JSON
      {"id": <$.dynamodb.NewImage.orderId.S>}
    JSON
    eventbridge_event_bus_parameters {
      detail_type = "OrderCreated"
      source      = "workshop.cafe"
    }
  }
  depends_on = [aws_iam_role_policy.pipe, aws_cloudwatch_event_target.prepare]
}

resource "aws_cloudwatch_event_rule" "created" {
  name           = local.name
  event_bus_name = aws_cloudwatch_event_bus.cafe.name
  event_pattern = jsonencode({
    source        = ["workshop.cafe"]
    "detail-type" = ["OrderCreated"]
  })
}

resource "aws_lambda_permission" "prepare" {
  action        = "lambda:InvokeFunction"
  function_name = aws_lambda_function.worker["preparation"].function_name
  principal     = "events.amazonaws.com"
  source_arn    = aws_cloudwatch_event_rule.created.arn
}

resource "aws_cloudwatch_event_target" "prepare" {
  event_bus_name = aws_cloudwatch_event_bus.cafe.name
  rule           = aws_cloudwatch_event_rule.created.name
  arn            = aws_lambda_function.worker["preparation"].arn
  input_path     = "$.detail"
  dead_letter_config {
    arn = aws_sqs_queue.failed.arn
  }
  retry_policy {
    maximum_event_age_in_seconds = 600
    maximum_retry_attempts       = 3
  }
  depends_on = [aws_lambda_permission.prepare, aws_sqs_queue_policy.events, aws_lambda_function_event_invoke_config.prepare]
}
