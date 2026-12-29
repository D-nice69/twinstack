output "cloudfront_url" {
  description = "URL HTTPS cong khai cua PantryKeep."
  value       = "https://${aws_cloudfront_distribution.app.domain_name}"
}

output "cloudfront_distribution_id" {
  value = aws_cloudfront_distribution.app.id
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

output "health_url" {
  value = "https://${aws_cloudfront_distribution.app.domain_name}/actuator/health"
}
