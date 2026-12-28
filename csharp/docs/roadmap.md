# Lộ trình C# — BillCycle

Học **C# trước**. Mỗi phase chỉ sang bước sau khi acceptance đạt và bạn giải thích được concept.

Hướng Phase 1: **console** (terminal). Web, login, SQLite để phase sau.

Máy học hiện dùng **.NET 10**. SRS ghi .NET 11; nâng SDK khi tới phase web nếu cần.

Chi tiết Phase 0: [`phase-0.md`](phase-0.md)  
Chi tiết Phase 1: [`phase-1.md`](phase-1.md)

| Phase | Mục tiêu | Concept C# |
|-------|----------|------------|
| 0 | Setup, in được chữ từ `dotnet run` | SDK, `.csproj`, top-level statements |
| **1** | **Domain + console: thêm/list hóa đơn, tính ngày đến hạn** | class, enum, `List<T>`, `decimal`, `DateOnly` |
| 2 | Lưu SQLite bằng EF Core | DbContext, migration, LINQ |
| 3 | Đã trả, tạm dừng/hủy, lịch 7/30 ngày, báo cáo tháng | transaction, `GroupBy`, quy tắc kỳ hạn |
| 4 | Unit test domain | xUnit |
| 5 | Web Razor Pages theo mockup, chưa auth | ASP.NET Core, form, layout |
| 6 | Đăng nhập email + seed admin | Identity, cookie |
| 7 | Vai OWNER/VIEWER/PENDING + Google | authorization, OAuth |

Java/PantryKeep làm sau, không chặn lộ trình C#.

---

## Phase 0 — Setup

- [x] Cài .NET 10 SDK
- [x] `dotnet run` chạy được BillCycle
- [ ] Tự chạy lại được trên terminal mới
- [ ] Viết Phase 0 vào [`diff-journal.md`](diff-journal.md)

Phase 0 đã chạy được. Hai ô cuối làm nốt nếu chưa ghi journal.

---

## Phase 1 — Domain + console (đang tới)

Làm theo [`phase-1.md`](phase-1.md).

### Mục tiêu
App console BillCycle: thêm 3 hóa đơn mẫu, xem danh sách, xem đến hạn 7 ngày. Dữ liệu nằm trong bộ nhớ, tắt app là mất.

### Acceptance
- [ ] `dotnet run` mở menu BillCycle
- [ ] Thêm được tiền nhà, internet, Netflix
- [ ] Amount sai → báo lỗi tiếng Việt, app không crash
- [ ] Ngày 19/12/2026: internet ngày 15 → kỳ tới 15/01/2027; Netflix ngày 20 → 20/12/2026
- [ ] `due --days 7` (hoặc menu tương đương) hiện Netflix, không hiện tiền nhà hạn 05/01
- [ ] Tự viết lại quy tắc `NextDueDate` cho `MONTHLY` mà không nhìn code cũ

### Cố ý chưa làm
Razor Pages, login, SQLite, đánh dấu đã trả, báo cáo tháng.

---

## Phase 2 — SQLite

Lưu bill vào `data/bills.db`. Restart app vẫn còn dữ liệu.

Concept: EF Core, `DbContext`, migration, LINQ `Where` / `OrderBy`.

---

## Phase 3 — Kỳ hạn và báo cáo

Đánh dấu đã trả, tạm dừng/hủy, lịch 7/30 ngày, báo cáo chi tháng. Khớp UC-06 đến UC-09 trong SRS.

Concept: `decimal` cộng tổng, transaction khi trả tiền + dời `NextDueDate`.

---

## Phase 4 — Unit tests

xUnit cho validation và `NextDueDate`. Không cần test menu console sâu.

Tối thiểu:
- amount `0` → lỗi
- dueDay `31` với MONTHLY → lỗi
- MONTHLY ngày 15, hôm nay 19/12/2026 → 15/01/2027

---

## Phase 5 — Web Razor Pages

Đưa domain lên trình duyệt theo mockup `docs/vi/mockups/`. Chưa login.

---

## Phase 6–7 — Auth

Seed `admin@local`, đăng ký email, rồi phân quyền và Google. Khớp F-01 và F-07.

---

## Cách đo “học hiệu quả”

Sau mỗi phase tự hỏi:

1. Mình giải thích được `decimal` khác `double` chỗ nào khi lưu tiền?
2. Mình tạo lại project console từ đầu trong dưới 10 phút không?
3. Journal tuần này có ≥ 5 dòng thật không?

Nếu cả 3 = có → sang phase sau. Nếu không → làm lại bài nhỏ, đừng nhảy phase.
