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
