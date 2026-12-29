# Terraform — PantryKeep (Java)

Stack này chỉ dành cho PantryKeep. BillCycle nằm ở `csharp/infra/terraform/` khi làm C#.

Chưa `apply` lên AWS. Làm sau khi:

1. Xóa access key đã lộ trên chat; không dùng access key lâu dài.
2. Cài `aws` CLI v2, đăng nhập bằng IAM Identity Center (`aws configure sso`).
3. `aws sts get-caller-identity` chạy được.
4. Terraform ≥ 1.11.

## Cấu trúc

```text
java/infra/terraform/
  bootstrap/     chạy tay 1 lần, state local: bucket state, OIDC GitHub, IAM role, Budgets
  envs/prod/     S3 artifact + web, EC2 t4g.micro, CloudFront, backup SQLite
```

## Bootstrap

```bash
cd java/infra/terraform/bootstrap
cp terraform.tfvars.example terraform.tfvars
# sửa budget_email
terraform init
terraform plan
terraform apply
terraform output backend_hcl > ../envs/prod/backend.hcl
```

`terraform.tfvars` và `backend.hcl` không commit.

OIDC `sub` dùng id bất biến vì repo tạo ngày 28/12/2026:

`repo:D-nice69@66687568/twinstack@1514832691:environment:production`

Tạo GitHub Environment `production` với required reviewers trước khi pipeline apply/deploy.

## Prod

```bash
cd java/infra/terraform/envs/prod
terraform init -backend-config=backend.hcl
terraform plan
terraform apply
```

CloudFront:

- `/` → S3 React (hoặc mockup HTML lúc bước B)
- `/api/*` và `/actuator/*` → EC2:8080
- Chỉ CloudFront vào cổng 8080; không mở 22

Build React production:

```bash
cd java/web
VITE_API_BASE= pnpm build
aws s3 sync dist/ "s3://$(terraform -chdir=../infra/terraform/envs/prod output -raw web_bucket)/" --delete
```

`VITE_API_BASE` để trống thì trình duyệt gọi cùng origin CloudFront.

Upload mockup bước B:

```bash
aws s3 sync java/docs/vi/mockups/ "s3://WEB_BUCKET/"
```

Upload jar:

```bash
cd java
mvn -B -ntp -DskipTests package
aws s3 cp target/pantry-keep-0.5.0-SNAPSHOT.jar "s3://ARTIFACT_BUCKET/releases/pantry-keep.jar"
aws ssm send-command \
  --instance-ids INSTANCE_ID \
  --document-name AWS-RunShellScript \
  --parameters commands='["/usr/local/bin/pantrykeep-deploy"]'
```

Instance có `prevent_destroy = true` và ổ gốc `delete_on_termination = false` để `terraform apply` không xóa `pantry.db`. Muốn destroy: gỡ lifecycle trong code, backup SQLite lên S3 trước.

## Dọn

Gỡ `prevent_destroy`, rồi:

```bash
cd java/infra/terraform/envs/prod && terraform destroy
cd ../../bootstrap && terraform destroy
```
