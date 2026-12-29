## 9. Other Requirements

### 9.1 Legal and Regulatory Compliance

**Legal Requirements:**
- PantryKeep lưu dữ liệu hộ và shop trên máy người học; không gửi dữ liệu bán sang bên thứ ba
- Khi bật Google login, người dùng thấy consent Google trước khi cấp email

**Regulatory Compliance:**
- v0.3 lưu giá để báo cáo nội bộ; chưa xuất hóa đơn điện tử hay sổ kế toán
- Facebook login: TBD — phase sau

**Standards Compliance:**
- HTTP session + CSRF theo Spring Security, dùng được từ SPA khác origin cổng
- Mật khẩu lưu BCrypt
- CORS không mở origin lạ

### 9.2 Installation and Configuration

**Installation Requirements:**
- Cài JDK 25, Maven, Node.js LTS
- Terminal 1, thư mục `java/`: `mvn spring-boot:run` — API `http://localhost:8080`
- Terminal 2, thư mục `java/web/`: `npm install` (lần đầu) rồi `npm run dev` — UI `http://localhost:5173`
- Mở `http://localhost:5173`
- Tài khoản demo hộ: `admin@local` / `Admin@local1`
- Tài khoản demo shop: `shop.admin@local` / mật khẩu đề xuất `Shop@local1` — `[Cần xác nhận]`

**Configuration Requirements:**
- `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` qua biến môi trường phía API
- Đường dẫn DB mặc định `./data/pantry.db`
- API cổng `8080`; React dev cổng `5173`
- `pantrykeep.cors.allowed-origin=http://localhost:5173`
- React: `VITE_API_BASE_URL=http://localhost:8080`

**Startup/Shutdown Requirements:**
- Lần start API đầu: tạo schema SQLite nếu chưa có; khi F-01 xong thì seed `admin@local` với role `HOUSEHOLD_OWNER`
- Dừng API bằng Ctrl+C; dừng Vite bằng Ctrl+C; không để transaction dở
- Chỉ bật API mà không bật React: `/actuator/health` vẫn dùng được; UI không mở được

### 9.3 Logging and Monitoring

**Logging Requirements:**
- Log INFO: start/stop API, đăng nhập thành công (email, không mật khẩu), gán vai
- Log WARN: đăng nhập sai, 403 phân quyền, 403 CSRF, validation tồn kho, CORS bị từ chối
- Không log `password`, `GOOGLE_CLIENT_SECRET`, session id đầy đủ
- React không gửi log chứa mật khẩu

**Monitoring Requirements:**
- `GET http://localhost:8080/actuator/health` trả `UP` khi SQLite mở được
- Không cần dashboard APM

**Audit Trail Requirements:**
- Mỗi `StockMovement` lưu `createdBy`, `createdAt`, `type`, `quantityDelta`, `reason`
- Mỗi lần gán vai lưu người gán và thời điểm — field `roleAssignedAt`, `roleAssignedBy` trên `User`
