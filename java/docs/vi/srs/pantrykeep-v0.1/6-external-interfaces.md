## 6. External Interface Requirements

### 6.1 User Interfaces

**UI Standards:**
- Toàn bộ nhãn, nút, thông báo bằng tiếng Việt
- Bố cục web local: header + menu trái + vùng nội dung
- Ngày trên UI: `DD/MM/YYYY`; số lượng dùng dấu thập phân `.` trên form, hiển thị tối đa 3 chữ số lẻ
- Mockup review: `docs/vi/mockups/index.html`

**Standard UI Elements:**
- Form đăng nhập: email, mật khẩu, nút Đăng nhập, nút Đăng nhập bằng Google, link Đăng ký
- Bảng kho: tên, vị trí, tồn, hạn, trạng thái hạn, hành động
- Badge hạn: `Còn hạn` / `Sắp hết hạn` / `Đã hết hạn` / `Không theo dõi hạn`
- Form món: tên, nhóm, vị trí, đơn vị, số lượng, ngưỡng, hạn dùng, ghi chú
- Danh sách đi chợ: checkbox Đã mua (Thành viên và Chủ hộ)

**Error Message Standards:**
- Lỗi hiện ngay dưới field hoặc banner đỏ phía trên form
- Ví dụ: `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).`
- Không hiện stack trace cho người dùng; log kỹ thuật ghi phía server

**UI Specification Reference:**
- Mockup HTML: `docs/vi/mockups/`
- Basic Design màn hình: TBD — làm sau khi mockup được duyệt

### 6.2 Software Interfaces

| Component Name | Version | Purpose | Interface Type |
|----------------|---------|---------|---------------|
| SQLite JDBC (`org.xerial:sqlite-jdbc`) | 3.53.4.0 do Spring Boot 4.2.1 quản lý; được nâng 3.55.0.0 nếu tương thích | Đọc/ghi `data/pantry.db` | JDBC |
| Google OAuth 2.0 / OpenID Connect | API hiện hành | Đăng nhập bên thứ ba | HTTPS redirect |
| Spring Boot Actuator health | 4.2.1 | Kiểm tra app đã start | HTTP `GET /actuator/health` — chỉ local |

**Interface Details:**
- **Protocol:** HTTPS với Google; HTTP trên localhost với trình duyệt
- **Data Format:** HTML form; Google trả ID token / userinfo JSON
- **Service Level:** trang kho mở ≤ 200 ms với ≤ 2.000 món trên máy học
- **Security:** OAuth client secret để trong biến môi trường, không commit; cookie session `HttpOnly`

### 6.3 Hardware Interfaces

| Hardware Component | Description | Interface Type | Protocol |
|-------------------|-------------|----------------|----------|
| Không có | PantryKeep không kết nối cân, máy quét, hay cảm biến | — | — |

### 6.4 Communications Interfaces

**Communication Functions:**
- **Email:** v0.1 không gửi email xác minh hay reset mật khẩu — TBD phase sau
- **Web Browser:** Chrome, Safari, Edge bản hiện hành; JavaScript tối thiểu (form HTML)
- **Network Protocols:** HTTP localhost; HTTPS tới Google khi OAuth
- **Security:** session cookie; CSRF token trên mọi form POST; OAuth `state` chống giả request
