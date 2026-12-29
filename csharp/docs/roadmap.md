# Lộ trình C# — BillCycle

Cập nhật 29/12/2026. Stack: .NET 10, ASP.NET Core Web API (Controllers), EF Core + SQLite, React + TypeScript.

Tài liệu nguồn: [SRS v0.1](vi/srs/billcycle-v0.1/README.md), [SRS v0.2](vi/srs/billcycle-v0.2/README.md), [CI/CD](ci-cd.md), [AWS](aws-infra.md).

| Phase | Mục tiêu | Spec | Concept chính | Trạng thái |
|-------|----------|------|---------------|-----------|
| 0 | Setup | — | SDK, `.csproj` | Xong phần chạy được |
| 1 | Console: thêm, list, đến hạn | F-02, F-03 | class, enum, `List<T>`, `decimal`, `DateOnly` | Xong phần code |
| 1b | Tách solution, xUnit, CI | F-02 | project reference, unit test, `.resx` | Xong trên máy; CI chạy sau khi push |
| 2 | Lưu SQLite, sổ kỳ hạn | F-02, F-08 | EF Core, migration, LINQ, `async` | Xong phần lưu và sinh kỳ |
| 3 | Trả, hoàn tác, tạm dừng, báo cáo | F-03–F-06, F-08 | transaction, concurrency, `GroupBy` | Console chạy được; chưa đủ test AC |
| 4 | Web API | F-02–F-06, F-08 | controller, DI, `ProblemDetails`, OpenAPI | Chưa |
| 5 | Giao diện React | F-02–F-06, F-08 | TanStack Query, form, i18n | Chưa |
| 6 | Đăng nhập, phân quyền, thành viên | F-01, F-07 | Identity, cookie, policy, antiforgery | Chưa |
| 7 | Đăng nhập Google | F-01 | OAuth | Chưa |
| 8 | Hóa đơn biến động | F-09 | strategy, nullable, làm tròn | Chưa |
| 9 | Mã VietQR | F-14 | `Span<T>`, CRC-16, TLV | Chưa |
| 10 | Deploy AWS | — | Lambda, Terraform, OIDC | Chưa |
| 11 | Nhắc hạn | F-12 (chưa có spec) | Scheduler, idempotency | Chưa |

---

## Quy trình cho mỗi spec mới

**Test cũ phải xanh hết thì mới được bắt đầu spec mới.** Áp dụng từ Phase 1b, khi đã có project test.

```mermaid
flowchart LR
    Base["1. dotnet test: xanh hết"] --> Spec["2. Đọc spec, liệt kê AC"]
    Spec --> Red["3. Viết test cho AC, thấy đỏ"]
    Red --> Green["4. Code tối thiểu cho xanh"]
    Green --> Clean["5. Dọn code, vẫn xanh"]
    Clean --> Verify["6. Build, test, format"]
    Verify --> Close["7. Tick roadmap, ghi journal"]
    Base -- "có test đỏ" --> Fix["Sửa trước, chưa làm spec mới"]
    Fix --> Base
```

Chạy ở `csharp/` trước khi coi là xong:

```bash
dotnet build -warnaserror
dotnet test
dotnet format --verify-no-changes
```

Rule cho AI nằm ở `../.cursor/rules/csharp-*.mdc`, cùng nội dung với quy trình này.

---

## Cấu trúc code đích

```text
csharp/
├── BillCycle.slnx
├── global.json               # khóa SDK 10
├── Directory.Build.props     # nullable, warning là lỗi
├── .editorconfig
├── src/
│   ├── BillCycle.Domain/       # quy tắc kỳ hạn, tiền; không dùng package ngoài
│   ├── BillCycle.Application/  # use case, DbContext, migration, Messages.resx
│   ├── BillCycle.Api/          # controller, auth            (Phase 4)
│   └── BillCycle.Cli/          # menu console
├── tests/
│   ├── BillCycle.Domain.Tests/
│   ├── BillCycle.Application.Tests/
│   └── BillCycle.Api.Tests/    #                             (Phase 4)
└── web/                        # React                       (Phase 5)
```

`Domain` không biết database và web. `Api` và `Cli` cùng gọi `Application`, nên quy tắc chỉ viết một lần.

Tên là `BillCycle.Cli`, không phải `BillCycle.Console`: namespace đó sẽ che mất `System.Console`.

---

## Phase 0 — Setup

