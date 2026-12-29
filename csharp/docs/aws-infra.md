# Hạ tầng AWS — BillCycle (C#)

## Trạng thái

**Chưa tạo tài nguyên nào trên AWS.** Cập nhật ngày 29/12/2026.

**Tiêu chí chọn dịch vụ:** tốn 0 đồng hoặc cực ít **lâu dài**, không dựa vào credit hay hạn 6 tháng của gói Free. Hệ quả: không dùng thứ gì tính tiền theo giờ khi không có ai truy cập.

| Quyết định | Giá trị |
|-----------|---------|
| Kiến trúc | Serverless (mục 2) |
| Region | `ap-southeast-1` (Singapore) |
| Hạ tầng bằng code | Terraform ≥ 1.11 |
| CI/CD | GitHub Actions — xem [`ci-cd.md`](ci-cd.md) |
| Repo GitHub | Public — [D-nice69/twinstack](https://github.com/D-nice69/twinstack) |

---

## 1. Hạn mức miễn phí hằng tháng

Các hạn mức dưới đây lặp lại mỗi tháng, không hết sau 6 hay 12 tháng. Giá vượt mức là giá Singapore.

| Dịch vụ | Miễn phí mỗi tháng | Khi vượt | Nguồn |
|---------|-------------------|----------|-------|
| Lambda | 1 triệu request + 400.000 GB-giây | 0,20 USD/triệu request | [Lambda](https://aws.amazon.com/lambda/pricing/) |
| Aurora DSQL | 100.000 DPU + 1 GB dữ liệu | 9 USD/triệu DPU; 0,40 USD/GB | [DSQL](https://aws.amazon.com/rds/aurora/dsql/pricing/) |
| CloudFront | 1 TB tải ra | Theo vùng | [CloudFront](https://aws.amazon.com/cloudfront/pricing/pay-as-you-go/) |
| EventBridge Scheduler | 14 triệu lần gọi | 1 USD/triệu | [EventBridge](https://aws.amazon.com/eventbridge/pricing/) |
| SNS | 1 triệu request, 1.000 email | Rất nhỏ | [SNS](https://aws.amazon.com/sns/pricing/) |
| CloudWatch | 5 GB log, 10 alarm | Theo GB | [CloudWatch](https://aws.amazon.com/cloudwatch/pricing/) |
| SSM Parameter Store (standard) | Không tính phí | — | [SSM](https://aws.amazon.com/systems-manager/pricing/) |

Hai dịch vụ không có hạn mức miễn phí lâu dài nhưng rất rẻ:

| Dịch vụ | Giá | Với BillCycle |
|---------|-----|---------------|
| API Gateway HTTP API | 1,25 USD/triệu request | 50.000 request ≈ 0,06 USD |
| S3 | 0,025 USD/GB | 1 GB ≈ 0,03 USD |

---

## 2. Kiến trúc BillCycle

```mermaid
flowchart LR
    User["Người dùng"] -->|HTTPS| Cf["CloudFront"]
    Cf -->|"file tĩnh"| Web["S3: React"]
    Cf -->|"/api/*"| Gw["API Gateway HTTP API"]
    Gw --> Api["Lambda dotnet10: ASP.NET Core Web API"]
    Api --> Db[("Aurora DSQL")]
    Api --> Ssm["SSM Parameter Store"]
    Sch["EventBridge Scheduler"] --> Job["Lambda: nhắc hạn"]
    Job --> Db
    Job --> Sns["SNS email"]
    Gh["GitHub Actions"] -->|OIDC| Iam["IAM role deploy"]
```

| Thành phần | Vì sao chọn |
|-----------|-------------|
| S3 + CloudFront | Phục vụ React; có HTTPS và tên miền `*.cloudfront.net`, không phải mua domain |
| CloudFront chuyển `/api/*` | React và API chung một domain nên cookie đăng nhập hoạt động bình thường, không cần CORS |
| API Gateway HTTP API | Có throttling để chặn chi phí tăng đột biến |
| Lambda `dotnet10` | Chạy nguyên app ASP.NET Core qua [`Amazon.Lambda.AspNetCoreServer.Hosting`](https://www.nuget.org/packages/Amazon.Lambda.AspNetCoreServer.Hosting). AWS chưa có [managed runtime](https://docs.aws.amazon.com/lambda/latest/dg/lambda-runtimes.html) cho .NET 11 |
| Aurora DSQL | SQL tương thích PostgreSQL, dùng được EF Core, không có máy chạy nền |
| EventBridge Scheduler + SNS | Nhắc hạn (F-12, v0.3). Email không chứa số tiền |

### Chi phí ước tính

Giả định: 50.000 request/tháng, Lambda ARM 512 MB, trung bình 300 ms/request, dữ liệu dưới 1 GB.

| Khoản | Mức dùng | USD/tháng |
|-------|----------|-----------|
| Lambda | 7.500 / 400.000 GB-giây | 0 |
| API Gateway | 50.000 request | ~0,06 |
| Aurora DSQL | < 1 GB; DPU chưa đo | 0 nếu ≤ 100.000 DPU |
| S3 | < 1 GB | ~0,03 |
| CloudFront, SNS, Scheduler, SSM, CloudWatch | Dưới hạn mức | 0 |
| **Tổng** | | **~0,1** |

---

## 3. Lựa chọn database

SQLite không dùng được trên Lambda vì ổ đĩa mất theo từng instance.

| Phương án | Chi phí | Dùng lại EF Core | Nhận xét |
|-----------|---------|------------------|----------|
| **Aurora DSQL** | 0 trong hạn mức | Có | **Chọn**, cần thử trước (bên dưới) |
| DynamoDB | 0 trong hạn mức | Không | Phương án dự phòng; phải viết lại repository và lưu trữ Identity |
| RDS PostgreSQL | ~21 USD/tháng | Có | Loại: tính tiền theo giờ |
| SQLite trên EC2 | ~12 USD/tháng | Có | Loại: tính tiền theo giờ |

### Phải thử trước khi chốt DSQL

- **Phiên bản EF Core:** adapter chính thức [`Amazon.AuroraDsql.EntityFrameworkCore` 1.0.0](https://www.nuget.org/packages/Amazon.AuroraDsql.EntityFrameworkCore) được build với EF Core 9 và Npgsql EF 9. BillCycle dùng EF Core 10, **chưa rõ có chạy được không**. Nếu không, thử `UseNpgsql` cùng connector `Amazon.AuroraDsql.Npgsql`
- **Ghi đồng thời:** DSQL không khóa dòng. Khi xung đột, nó trả lỗi `40001` và app phải thử lại
- **Migration:** mỗi transaction chỉ chứa một câu DDL, nên migration có thể dừng giữa chừng
- **Foreign key:** tài liệu AWS ghi có hỗ trợ, README của adapter ghi không áp dụng. Kiểm tra thực tế, không dựa hoàn toàn vào FK
- **DPU:** đo lượng dùng thật trong tuần đầu

Bài thử: tạo bill → trả một kỳ → gửi trùng → hoàn tác. Đạt cả bốn thì chốt DSQL.

Bản local vẫn dùng SQLite theo SRS. Mỗi provider cần bộ migration EF Core riêng.

---

## 4. Lưu ý khi chạy ASP.NET Core trên Lambda

- **Data Protection key:** mặc định nằm trên đĩa nên sẽ mất khi Lambda đổi instance, khiến người dùng bị đăng xuất. Phải lưu key ở nơi bền, ví dụ SSM hoặc database
- **Cold start:** request đầu sau thời gian nghỉ sẽ chậm. Chưa đo; mục tiêu ≤ 200 ms trong SRS chỉ áp dụng cho bản local
- **Job nền:** `BackgroundService` không chạy ổn định trên Lambda; dùng Scheduler gọi Lambda riêng
- **Đóng gói:** deploy bằng file zip, không cần ECR

---

## 5. Tài khoản AWS

1. **Đăng ký bằng "Sign up for AWS (advanced)".** Kiểu đăng ký mới tự gán region theo quốc gia, [Việt Nam vào Mumbai](https://docs.aws.amazon.com/accounts/latest/reference/project-regions.html), và [không đổi được](https://docs.aws.amazon.com/accounts/latest/reference/sign-up-for-aws.html).
2. **Bắt đầu bằng gói Free.** Có 100 USD credit, và không bị trừ tiền thẻ trong lúc còn học.
3. **Nâng lên Paid trước tháng thứ 6.** Gói Free [hết hạn sau 6 tháng](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/free-tier-plans.html) và tài khoản bị khóa. Sau khi nâng, các hạn mức ở mục 1 vẫn áp dụng.
4. **Không bật IAM Identity Center khi còn gói Free.** Tham gia AWS Organizations làm gói Free tự chuyển sang Paid. Identity Center có thể tạo Organization, nhưng điểm này chưa xác nhận.
5. **Đăng nhập:** bật MFA cho root, tạo một IAM user quản trị có MFA cho việc hằng ngày.

`[Cần xác nhận]` Aurora DSQL có mở cho tài khoản gói Free hay không; kiểm tra trên Console.

---

## 6. Không dùng

| Dịch vụ | Lý do |
|---------|-------|
| EC2, RDS, ECS Fargate, Load Balancer | Tính tiền theo giờ dù không có truy cập |
| NAT Gateway | ~30+ USD/tháng. Lambda của BillCycle **không** đặt trong VPC nên không cần |
| App Runner | [Đóng với khách hàng mới](https://docs.aws.amazon.com/apprunner/latest/dg/apprunner-availability-change.html) |
| Secrets Manager | Tính phí theo secret; Parameter Store standard không tính phí |
| Route 53, domain riêng | Tốn phí; dùng `cloudfront.net` |
| Provisioned concurrency của Lambda | Tính tiền liên tục |

---

## 7. An toàn chi phí và bảo mật

**Chi phí:**
- [ ] AWS Budgets báo email ở 1 USD và 5 USD, tính chi phí **trước** credit
- [ ] Đặt throttling cho API Gateway và giới hạn concurrency cho Lambda
- [ ] CloudWatch Logs giữ 7 ngày
- [ ] S3 tự xóa bản build cũ
- [ ] Gắn tag `project=billcycle`; xem Billing hằng tuần trong tháng đầu

Budgets chỉ **cảnh báo**, không tự dừng dịch vụ.

**Bảo mật:**
- [ ] GitHub Actions dùng OIDC, không lưu access key
- [ ] Trust policy đúng định dạng mới. Repo tạo sau 15/07/2026 có [`sub` kèm ID](https://docs.github.com/en/actions/reference/security/oidc): `repo:D-nice69@66687568/twinstack@1514832691:environment:production`. In thử claim trước khi viết policy
- [ ] Deploy chỉ chạy qua GitHub Environment `production`, có duyệt tay
- [ ] Mật khẩu seed lấy từ SSM, không để trong repo
- [ ] Không commit `*.tfstate`, `*.tfvars`, `.terraform/`
- [ ] Bản demo chỉ chứa dữ liệu mẫu, không có số tài khoản thật

---

## 8. Lộ trình

| Bước | Việc | Cần AWS | Trạng thái |
|------|------|---------|-----------|
| **1** | CI (`csharp-ci.yml`) | Không | Chưa |
| **2** | BillCycle có Web API, React và đăng nhập | Không | Chưa |
| **3** | Tạo tài khoản AWS, Budgets, Terraform `bootstrap` | Có | Chưa |
| **4** | Thử EF Core với Aurora DSQL (mục 3) | Có | Chưa |
| **5** | Terraform `envs/prod` và `csharp-deploy.yml` | Có | Chưa |
| **6** | Nhắc hạn bằng Scheduler + SNS (F-12) | Có | Chưa |

Chỉ tạo tài khoản ở bước 3, vì 6 tháng của gói Free tính từ ngày tạo.

### Cấu trúc Terraform dự kiến

```text
csharp/infra/terraform/
  bootstrap/          chạy tay 1 lần, state local
    main.tf           S3 state bucket, OIDC provider, IAM role GitHub, Budgets
  envs/prod/
    backend.tf        backend "s3" { use_lockfile = true }
    main.tf           S3 web, CloudFront, API Gateway, Lambda, DSQL, SSM
    variables.tf
    outputs.tf        URL CloudFront
```

DSQL cluster cần bật deletion protection và `lifecycle { prevent_destroy = true }`.

---

## 9. Dọn dẹp

Tắt deletion protection và bỏ `prevent_destroy` của DSQL trước, rồi chạy:

```bash
cd csharp/infra/terraform/envs/prod && terraform destroy
cd ../../bootstrap && terraform destroy
```

Sau đó mở **Billing and Cost Management** để kiểm tra không còn tài nguyên tính phí.
