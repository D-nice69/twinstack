# Terraform — PantryKeep (Java)

Stack này chỉ dành cho PantryKeep. BillCycle nằm ở `csharp/infra/terraform/` khi làm C#.

Bootstrap đã apply. Prod đã có EC2, CloudFront HTTPS và app PantryKeep. URL: `https://d1bp4t0ryh19a0.cloudfront.net`.

Đăng nhập máy học: `aws login` rồi `aws sts get-caller-identity`. Không dùng access key lâu dài.

## Cấu trúc

```text
java/infra/terraform/
  bootstrap/     chạy tay 1 lần, state local: bucket state, OIDC GitHub, IAM role, Budgets
  envs/prod/     S3 artifact + web, EC2 t4g.micro, CloudFront, backup SQLite, lịch tắt EC2 23:00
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

Khi `enable_cloudfront = false`:

- nginx trên EC2 cổng 80 phục vụ React và proxy `/api`, `/actuator` sang Spring
- Security group mở 80 tạm; cổng 8080 vẫn chỉ CloudFront
- URL: `terraform output -raw app_url`

Mặc định hiện tại (`enable_cloudfront = true`, `enable_direct_http = false`):

- `/` → S3 React
- `/api/*`, `/actuator/*`, `/oauth2/*`, `/login/*` → EC2:8080
- Chỉ CloudFront vào cổng 8080; không mở 22 hay 80
- Spring nghe `0.0.0.0:8080`
- File React production phải có trên bucket web (`s3://pantrykeep-web-674033097371/`), không chỉ trên nginx

Deploy app (jar + React) lên prod đang chạy: [`../../docs/prod-deploy.md`](../../docs/prod-deploy.md). Không `terraform apply` khi chỉ đổi code app.

Build React production:

```bash
cd java/web
VITE_API_BASE= pnpm build
aws s3 sync dist/ "s3://ARTIFACT_BUCKET/releases/web/" --delete
aws s3 sync dist/ "s3://WEB_BUCKET/" --delete
```

`VITE_API_BASE` để trống thì trình duyệt gọi cùng origin (nginx hoặc CloudFront).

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

Hiện app chạy tại `https://d1bp4t0ryh19a0.cloudfront.net`. Đăng nhập demo: `admin@local` / `Admin@local1`.

EC2 tự tắt lúc 23:00 giờ Việt Nam. Không có lịch bật. Khi cần dùng lại:

```bash
aws ec2 start-instances --region ap-southeast-1 --instance-ids INSTANCE_ID
```

Instance có `prevent_destroy = true` và ổ gốc `delete_on_termination = false` để `terraform apply` không xóa `pantry.db`. Muốn destroy: gỡ lifecycle trong code, backup SQLite lên S3 trước.

## Dọn

Gỡ `prevent_destroy`, rồi:

```bash
cd java/infra/terraform/envs/prod && terraform destroy
cd ../../bootstrap && terraform destroy
```
