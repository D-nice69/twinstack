variable "aws_region" {
  type    = string
  default = "ap-southeast-1"
}

variable "project" {
  type    = string
  default = "pantrykeep"
}

variable "instance_type" {
  description = "Nằm trong danh sách free tier hiện tại: t4g.micro."
  type        = string
  default     = "t4g.micro"
}

variable "root_volume_gb" {
  description = "Ổ gốc gồm OS + data/pantry.db. prevent_destroy trên instance để tránh xóa kho."
  type        = number
  default     = 8
}

variable "enable_cloudfront" {
  description = "CloudFront HTTPS cho React trên S3 và API trên EC2:8080."
  type        = bool
  default     = true
}

variable "enable_direct_http" {
  description = "Mở cổng 80 ra Internet để nginx phục vụ React + proxy API khi CloudFront chưa có."
  type        = bool
  default     = false
}

variable "ec2_stop_hour" {
  description = "Giờ tắt EC2 mỗi ngày. Người dùng tự bật lại khi cần."
  type        = number
  default     = 23
}

variable "ec2_stop_timezone" {
  description = "Múi giờ cho lịch tắt EC2."
  type        = string
  default     = "Asia/Ho_Chi_Minh"
}
