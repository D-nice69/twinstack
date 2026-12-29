## 1. Introduction

### 1.1 Document Purpose

**Product Name:** BillCycle

**Document Version:** v0.1-draft

**Intended Audience:**
- Người học (chủ dự án): implement BillCycle bằng C# và giải thích khi phỏng vấn
- Người phỏng vấn / reviewer: đọc phạm vi, quy tắc kỳ hạn, phân quyền, NFR
- Tester: lấy acceptance criteria từ FR và use case

### 1.2 Document Conventions

**Requirement ID Format:** `FR-XX-YY` (XX = số feature, YY = số thứ tự trong feature)

**Notation Conventions:**
- **Bold text:** tên actor, màn hình, trạng thái nghiệp vụ
- `Code/Technical terms:` identifier, enum, field, URL
- `TBD`: chưa chốt; kèm lý do
- `[Cần xác nhận]`: cần duyệt lại trước khi code

### 1.3 Project Scope

**Software Purpose:**
Khi **Chủ tài khoản** mở BillCycle, hệ thống hiện các khoản đến hạn trong 7 ngày và 30 ngày: tiền nhà 8.000.000 ₫ ngày 05, internet 250.000 ₫ ngày 15, Netflix 260.000 ₫ ngày 20. Chủ tài khoản đánh dấu đã trả; hệ thống ghi nhận thanh toán và tính kỳ đến hạn tiếp theo. **Người xem** chỉ mở lịch đến hạn và báo cáo tháng. Mục tiêu học: xây web C# hoàn chỉnh (auth, phân quyền, EF Core SQLite, ASP.NET Core Web API, React + TypeScript, `decimal` tiền VND) đủ để demo.

**Major Features:**
- F-01 Xác thực và phân quyền
- F-02 Quản lý hóa đơn định kỳ
- F-03 Lịch đến hạn 7/30 ngày
- F-04 Đánh dấu đã trả
- F-05 Tạm dừng và hủy
- F-06 Báo cáo chi tháng
- F-07 Quản lý thành viên

**Out of Scope:**
- Thanh toán thật qua ngân hàng, ví, cổng thẻ
- Kết nối sao kê ngân hàng
- Ứng dụng mobile native
- Nhiều hộ trên một bản cài
- Nhắc email/SMS — TBD nếu cần sau v0.1
- Đăng nhập Facebook — TBD phase sau
- Export/import JSON
- Đa tiền tệ

### 1.4 References

| Reference ID | Title | Version | Date | Source/URL |
|--------------|-------|---------|------|------------|
| REF-01 | .NET 11 STS / .NET 10 LTS support policy | — | 08/12/2026 | https://dotnet.microsoft.com/en-us/platform/support/policy/dotnet-core |
| REF-02 | ASP.NET Core 10 / EF Core Sqlite | 10.0.16 | 29/12/2026 | https://www.nuget.org/packages/Microsoft.EntityFrameworkCore.Sqlite/ |
| REF-03 | Mockup HTML BillCycle | v0.1 | 19/12/2026 | `docs/vi/mockups/index.html` |
| REF-04 | SRS PantryKeep | v0.1-draft | 19/12/2026 | project Java riêng: `../java/docs/vi/srs/pantrykeep-v0.1/README.md` |
