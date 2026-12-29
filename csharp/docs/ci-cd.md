# CI/CD — BillCycle (C#)

Trạng thái: **chưa có workflow nào cho C#.** Tài liệu này là kế hoạch.

| Workflow | Việc | Khi nào |
|----------|------|---------|
| `csharp-ci.yml` | Build, format và test cho `csharp/**` | Phase 1b |
| `csharp-infra.yml` | `terraform fmt -check`, `validate`, `plan` trên PR; `apply` khi merge `main`, có duyệt tay | Bước 5 trong [`aws-infra.md`](aws-infra.md) |
| `csharp-deploy.yml` | Đưa BillCycle lên Lambda, S3 và CloudFront | Bước 5 |

Các file workflow nằm ở `.github/workflows/` tại gốc repo vì GitHub chỉ đọc ở đó. Path filter `csharp/**` giúp workflow chỉ chạy khi code C# đổi.

---

## 1. CI theo từng mức

| Mức | Việc | Phase C# |
|-----|------|----------|
| 1 | `global.json` khóa SDK; `dotnet build -c Release -warnaserror` | 1b |
| 1 | `.editorconfig` và `dotnet format --verify-no-changes` | 1b |
| 2 | `dotnet test` với xUnit; lưu kết quả khi đỏ | 1b |
| 2 | `packages.lock.json`, `dotnet restore --locked-mode`, quét gói NuGet có lỗ hổng | 2 |
| 2 | Dependabot cho `nuget` và `npm`, chỉ trong `csharp/` | 2 |
| 3 | Lint và build React; CodeQL cho C# và TypeScript | 5 |

**Quy ước:** action ghim bằng commit SHA, `permissions: contents: read`, hủy lần chạy cũ trên cùng nhánh.

Khi thêm test, tách `src/` và `tests/` theo Phase 1b trong [`roadmap.md`](roadmap.md). `BillCycle.csproj` đang ở gốc `csharp/` nên sẽ biên dịch cả file test nằm bên dưới.

---

## 2. Luồng deploy

```mermaid
flowchart LR
    Main["Merge main"] --> Test["Build + test"]
    Test --> Approve["Duyệt tay: production"]
    Approve --> Oidc["Xin quyền AWS qua OIDC"]
    Oidc --> Migrate["Chạy migration"]
    Migrate --> Fn["Publish Lambda version mới"]
    Fn --> Web["React lên S3, xóa cache CloudFront"]
    Web --> Smoke["Gọi /health"]
    Smoke -- "lỗi" --> Back["Trỏ alias về version cũ"]
```

- Migration phải tương thích với bản code cũ, vì rollback chỉ đổi code, không lùi database
- Deploy dùng `cancel-in-progress: false` để không bị hủy giữa chừng
- GitHub lấy quyền AWS tạm thời qua OIDC, không lưu access key
