# BillCycle — C#

Theo dõi hóa đơn định kỳ của một hộ: tiền nhà, internet, Netflix.

- SRS: [v0.1](docs/vi/srs/billcycle-v0.1/README.md), [v0.2](docs/vi/srs/billcycle-v0.2/README.md)
- Lộ trình: [docs/roadmap.md](docs/roadmap.md)
- CI/CD: [docs/ci-cd.md](docs/ci-cd.md)
- AWS: [docs/aws-infra.md](docs/aws-infra.md)

## Đang có

Console lưu SQLite `data/bills.db`. Thêm hóa đơn, xem đến hạn 7 ngày, đánh dấu đã trả, hoàn tác, tạm dừng, tiếp tục, hủy, báo cáo tháng. Mỗi kỳ hạn là một dòng riêng.

Web API và React chưa làm. Đăng nhập chưa có.

## Chạy

```bash
cd ~/Documents/twinstack-lab/csharp
dotnet run --project src/BillCycle.Cli
```

## Test

```bash
cd ~/Documents/twinstack-lab/csharp
dotnet test
dotnet format --verify-no-changes
```

Test dùng file SQLite tạm, không đụng `data/bills.db`.

## Code

```text
src/BillCycle.Domain/        quy tắc hóa đơn và kỳ hạn
src/BillCycle.Application/   SQLite, migration, Messages.resx
src/BillCycle.Cli/           menu console
tests/                       xUnit
```
