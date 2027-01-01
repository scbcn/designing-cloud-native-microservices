data "aws_region" "current" {}

locals {
  functions = merge({ quote = aws_lambda_function.quote.function_name },
  { for key, fn in aws_lambda_function.worker : key => fn.function_name })
}

resource "aws_cloudwatch_metric_alarm" "errors" {
  for_each            = local.functions
  alarm_name          = "${local.name}-${each.key}-errors"
  namespace           = "AWS/Lambda"
  dimensions          = { FunctionName = each.value }
  metric_name         = "Errors"
  statistic           = "Sum"
  period              = 60
  evaluation_periods  = 1
  comparison_operator = "GreaterThanOrEqualToThreshold"
  threshold           = 1
  treat_missing_data  = "notBreaching"
}

resource "aws_cloudwatch_metric_alarm" "slow" {
  for_each            = local.functions
  alarm_name          = "${local.name}-${each.key}-slow"
  namespace           = "AWS/Lambda"
  dimensions          = { FunctionName = each.value }
  metric_name         = "Duration"
  statistic           = "Maximum"
  period              = 60
  evaluation_periods  = 1
  comparison_operator = "GreaterThanThreshold"
  threshold           = 20000
  treat_missing_data  = "notBreaching"
}

resource "aws_cloudwatch_metric_alarm" "failed" {
  alarm_name          = "${local.name}-failed-events"
  namespace           = "AWS/SQS"
  dimensions          = { QueueName = aws_sqs_queue.failed.name }
  metric_name         = "ApproximateNumberOfMessagesVisible"
  statistic           = "Maximum"
  period              = 60
  evaluation_periods  = 1
  comparison_operator = "GreaterThanOrEqualToThreshold"
  threshold           = 1
  treat_missing_data  = "notBreaching"
}

resource "aws_cloudwatch_dashboard" "cafe" {
  dashboard_name = local.name
  dashboard_body = jsonencode({
    widgets = concat([for i, metric in ["Invocations", "Errors", "Duration"] : {
      type = "metric", x = i * 8, y = 0, width = 8, height = 6
      properties = {
        title   = metric
        region  = data.aws_region.current.region
        period  = 60
        stat    = metric == "Duration" ? "Maximum" : "Sum"
        metrics = [for name in values(local.functions) : ["AWS/Lambda", metric, "FunctionName", name]]
      }
      }], [{
      type = "metric", x = 0, y = 6, width = 24, height = 5
      properties = {
        title   = "Events awaiting recovery"
        region  = data.aws_region.current.region
        period  = 60
        stat    = "Maximum"
        metrics = [["AWS/SQS", "ApproximateNumberOfMessagesVisible", "QueueName", aws_sqs_queue.failed.name]]
      }
    }])
  })
}
