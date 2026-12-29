## 1. Introduction

### 1.1 Document Purpose

**Product Name:** PantryKeep

**Document Version:** v0.3-draft

**Intended Audience:**
- Người học (chủ dự án): dùng SRS để implement API Java và UI React, rồi giải thích tách tầng khi phỏng vấn
- Người phỏng vấn / reviewer: đọc phạm vi, use case, quy tắc nghiệp vụ, hợp đồng API, NFR
- Tester: lấy acceptance criteria từ từng FR và use case

### 1.2 Document Conventions

**Requirement ID Format:** `FR-XX-YY` (XX = số feature, YY = số thứ tự trong feature). Không đánh số lại khi sửa; ID đã bỏ thì để trống.

**Notation Conventions:**
- **Bold text:** tên actor, tên màn hình, tên trạng thái nghiệp vụ
- `Code/Technical terms:` identifier, enum, đường dẫn UI, đường dẫn API, tên field JSON
- `TBD`: chưa chốt; kèm lý do
- `[Cần xác nhận]`: đã có hướng nhưng cần người học duyệt lại trước khi code
- Đường dẫn không tiền tố (`/items`) là route React trên `http://localhost:5173`
- Đường dẫn `/api/v1/...` là API Spring trên `http://localhost:8080`

### 1.3 Project Scope

**Software Purpose:**
PantryKeep phục vụ hai không gian trên cùng một bản cài local.

Khi **Chủ hộ** mở app, UI và luồng giữ như v0.2: tồn kho nhà, hạn dùng, đi chợ, báo cáo hao hụt do bỏ hết hạn. **Thành viên hộ** xem kho và tick đã mua.

Khi **Admin shop** mở app, UI shop hiện giá vốn, giá bán, nút **Bán** trên mọi món, ghi hao hụt (hết hạn, hỏng, đổ), và báo cáo tháng: tồn cuối tháng, bán ra, tự tiêu thụ, hao hụt. **Thành viên shop** xem kho shop và giá, không bán, không sửa tồn.

Hộ là nhánh không phát sinh giao dịch bán. Một bản cài = một kho hộ + một kho shop, dữ liệu món tách theo `catalog` (`HOUSEHOLD` \| `SHOP`).

**Major Features:**
- F-01 Xác thực và phân quyền (email/mật khẩu, Google, seed admin hộ và admin shop)
- F-02 Quản lý món trong kho (hộ giữ form cũ; shop thêm giá)
- F-03 Tiêu dùng và điều chỉnh tồn (hộ giữ Bỏ hết hạn)
- F-04 Cảnh báo hạn dùng
- F-05 Danh sách đi chợ
- F-06 Báo cáo hao hụt hộ
- F-07 Quản lý thành viên theo nhóm vai
- F-08 Bán hàng shop
- F-09 Báo cáo tháng shop
- F-10 Hao hụt shop

**Out of Scope:**
- Ứng dụng mobile native
- Nhiều shop hoặc nhiều hộ trên cùng một bản cài
- Quét barcode / nhận diện ảnh
- Kết nối siêu thị, giao hàng, ví điện tử, hóa đơn điện tử
- Đồng bộ cloud
- Đăng nhập Facebook — TBD, phase sau
- Thông báo đẩy hệ điều hành — TBD nếu cần sau v0.3
- Export/import JSON
- UI Thymeleaf / form HTML phía server
- JWT trong `localStorage`
- Phục vụ bản build React từ Spring trên cùng cổng 8080
- Đóng gói `.jar` phát hành — chạy bằng Maven + Vite trên máy học
- Đổi UI hoặc luồng của vai hộ so với v0.2

### 1.4 References

| Reference ID | Title | Version | Date | Source/URL |
|--------------|-------|---------|------|------------|
| REF-01 | TwinStack Lab README | — | 28/12/2026 | `twinstack-lab/README.md` |
| REF-02 | Spring Boot 4.2.1 release | 4.2.1 | 17/12/2026 | https://spring.io/blog/2026/12/17/spring-boot-4-2-1-available-now/ |
| REF-03 | OpenJDK 25 | 25 | 16/09/2025 | https://openjdk.org/projects/jdk/25/ |
| REF-04 | Mockup HTML PantryKeep | v0.1 | 19/12/2026 | `docs/vi/mockups/index.html` |
| REF-05 | SRS BillCycle | v0.1-draft | 19/12/2026 | project C# riêng: `../csharp/docs/vi/srs/billcycle-v0.1/README.md` |
| REF-06 | React | 19.x — TBD bản vá lúc scaffold `java/web` | — | https://react.dev |
| REF-07 | Vite | 7.x — TBD bản vá lúc scaffold | — | https://vite.dev |
