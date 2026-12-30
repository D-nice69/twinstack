output "app_url" {
  description = "URL cong khai cua PantryKeep. CloudFront HTTPS khi da bat; khong thi HTTP tren Elastic IP."
  value       = var.enable_cloudfront ? "https://${aws_cloudfront_distribution.app[0].domain_name}" : "http://${aws_eip.app.public_ip}"
}

output "cloudfront_url" {
  description = "URL HTTPS CloudFront. Null khi chua bat CloudFront."
  value       = try("https://${aws_cloudfront_distribution.app[0].domain_name}", null)
}

output "cloudfront_distribution_id" {
  value = try(aws_cloudfront_distribution.app[0].id, null)
}

output "public_ip" {
  value = aws_eip.app.public_ip
}

output "artifact_bucket" {
  value = aws_s3_bucket.artifact.bucket
}

output "web_bucket" {
  value = aws_s3_bucket.web.bucket
}

output "instance_id" {
  value = aws_instance.app.id
}

output "ec2_stop_schedule" {
  description = "Lịch tắt EC2. Không có lịch bật; start tay khi cần."
  value       = "${aws_scheduler_schedule.stop_ec2.schedule_expression} ${aws_scheduler_schedule.stop_ec2.schedule_expression_timezone}"
}

output "health_url" {
  value = var.enable_cloudfront ? "https://${aws_cloudfront_distribution.app[0].domain_name}/actuator/health" : "http://${aws_eip.app.public_ip}/actuator/health"
}
