## 7. Non-Functional Requirements (Quality Attributes)

PantryKeep là app cá nhân, dữ liệu nhỏ. NFR dưới đây vẫn đo được để giải thích khi phỏng vấn: vì sao chọn SQLite, vì sao tính hạn lúc đọc, vì sao index cột nào.

### 7.1 Usability

**Requirements:**
- **Ease of Use:** Chủ hộ thêm một món mới từ dashboard trong tối đa 30 giây với dữ liệu mẫu `Sữa tươi / 2 hộp / Tủ lạnh / hạn 22/12/2026`
- **Ease of Learning:** Thành viên hộ mở app, thấy kho và danh sách đi chợ, không cần hướng dẫn dài hơn một trang
- **Accessibility:** mọi input có `<label>`; nút chính dùng được bằng bàn phím; badge hạn không chỉ dựa vào màu (kèm chữ)
- **Error Handling:** thông báo tiếng Việt nêu field sai và giá trị hiện tại khi liên quan tồn kho

**UI Design Standards:**
- Một hành động chính trên mỗi màn (ví dụ **Thêm món**, **Lưu điều chỉnh**)
- Menu ẩn mục Chủ hộ đối với Thành viên: Thêm món, Điều chỉnh tồn, Báo cáo, Thành viên

**NFR-01:** Người dùng đã đăng nhập hoàn thành luồng thêm món mẫu trong ≤ 30 giây trên máy học.

### 7.2 Performance

| Operation | Response Time Requirement |
|-----------|---------------------------|
| `GET` danh sách kho (≤ 2.000 món) | ≤ 200 ms phía server trên máy học |
| Lọc kho theo vị trí + trạng thái hạn | ≤ 200 ms |
| Ghi một biến động tồn | ≤ 150 ms |
| Tính dashboard cảnh báo hạn | ≤ 200 ms |

**Throughput Requirements:**
- 1 hộ, tối đa 5 phiên trình duyệt đồng thời
- Không yêu cầu RPS kiểu hệ thống công cộng

**NFR-02:** Mọi truy vấn danh sách dùng phân trang 50 dòng khi số món > 50; index SQLite trên `item.location`, `item.expiryDate`, `item.quantity`.

**NFR-03:** Trạng thái hạn (`FRESH`, `SOON`, `EXPIRED`, `NONE`) tính lúc đọc theo ngày `Asia/Ho_Chi_Minh`; không cần job nền ở v0.1. Giải thích: dữ liệu nhỏ, tránh lệch ngày nếu job chạy sai múi giờ.

### 7.3 Security

**Requirements:**
- **Access Control:** mọi URL trừ `/login`, `/register`, `/oauth2/**`, `/css/**` yêu cầu session hợp lệ
- **Authentication:** form email/mật khẩu hoặc Google; seed `admin@local` vẫn phải qua màn đăng nhập
- **Authorization:** `PENDING` chỉ vào `/pending`; `HOUSEHOLD_MEMBER` bị 403 khi POST thêm/sửa/xóa món hoặc điều chỉnh tồn
- **Data Security:** BCrypt cost factor ≥ 10; không log mật khẩu hay token
- **Privacy:** Thành viên không xem hash mật khẩu hay Google subject của người khác

**Compliance:**
- App local, không thuộc phạm vi PCI-DSS
- Nếu demo Google OAuth: tuân thủ màn hình consent của Google

**NFR-04:** Request đổi dữ liệu không có CSRF token hợp lệ bị từ chối với HTTP 403.

### 7.4 Safety

**Requirements:**
- Hệ thống không tự xóa món khi hết hạn; Chủ hộ xác nhận **Bỏ món hết hạn**
- Điều chỉnh tồn không làm quantity âm

**Safeguards:**
- Xóa món yêu cầu xác nhận trên UI
- Seed admin không bị xóa từ màn thành viên

### 7.5 Others as relevant

**Availability:**
- App chạy khi người học start process; không có SLA 24/7
- Mất điện: SQLite giữ dữ liệu đã commit

**Reliability:**
- Mỗi thay đổi tồn + ghi movement nằm trong một transaction
- **NFR-05:** Restart app rồi đăng nhập lại, tồn kho khớp lần lưu cuối

**Maintainability:**
- Tách package `auth`, `inventory`, `shopping`, `report`
- README nêu lệnh `mvn spring-boot:run` và tài khoản demo
- **NFR-06:** Code giải thích được: một class service cho quy tắc hạn dùng, unit test cho `SOON`/`EXPIRED`/`CONSUME` vượt tồn
