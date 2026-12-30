resource "aws_iam_role" "scheduler" {
  name = "${var.project}-ec2-stop"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "scheduler.amazonaws.com" }
      Action    = "sts:AssumeRole"
      Condition = {
        StringEquals = {
          "aws:SourceAccount" = local.account_id
        }
      }
    }]
  })
}

data "aws_iam_policy_document" "scheduler" {
  statement {
    sid       = "StopAppInstance"
    actions   = ["ec2:StopInstances"]
    resources = [aws_instance.app.arn]
  }
}

resource "aws_iam_role_policy" "scheduler" {
  name   = "${var.project}-ec2-stop"
  role   = aws_iam_role.scheduler.id
  policy = data.aws_iam_policy_document.scheduler.json
}

resource "aws_scheduler_schedule" "stop_ec2" {
  name                         = "${var.project}-stop-ec2"
  description                  = "Tat EC2 PantryKeep luc 23:00. Khong tu bat lai."
  schedule_expression          = "cron(0 ${var.ec2_stop_hour} * * ? *)"
  schedule_expression_timezone = var.ec2_stop_timezone
  state                        = "ENABLED"

  flexible_time_window {
    mode = "OFF"
  }

  target {
    arn      = "arn:aws:scheduler:::aws-sdk:ec2:stopInstances"
    role_arn = aws_iam_role.scheduler.arn
    input = jsonencode({
      InstanceIds = [aws_instance.app.id]
    })
  }
}
