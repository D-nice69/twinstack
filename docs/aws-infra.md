# Hạ tầng AWS — PantryKeep

## Trạng thái

**Chưa tạo tài nguyên nào trên AWS.** Code Terraform Java đã có trong [`java/infra/terraform/`](../java/infra/terraform/README.md). Chưa `apply`. BillCycle dùng thư mục riêng `csharp/infra/terraform/` khi làm C#.

| Quyết định | Giá trị |
|-----------|---------|
| Tài khoản AWS | Tạo mới, gói Free (credit) |
| Repo GitHub | Public — [D-nice69/twinstack](https://github.com/D-nice69/twinstack) |
| Hạ tầng bằng code | Terraform ≥ 1.11 |
| CI/CD | GitHub Actions — xem [`ci-cd.md`](ci-cd.md) |
| App deploy | Java PantryKeep (sau Phase 5 Spring Boot). C# BillCycle chưa nằm trong kế hoạch |

---

## 1. Free tier AWS hiện tại — đọc trước khi tạo tài khoản

Tài khoản tạo từ **15/07/2025** trở đi:

- Nhận **100 USD** credit khi đăng ký, thêm tối đa **100 USD** khi làm các hoạt động AWS gợi ý.
- Gói Free dùng tối đa **6 tháng** hoặc tới khi hết credit, cái nào đến trước.
- Hết gói Free mà không nâng lên Paid: AWS **tạm khóa tài khoản**, giữ dữ liệu **90 ngày**, sau đó xóa vĩnh viễn.
- EC2 được dùng: `t3.micro`, `t3.small`, `t4g.micro`, `t4g.small`, `c7i-flex.large`, `m7i-flex.large` (kiểm tra lại trên Console vì danh sách có thể đổi).

Nguồn: [AWS Free Tier FAQ](https://aws.amazon.com/free/free-tier-faqs/), [EC2 Free Tier usage](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-free-tier-usage.html).

"Chỉ dùng free tier" ở project này nghĩa là:

1. Chạy bằng credit trong 6 tháng.
2. Chọn dịch vụ rẻ để credit không cạn sớm.
3. Có cảnh báo ngân sách và `terraform destroy` để dọn sạch bất cứ lúc nào.

Trước tháng thứ 6 phải quyết: nâng Paid (ước tính ~10 USD/tháng) hoặc destroy hết.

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
- Security group EC2: chỉ cho CloudFront vào cổng app; **không** mở 22.
- **Phase 5 chưa có đăng nhập**: ai có link cũng sửa được kho. Trước Phase 6 chỉ chạy bản demo, dữ liệu tự reset mỗi ngày. Mở public thật sau Phase 6.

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
| **B** | Tạo tài khoản AWS; Terraform `bootstrap`; deploy thử mockup `java/docs/vi/mockups` lên S3 + CloudFront | Có | Code Terraform đã viết; chưa `apply` |
| **C** | Phase 5: Spring Boot API + React | Không | **Xong** — Java 25, Spring Boot 4.2.1, `/api/v1` + `/actuator/health`. UI React cổng 5173. Lên server cần `--server.address=0.0.0.0` (mặc định chỉ `127.0.0.1`) |
| **D** | Terraform `envs/prod` (EC2 + CloudFront), `deploy.yml`, kiểm tra `/actuator/health` | Có | Code `envs/prod` đã viết; chưa `apply`; chưa có `deploy.yml` |
| **E** | Phase 6 đăng nhập → public thật; backup SQLite lên S3 mỗi ngày | Có | Phase 6 xong. Cron backup đã nằm trong user-data EC2; chưa chạy trên AWS |

### Checklist trước Bước B

- [ ] Tạo tài khoản AWS mới (gói Free)
- [ ] Bật MFA cho root
- [ ] Tạo user quản trị qua IAM Identity Center, đăng nhập bằng user này
- [x] Cài `terraform` ≥ 1.11 trên máy học (Homebrew `hashicorp/tap/terraform`)
- [x] Cài `aws` CLI v2 (Homebrew `awscli`)
- [ ] `aws configure sso` và `aws sts get-caller-identity` chạy được
- [ ] Chọn region `ap-southeast-1`

---

## 7. Dọn dẹp

Dừng toàn bộ chi phí:

```bash
cd java/infra/terraform/envs/prod && terraform destroy
cd ../../bootstrap && terraform destroy
```

Sau đó mở **Billing and Cost Management** kiểm tra không còn tài nguyên tính phí (EC2, EBS snapshot, Elastic IP, S3 bucket).