Chi tiết: [`phase-0.md`](phase-0.md)

- [x] Cài .NET 10 SDK
- [x] `dotnet run` chạy được BillCycle
- [ ] Tự chạy lại được trên terminal mới
- [ ] Viết Phase 0 vào [`diff-journal.md`](diff-journal.md)

---

## Phase 1 — Domain + console

Làm theo [`phase-1.md`](phase-1.md). Dữ liệu nằm trong bộ nhớ, tắt app là mất. Phase này chưa có test tự động.

**Đã có:** `Domain/BillingCycle.cs`.

**Xong khi:**
- [ ] `dotnet run` mở menu BillCycle
- [ ] Thêm được tiền nhà, internet, Netflix
- [ ] Amount sai → báo lỗi tiếng Việt, app không crash
- [ ] Ngày 19/12/2026: internet ngày 15 → kỳ tới 15/01/2027; Netflix ngày 20 → 20/12/2026
- [ ] Đến hạn 7 ngày hiện Netflix, không hiện tiền nhà hạn 05/01
- [ ] Tự viết lại `NextDueDate` cho `Monthly` mà không nhìn code cũ

---

## Phase 1b — Tách solution, test, CI

Bước bắt buộc trước Phase 2. Từ đây mọi spec đều theo quy trình ở trên.

### 1. Tách project

Commit Phase 1 trước, rồi chạy ở `csharp/`:

```bash
dotnet new globaljson --sdk-version 10.0.405 --roll-forward latestFeature
dotnet new sln -n BillCycle
dotnet new classlib -n BillCycle.Domain -o src/BillCycle.Domain
dotnet new classlib -n BillCycle.Application -o src/BillCycle.Application
rm src/*/Class1.cs

mkdir -p src/BillCycle.Cli
mv BillCycle.csproj src/BillCycle.Cli/BillCycle.Cli.csproj
mv Program.cs src/BillCycle.Cli/
mv Domain/*.cs src/BillCycle.Domain/ && rmdir Domain

dotnet new xunit -n BillCycle.Domain.Tests -o tests/BillCycle.Domain.Tests
dotnet new xunit -n BillCycle.Application.Tests -o tests/BillCycle.Application.Tests

dotnet add src/BillCycle.Application reference src/BillCycle.Domain
dotnet add src/BillCycle.Cli reference src/BillCycle.Application
dotnet add tests/BillCycle.Domain.Tests reference src/BillCycle.Domain
dotnet add tests/BillCycle.Application.Tests reference src/BillCycle.Application
dotnet sln add src/*/*.csproj tests/*/*.csproj
```

Từ đây chạy console bằng `dotnet run --project src/BillCycle.Cli`.

### 2. Cấu hình chung

Tạo `Directory.Build.props`:

```xml
<Project>
  <PropertyGroup>
    <TargetFramework>net10.0</TargetFramework>
    <Nullable>enable</Nullable>
    <ImplicitUsings>enable</ImplicitUsings>
    <TreatWarningsAsErrors>true</TreatWarningsAsErrors>
    <AnalysisLevel>latest-recommended</AnalysisLevel>
    <EnforceCodeStyleInBuild>true</EnforceCodeStyleInBuild>
  </PropertyGroup>
</Project>
```

Chạy `dotnet new editorconfig`, rồi sửa hai chỗ trong `.editorconfig`:
- Đổi `insert_final_newline` thành `true`
- Thêm vào cuối file, để tên test được dùng dấu `_`:

```ini
[tests/**/*.cs]
dotnet_diagnostic.CA1707.severity = none
```

Chạy `dotnet format` một lần để sửa định dạng code cũ.

### 3. Test cho code Phase 1

| Test | Kỳ vọng |
|------|---------|
| Amount `0`, `-1`, `250000.5` | Bị từ chối |
| `Monthly` dueDay `0`, `29`, `31` | Bị từ chối |
| `Monthly` ngày 15, 19, 20; hôm nay 19/12/2026 | 15/01/2027, 19/12/2026, 20/12/2026 |
| Tên trùng khác hoa thường | Bị từ chối |
| Đến hạn 7 ngày | Chỉ có Netflix |

### 4. Làm theo test trước, code sau

- `Weekly`: dueDay 1 (thứ Hai), hôm nay 19/12/2026 → 21/12/2026
- `Yearly` có `DueMonth`: ngày 10 tháng 3 → 10/03/2027
- `DomainException(code, args)` thay cho `ArgumentException`; câu tiếng Việt chuyển vào `Messages.resx`

