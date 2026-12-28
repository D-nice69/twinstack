## 1. Introduction

### 1.1 Document Purpose

**Product Name:** PantryKeep

**Document Version:** v0.1-draft

**Intended Audience:**
- Người học (chủ dự án): dùng SRS để implement PantryKeep bằng Java và giải thích quyết định khi phỏng vấn
- Người phỏng vấn / reviewer: đọc phạm vi, use case, quy tắc nghiệp vụ, NFR
- Tester: lấy acceptance criteria từ từng FR và use case

### 1.2 Document Conventions

**Requirement ID Format:** `FR-XX-YY` (XX = số feature, YY = số thứ tự trong feature)

**Notation Conventions:**
- **Bold text:** tên actor, tên màn hình, tên trạng thái nghiệp vụ
- `Code/Technical terms:` identifier, enum, đường dẫn, tên field
- `TBD`: chưa chốt; kèm lý do
- `[Cần xác nhận]`: đã có hướng nhưng cần người học duyệt lại trước khi code

### 1.3 Project Scope

**Software Purpose:**
Khi **Chủ hộ** mở PantryKeep trên trình duyệt local, hệ thống hiển thị tồn kho hiện tại, món sắp hết hạn trong 3 ngày, và món đã chạm ngưỡng đi chợ. Chủ hộ thêm món mới (ví dụ sữa tươi 1 lít, hạn 22/12/2026, vị trí Tủ lạnh), trừ số lượng khi dùng, và xem báo cáo món đã bỏ vì hết hạn. **Thành viên hộ** xem kho và tick món đã mua trên danh sách đi chợ. Mục tiêu học: xây một ứng dụng Java web hoàn chỉnh (auth, phân quyền, SQLite, UI server-side) đủ để demo.

**Major Features:**
- F-01 Xác thực và phân quyền (email/mật khẩu, Google, seed admin)
- F-02 Quản lý món trong kho
- F-03 Tiêu dùng và điều chỉnh tồn
- F-04 Cảnh báo hạn dùng
- F-05 Danh sách đi chợ
- F-06 Báo cáo hao hụt
- F-07 Quản lý thành viên hộ

**Out of Scope:**
- Ứng dụng mobile native
- Nhiều hộ gia đình trên cùng một bản cài (multi-tenant)
- Quét barcode / nhận diện ảnh
- Kết nối siêu thị, giao hàng, ví điện tử
- Đồng bộ cloud
- Đăng nhập Facebook — TBD, phase sau
- Thông báo đẩy hệ điều hành — TBD nếu cần sau v0.1
- Export/import JSON
- Đóng gói `.jar` phát hành — v0.1 chạy bằng Maven trên máy học

### 1.4 References

| Reference ID | Title | Version | Date | Source/URL |
|--------------|-------|---------|------|------------|
| REF-01 | TwinStack Lab README | — | 19/12/2026 | `twinstack-lab/README.md` |
| REF-02 | Spring Boot 4.2.1 release | 4.2.1 | 17/12/2026 | https://spring.io/blog/2026/12/17/spring-boot-4-2-1-available-now/ |
| REF-03 | OpenJDK 25 | 25 | 16/09/2025 | https://openjdk.org/projects/jdk/25/ |
| REF-04 | Mockup HTML PantryKeep | v0.1 | 19/12/2026 | `docs/vi/mockups/index.html` |
| REF-05 | SRS BillCycle | v0.1-draft | 19/12/2026 | project C# riêng: `../csharp/docs/vi/srs/billcycle-v0.1/README.md` |
