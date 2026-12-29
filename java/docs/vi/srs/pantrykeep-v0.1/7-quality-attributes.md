## 7. Non-Functional Requirements (Quality Attributes)

PantryKeep là app cá nhân, dữ liệu nhỏ. NFR dưới đây vẫn đo được để giải thích khi phỏng vấn: vì sao chọn SQLite, vì sao tính hạn lúc đọc, vì sao tách React khỏi API.

### 7.1 Usability

**Requirements:**
- **Ease of Use:** Chủ hộ thêm một món mới từ dashboard trong tối đa 30 giây với dữ liệu mẫu `Sữa tươi / 2 hộp / Tủ lạnh / hạn 22/12/2026`
- **Ease of Learning:** Thành viên hộ mở app, thấy kho và danh sách đi chợ, không cần hướng dẫn dài hơn một trang
- **Accessibility:** mọi input có `<label>`; nút chính dùng được bằng bàn phím; badge hạn không chỉ dựa vào màu (kèm chữ); focus nhìn thấy được
- **Error Handling:** thông báo tiếng Việt nêu field sai và giá trị hiện tại khi liên quan tồn kho
- **Phản hồi:** sau khi bấm Lưu, nút chuyển trạng thái đang gửi (disable + chữ `Đang lưu…`) để tránh gửi hai lần

**UI Design Standards:**
- Một hành động chính trên mỗi màn (ví dụ **Thêm món**, **Lưu điều chỉnh**)
- Menu hộ ẩn mục Chủ hộ đối với Thành viên hộ: Thêm món, Điều chỉnh tồn, Báo cáo, Thành viên
- Menu shop: Thành viên shop xem Kho, Hạn dùng, Đi chợ, Báo cáo tháng; ẩn Bán, Hao hụt, Thêm món, Thành viên
- Khoảng cách, bo góc, màu lấy từ mockup (`docs/vi/mockups/styles.css`) để UI không bị “trắng mặc định trình duyệt”
- Xác nhận nguy hiểm (xóa món, bỏ hết hạn, hạ Chủ hộ) dùng hộp thoại, không chỉ đổi màu nút

**NFR-01:** Người dùng đã đăng nhập hoàn thành luồng thêm món mẫu trong ≤ 30 giây trên máy học.

**NFR-07:** Trên viewport 1280px và 390px, các màn Kho, Đi chợ, Điều chỉnh tồn dùng được không cần zoom; nút hành động không bị che.

### 7.2 Performance

| Operation | Response Time Requirement |
|-----------|---------------------------|
| `GET /api/v1/items` (≤ 2.000 món) | ≤ 200 ms phía server trên máy học |
| Lọc kho theo vị trí + trạng thái hạn | ≤ 200 ms |
| Ghi một biến động tồn | ≤ 150 ms |
| `GET /api/v1/dashboard` | ≤ 200 ms |
| React lần đầu (dev Vite, máy học) | màn login hiện trong ≤ 3 giây sau khi Vite sẵn sàng |

**Throughput Requirements:**
- 1 hộ, tối đa 5 phiên trình duyệt đồng thời
- Không yêu cầu RPS kiểu hệ thống công cộng

**NFR-02:** Mọi truy vấn danh sách dùng phân trang 50 dòng khi số món > 50; index SQLite trên `item.location`, `item.expiryDate`, `item.quantity`.

**NFR-03:** Trạng thái hạn (`FRESH`, `SOON`, `EXPIRED`, `NONE`) tính lúc đọc phía server theo ngày `Asia/Ho_Chi_Minh`; React không tự tính lại để tránh lệch. Không cần job nền.

### 7.3 Security

**Requirements:**
- **Access Control:** mọi `/api/v1/**` trừ login, register, csrf, và luồng OAuth yêu cầu session hợp lệ
- **Authentication:** form email/mật khẩu hoặc Google; seed `admin@local` vẫn phải qua màn đăng nhập React
- **Authorization:** `PENDING` API kho trả 403; React chỉ hiện `/pending`. Thành viên hộ hoặc shop bị 403 khi POST/PUT/DELETE món hoặc điều chỉnh tồn hoặc nhập kho. Chỉ `SHOP_ADMIN` gọi `sell`. Vai hộ không đọc catalog shop và ngược lại
- **Data Security:** BCrypt cost factor ≥ 10; không log mật khẩu hay token; React không lưu mật khẩu
- **Privacy:** JSON thành viên không gồm `passwordHash` hay `googleSubject` của người khác
- **CORS:** chỉ origin `http://localhost:5173`; không dùng `*` khi gửi cookie
- **CSRF:** POST/PUT/PATCH/DELETE thiếu token hợp lệ → 403

**Compliance:**
- App local, không thuộc phạm vi PCI-DSS
- Nếu demo Google OAuth: tuân thủ màn hình consent của Google

**NFR-04:** Request đổi dữ liệu không có CSRF token hợp lệ bị từ chối với HTTP 403.

### 7.4 Safety

**Requirements:**
- Hệ thống không tự xóa món khi hết hạn; Chủ hộ xác nhận **Bỏ món hết hạn** trên UI hộ; Admin shop xác nhận **Hao hụt** trên UI shop
- Điều chỉnh tồn không làm quantity âm

**Safeguards:**
- Xóa món yêu cầu xác nhận trên UI
- Seed admin không bị xóa từ màn thành viên

### 7.5 Others as relevant

**Availability:**
- App chạy khi người học start cả API và Vite; không có SLA 24/7
- Mất điện: SQLite giữ dữ liệu đã commit
- API tắt: React hiện `Không kết nối được máy chủ. Kiểm tra API cổng 8080.`

**Reliability:**
- Mỗi thay đổi tồn + ghi movement nằm trong một transaction
- **NFR-05:** Restart API rồi đăng nhập lại, tồn kho khớp lần lưu cuối

**Maintainability:**
- Tách `java/web` (React), `api` (controller JSON), `application` (service), `domain`, `persistence`
- Một quy tắc nghiệp vụ chỉ sửa ở domain/service; cấm copy công thức tồn sang TypeScript
- README nêu lệnh chạy API, lệnh chạy React, tài khoản demo
- **NFR-06:** Unit test domain cho `SOON`/`EXPIRED`/`CONSUME` vượt tồn; test API MockMvc cho 401/403 và JSON lỗi; không bắt buộc E2E trình duyệt ở v0.2
