variable "aws_region" {
  description = "Region chính của PantryKeep. CloudFront và Budgets vẫn dùng endpoint toàn cầu / us-east-1."
  type        = string
  default     = "ap-southeast-1"
}

variable "project" {
  description = "Tiền tố tên tài nguyên."
  type        = string
  default     = "pantrykeep"
}

variable "github_owner" {
  type    = string
  default = "D-nice69"
}

variable "github_owner_id" {
  description = "Numeric GitHub user/org id. Repo tạo sau 15/07/2026 bắt buộc có id trong OIDC sub."
  type        = string
  default     = "66687568"
}

variable "github_repo" {
  type    = string
  default = "twinstack"
}

variable "github_repo_id" {
  description = "Numeric GitHub repository id."
  type        = string
  default     = "1514832691"
}

variable "github_environment" {
  description = "GitHub Environment dùng cho apply và deploy. Cần bật required reviewers."
  type        = string
  default     = "production"
}

variable "budget_email" {
  description = "Email nhận cảnh báo AWS Budgets."
  type        = string
}
