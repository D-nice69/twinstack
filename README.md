# TwinStack Lab

Hai project riêng, mỗi ngôn ngữ một sản phẩm. Mỗi project tự chứa code và `docs/`.

| Project | Sản phẩm | Tài liệu |
|---------|----------|----------|
| [`java/`](java/README.md) | PantryKeep — kho nhà | [`java/docs/`](java/docs/vi/README.md) |
| [`csharp/`](csharp/README.md) | BillCycle — hóa đơn định kỳ | [`csharp/docs/`](csharp/docs/vi/README.md) |

Mở từng project như một repo độc lập: `java/` hoặc `csharp/`.

## CI

[![Java CI](https://github.com/D-nice69/twinstack/actions/workflows/java-ci.yml/badge.svg)](https://github.com/D-nice69/twinstack/actions/workflows/java-ci.yml)

GitHub Actions chạy `mvn verify` (test + build jar, Java 25) cho `java/` mỗi lần push lên `main` hoặc mở pull request. Workflow: [`.github/workflows/java-ci.yml`](.github/workflows/java-ci.yml).

| Tài liệu | Nội dung |
|----------|----------|
| [`docs/ci-cd.md`](docs/ci-cd.md) | Luồng CI hiện tại, đọc kết quả, xử lý khi đỏ, kế hoạch CD |
| [`docs/aws-infra.md`](docs/aws-infra.md) | Kế hoạch hạ tầng AWS free tier + Terraform, lộ trình bước A–E |
| [`java/infra/terraform/README.md`](java/infra/terraform/README.md) | Code Terraform PantryKeep (Java). Chưa apply AWS |
| [`csharp/docs/aws-infra.md`](csharp/docs/aws-infra.md) | Kế hoạch AWS BillCycle; Terraform C# sẽ nằm ở `csharp/infra/terraform/` |
