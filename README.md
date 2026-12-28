# TwinStack Lab

Hai project riêng, mỗi ngôn ngữ một sản phẩm. Mỗi project tự chứa code và `docs/`.

| Project | Sản phẩm | Tài liệu |
|---------|----------|----------|
| [`java/`](java/README.md) | PantryKeep — kho nhà | [`java/docs/`](java/docs/vi/README.md) |
| [`csharp/`](csharp/README.md) | BillCycle — hóa đơn định kỳ | [`csharp/docs/`](csharp/docs/vi/README.md) |

Mở từng project như một repo độc lập: `java/` hoặc `csharp/`.

## CI

[![Java CI](https://github.com/D-nice69/twinstack/actions/workflows/java-ci.yml/badge.svg)](https://github.com/D-nice69/twinstack/actions/workflows/java-ci.yml)

GitHub Actions chạy `mvn test` cho `java/` mỗi lần push lên `main` hoặc mở pull request. Workflow: [`.github/workflows/java-ci.yml`](.github/workflows/java-ci.yml).