### 5. CI

Tạo `.github/workflows/csharp-ci.yml` theo mức 1 và phần `dotnet test` của mức 2 trong [`ci-cd.md`](ci-cd.md).

**Xong khi:**
- [ ] Build, test, format đều qua trên máy
- [ ] Menu console chạy như Phase 1
- [ ] Không còn câu tiếng Việt viết thẳng trong `src/`
- [ ] CI xanh trên GitHub; cố ý làm hỏng một test thì CI đỏ

---

## Phase 2 — SQLite và sổ kỳ hạn

**Spec:** F-02, F-08 (FR-08-01), [dữ liệu v0.2](vi/srs/billcycle-v0.2/5-data-requirements.md). Làm bảng `BillPeriod` ngay từ migration đầu để khỏi phải sửa lại.

| Thứ tự | Test trước | Code sau |
|--------|-----------|----------|
| 1 | Sinh kỳ từ `firstDueDate`: 15/11, 15/12, 15/01 (AC-08-01) | `BillPeriod`, hàm sinh kỳ trong `Bill` |
| 2 | Chạy sinh kỳ hai lần không trùng (BR-F08-02) | Bỏ qua kỳ đã có |
| 3 | Đổi dueDay 15 → 20 khi đã trả tháng 12 (AC-08-06) | `ChangeSchedule` |
| 4 | Lưu rồi mở lại vẫn đủ dữ liệu, tiền không lệch | `BillCycleDbContext`, converter tiền, migration đầu |
| 5 | Hai kỳ cùng `BillId` + `DueDate` bị DB từ chối | Unique index |
| 6 | Tên của bill đã hủy dùng lại được (BR-05-04) | `CreateBill` |

Cài công cụ migration cho riêng project:

```bash
dotnet new tool-manifest
dotnet tool install dotnet-ef --version 10.0.16
```

**Xong khi:**
- [ ] Restart app vẫn còn dữ liệu trong `data/bills.db`
- [ ] Test chạy trên SQLite tạm, không đụng `data/bills.db`
- [ ] "Hôm nay" lấy từ `TimeProvider` theo giờ Việt Nam; có test lúc 00:30
- [ ] Giải thích được vì sao tiền lưu dạng số nguyên trong SQLite

---

## Phase 3 — Nghiệp vụ

**Spec:** F-03, F-04, F-05, F-06, F-08. Vẫn dùng console.

| Thứ tự | Use case | AC phải có test |
|--------|----------|-----------------|
| 1 | `ListDuePeriods` 7/30 ngày | AC-08-01, FR-03-01, FR-03-02, FR-03-04 |
| 2 | `PayPeriod` | AC-08-02; `paidOn` sau hôm nay bị từ chối |
| 3 | `VoidPayment` | AC-08-03 |
| 4 | `SkipPeriod`, `UnskipPeriod` | UC-10 mục 3.1, 3.2 |
| 5 | `PauseBill`, `ResumeBill`, `CancelBill` | AC-08-04, AC-08-05, FR-05-03 |
| 6 | `GetMonthlyReport` | FR-06-01, FR-06-02; tháng không có dữ liệu → 0 ₫ |

**Xong khi:**
- [ ] Mỗi AC trong bảng có ít nhất một test ghi ID
- [ ] Hai request trả cùng kỳ chỉ tạo một Payment
- [ ] Giải thích được `version` chặn trả trùng thế nào

---

## Phase 4 — Web API

**Spec:** bảng API trong F-08; endpoint cho F-02 và F-06 cần bổ sung vào SRS trước khi code. Chưa có đăng nhập, chỉ nghe `localhost`.

- [ ] Bổ sung bảng API của F-02 và F-06 vào SRS
- [ ] Tạo `BillCycle.Api` bằng `dotnet new webapi --use-controllers` và `BillCycle.Api.Tests`
- [ ] Test trước cho từng endpoint: thành công, 400, 404, 409
- [ ] `IExceptionHandler` trả `ProblemDetails` có `code` và `detail` tiếng Việt
- [ ] OpenAPI bật ở môi trường Development
- [ ] `GET /health` kiểm tra được database

**Xong khi:**
- [ ] Controller không chứa quy tắc nghiệp vụ và không gọi `DbContext`
- [ ] Trả trùng kỳ qua HTTP nhận 409 với câu đúng như SRS
- [ ] Giải thích được scoped khác singleton

