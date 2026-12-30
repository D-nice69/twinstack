# Hạ tầng AWS — PantryKeep

## Trạng thái

**Đã apply.** Bootstrap xong. Prod đã có S3, EC2 `t4g.micro`, Elastic IP, CloudFront và PantryKeep đang chạy. Vào app bằng HTTPS: `https://d1bp4t0ryh19a0.cloudfront.net`. BillCycle dùng thư mục riêng `csharp/infra/terraform/` khi làm C#.

| Quyết định | Giá trị |
|-----------|---------|
| Tài khoản AWS | Gói **Paid** (đã nâng từ Free). Credit còn lại kiểm tra Billing; ngày 29/12/2026 còn khoảng 140 USD |
| Repo GitHub | Public — [D-nice69/twinstack](https://github.com/D-nice69/twinstack) |
| Hạ tầng bằng code | Terraform ≥ 1.11 |
| CI/CD | GitHub Actions — xem [`ci-cd.md`](ci-cd.md) |
| App deploy | Java PantryKeep (sau Phase 5 Spring Boot). C# BillCycle chưa nằm trong kế hoạch |

---

## 1. Gói tài khoản

Tài khoản hiện là **Paid**. Không còn giới hạn 6 tháng của gói Free. Credit còn lại (nếu có) vẫn trừ vào hóa đơn; hết credit thì trừ thẻ.

Vẫn chọn dịch vụ rẻ:

1. Giữ EC2 `t4g.micro`, không bật NAT Gateway / ALB / RDS.
2. Có Budgets 1 USD và 5 USD.
3. `terraform destroy` khi không dùng nữa.

Ước tính khi EC2 chạy 24/7: khoảng 10 USD/tháng.

---

## 2. Kiến trúc mục tiêu

```mermaid
flowchart LR
    Dev["Máy học: git push"] --> Gh["GitHub D-nice69/twinstack"]
    Gh --> Ci["GitHub Actions"]
    Ci -->|"OIDC, credential tạm"| Iam["IAM role cho GitHub"]
    Iam --> State["S3: Terraform state"]
    Iam --> Artifact["S3: file jar, backup SQLite"]
    Iam --> Ssm["SSM Run Command"]
    User["Người dùng"] -->|"HTTPS"| Cf["CloudFront xxxx.cloudfront.net"]
    Cf -->|"file React"| Web["S3: web"]
    Cf -->|"/api/* HTTP cổng 8080"| Ec2["EC2 t4g.micro: Spring Boot + SQLite"]
    Ssm --> Ec2
    Artifact --> Ec2
```

| Thành phần | Vai trò | Vì sao chọn |
|-----------|---------|-------------|
| EC2 `t4g.micro` (1 máy) | Chạy Spring Boot API | App dùng SQLite = một file trên đĩa, cần máy có ổ đĩa bền. Có trong danh sách free tier |
| EBS gp3 8 GB | Ổ đĩa chứa OS + `data/pantry.db` | Đủ cho app một hộ |
| S3 (web) | File React production (`pnpm build`) hoặc mockup HTML | Local UI đang tách cổng 5173; trên AWS CloudFront phục vụ file tĩnh |
| CloudFront | HTTPS + tên miền `*.cloudfront.net`; `/api/*` và `/actuator/*` chuyển sang EC2 | Có chứng chỉ sẵn, không phải mua domain. Cùng origin nên cookie session hoạt động |
| S3 (state) | Lưu `terraform.tfstate`, khóa bằng `use_lockfile = true` | Terraform 1.11+ khóa trên S3, không cần DynamoDB |
| S3 (artifact) | Jar để deploy, backup SQLite hằng ngày | Rẻ, máy EC2 đọc qua IAM role |
| SSM Run Command | Deploy không cần SSH | Không mở cổng 22 ra Internet |
| IAM OIDC provider + role | GitHub Actions xin quyền tạm | Không có access key lâu dài để lộ |
| AWS Budgets | Cảnh báo email ở 1 USD và 5 USD | Phát hiện sớm khi tiêu credit bất thường |

Region đề xuất: `ap-southeast-1` (Singapore) — gần Việt Nam. CloudFront và Budgets là dịch vụ toàn cầu.

### Chi phí ước tính khi chạy EC2 24/7

Ước tính, kiểm tra lại bằng Billing Console sau tuần đầu:

| Khoản | ~USD/tháng |
|-------|-----------|
| EC2 `t4g.micro` | ~6 |
| IPv4 public | ~3.6 |
| EBS gp3 8 GB | ~0.7 |
| S3, CloudFront lượng nhỏ | < 0.5 |
| **Tổng** | **~10** — 100 USD credit đủ 6 tháng |

---

## 3. Không dùng — tốn credit nhanh

| Dịch vụ | Lý do |
|---------|-------|
| NAT Gateway | ~30+ USD/tháng, hay bị tạo ngầm bởi module VPC mẫu. Dùng **VPC mặc định**, subnet public |
| Application Load Balancer | Phí theo giờ; CloudFront thay được |
| RDS | Không cần, SQLite đủ |
| ECS Fargate, App Runner, EKS | Không hợp file SQLite, đắt hơn EC2 |
| Route 53 domain + hosted zone | Tốn phí; dùng `cloudfront.net` trước |
| Elastic IP không gắn máy | Bị tính tiền |
| CloudWatch Logs giữ vô hạn | Đặt retention 7 ngày |

---

## 4. Bảo mật

- **Root account**: bật MFA ngay khi tạo, không dùng root cho việc hằng ngày.
- **OIDC trust policy** chỉ cho repo `D-nice69/twinstack`; quyền `apply`/deploy chỉ cho GitHub Environment `production` (nhánh `main`, cần duyệt tay).
- **Không** commit `*.tfstate`, `*.tfvars` chứa bí mật, file `.terraform/`.
- Security group EC2: cổng 8080 chỉ CloudFront; cổng 80 mở tạm khi chưa CloudFront; **không** mở 22.
- **Phase 6 đã có đăng nhập**. App public qua HTTPS trên CloudFront.
- EC2 tự tắt lúc 23:00 giờ Việt Nam để giảm phí chạy máy. Không tự bật; start tay khi cần dùng. EBS và Elastic IP vẫn tính phí khi máy đã dừng.

---

## 5. Cấu trúc Terraform dự kiến

```text
java/infra/terraform/
  bootstrap/          chạy tay 1 lần từ máy học, state local
    main.tf           S3 state bucket (versioning, chặn public), OIDC provider,
                      IAM role GitHub, AWS Budgets
  envs/prod/
    backend.tf        backend "s3" { use_lockfile = true }
    main.tf           S3 artifact + web, EC2, security group, IAM instance profile,
                      CloudFront
    variables.tf
    outputs.tf        URL CloudFront
```

`bootstrap` tạo chính bucket chứa state nên không thể lưu state vào bucket đó ngay lúc đầu. Sau khi tạo xong có thể migrate state của `bootstrap` lên S3.

Ổ dữ liệu SQLite cần `lifecycle { prevent_destroy = true }` hoặc backup S3 trước mọi thay đổi máy, để `terraform apply` không vô tình xóa kho.

---

## 6. Lộ trình

| Bước | Việc | Cần AWS | Trạng thái |
|------|------|---------|-----------|
| **A** | Git + GitHub + CI `mvn test` | Không | **Xong** — xem [`ci-cd.md`](ci-cd.md) |
| **B** | Tạo tài khoản AWS; Terraform `bootstrap`; deploy thử mockup `java/docs/vi/mockups` lên S3 + CloudFront | Có | Bootstrap đã apply. CloudFront đã bật sau khi AWS xác minh tài khoản |
| **C** | Phase 5: Spring Boot API + React | Không | **Xong** — Java 25, Spring Boot 4.2.1, `/api/v1` + `/actuator/health`. UI React cổng 5173. Lên server cần `--server.address=0.0.0.0` (mặc định chỉ `127.0.0.1`) |
| **D** | Terraform `envs/prod` (EC2 + CloudFront), `deploy.yml`, kiểm tra `/actuator/health` | Có | EC2 + CloudFront đã chạy PantryKeep. Health HTTPS ổn. Deploy app tay: [`../java/docs/prod-deploy.md`](../java/docs/prod-deploy.md). Chưa có `deploy.yml` |
| **E** | Phase 6 đăng nhập → public thật; backup SQLite lên S3 mỗi ngày | Có | Phase 6 xong. Cron backup đã nằm trong user-data EC2 |

### Checklist trước Bước B

- [x] Tạo tài khoản AWS; hiện gói Paid
- [x] Bật MFA cho root
- [x] IAM user `admin` + `aws login` (`aws sts get-caller-identity` chạy được)
- [x] Cài `terraform` ≥ 1.11 trên máy học (Homebrew `hashicorp/tap/terraform`)
- [x] Cài `aws` CLI v2 (Homebrew `awscli`)
- [x] Chọn region `ap-southeast-1`

---

## 7. Dọn dẹp

Dừng toàn bộ chi phí:

```bash
cd java/infra/terraform/envs/prod && terraform destroy
cd ../../bootstrap && terraform destroy
```

Sau đó mở **Billing and Cost Management** kiểm tra không còn tài nguyên tính phí (EC2, EBS snapshot, Elastic IP, S3 bucket).