---

## Phase 5 — React

**Spec:** các màn trong [mockup](vi/mockups/index.html), F-08.

- [ ] Bổ sung mockup còn thiếu: `/bills/{id}`, hộp thoại tiếp tục
- [ ] Tạo `web/` bằng Vite; bật TypeScript `strict`; cài Vitest
- [ ] Sinh kiểu TypeScript từ OpenAPI
- [ ] Dashboard: tab 7/30 ngày, nhóm Quá hạn, nút Đã trả
- [ ] Danh sách, form, chi tiết hóa đơn: trả, hoàn tác, bỏ qua, tạm dừng
- [ ] Báo cáo tháng
- [ ] CI build và test React; bật CodeQL

**Xong khi:**
- [ ] Mỗi màn có trạng thái đang tải, lỗi, trống, có dữ liệu
- [ ] Nhãn nằm trong `vi.json`; lỗi nghiệp vụ lấy từ API
- [ ] Demo được: tạo Internet → trả → hoàn tác → xem báo cáo

---

## Phase 6 — Đăng nhập và phân quyền

**Spec:** F-01, F-07, UC-01, UC-02, UC-04.

- [ ] Test trước: chưa đăng nhập → 401; `VIEWER` gọi từng endpoint ghi → 403; `PENDING` không đọc được hóa đơn
- [ ] Identity + EF Core, cookie `HttpOnly`, seed `admin@local`
- [ ] Mặc định mọi endpoint cần đăng nhập
- [ ] Antiforgery cho mọi request ghi
- [ ] Màn đăng nhập, đăng ký, chờ duyệt, thành viên

**Xong khi:**
- [ ] Có test 403 của `VIEWER` cho **mọi** endpoint ghi
- [ ] Mật khẩu seed đọc từ cấu hình, không nằm trong repo

---

## Phase 7 — Google

**Spec:** UC-03, FR-01-05, FR-01-06.

- [ ] Test trước: thiếu cấu hình Google thì đăng nhập email vẫn chạy
- [ ] Trùng email xử lý đúng UC-03
- [ ] Client secret nằm trong User Secrets

---

## Phase 8 — Hóa đơn biến động

**Spec:** [F-09](vi/srs/billcycle-v0.2/features/f-09-hoa-don-bien-dong.md), UC-11.

- [ ] Test trước cho AC-09-01 đến AC-09-05
- [ ] Migration thêm `amountType`, `actualAmount`; hóa đơn cũ thành `FIXED`
- [ ] API `setActualAmount`, nhãn "ước tính" trên React

---

## Phase 9 — Mã VietQR

**Spec:** [F-14](vi/srs/billcycle-v0.2/features/f-14-ma-vietqr.md), UC-12.

- [ ] **Trước khi code:** đối chiếu định dạng với tài liệu NAPAS, bỏ hết `[Cần xác nhận]` trong F-14
- [ ] Test trước: CRC của `123456789` = `29B1` (AC-14-02), rồi AC-14-01, 03, 04
- [ ] `VIEWER` gọi API QR → 403 (FR-14-03)
- [ ] Quét thử bằng hai app ngân hàng (AC-14-05)

---

## Phase 10 — Deploy AWS

Làm theo [`aws-infra.md`](aws-infra.md) bước 3–5.

- [ ] Phase 6 xong và toàn bộ test xanh
- [ ] Budgets hoạt động trước khi tạo dịch vụ khác
- [ ] Thử EF Core với Aurora DSQL: tạo, trả, gửi trùng, hoàn tác
- [ ] Terraform, deploy qua OIDC có duyệt tay
- [ ] Thử rollback một lần
- [ ] Xem Billing sau 7 ngày, so với ước tính

---

## Phase 11 — Nhắc hạn

- [ ] Viết spec F-12 trước
- [ ] Test trước: mỗi kỳ chỉ nhắc một lần dù job chạy lại; email không chứa số tiền
- [ ] EventBridge Scheduler → Lambda → SNS

---

## Cách đo "học hiệu quả"

Sau mỗi phase tự hỏi:

1. Mình giải thích được concept chính của phase mà không mở tài liệu không?
2. Mình chỉ ra được test nào chứng minh từng AC không?
3. Journal có ≥ 5 dòng thật không?

Nếu cả 3 = có → sang phase sau. Nếu không → làm lại bài nhỏ, đừng nhảy phase.
