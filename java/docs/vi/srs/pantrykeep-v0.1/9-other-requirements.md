## 9. Other Requirements

### 9.1 Legal and Regulatory Compliance

**Legal Requirements:**
- PantryKeep lưu dữ liệu hộ trên máy người học; không thu thập dữ liệu để bán
- Khi bật Google login, người dùng thấy consent Google trước khi cấp email

**Regulatory Compliance:**
- Không áp dụng hóa đơn điện tử hay kế toán
- Facebook login: TBD — phase sau, chưa làm ở v0.1

**Standards Compliance:**
- HTTP session + CSRF theo mặc định Spring Security
- Mật khẩu lưu BCrypt

### 9.2 Installation and Configuration

**Installation Requirements:**
- Cài JDK 25 và Maven
- Tại thư mục `java/`: `mvn spring-boot:run`
- Mở `http://localhost:8080`
- Tài khoản demo: `admin@local` / mật khẩu seed ghi trong README local, không đưa vào ảnh chụp public nếu repo mở — `[Cần xác nhận]` mật khẩu seed cụ thể lúc implement; đề xuất `Admin@local1`

**Configuration Requirements:**
- `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` qua biến môi trường
- Đường dẫn DB mặc định `./data/pantry.db`
- Cổng mặc định `8080`

**Startup/Shutdown Requirements:**
- Lần start đầu: tạo schema SQLite nếu chưa có, seed `admin@local` với role `HOUSEHOLD_OWNER`
- Dừng bằng Ctrl+C; không để transaction dở

### 9.3 Logging and Monitoring

**Logging Requirements:**
- Log INFO: start/stop, đăng nhập thành công (email, không mật khẩu), gán vai
- Log WARN: đăng nhập sai, 403 phân quyền, validation tồn kho
- Không log `password`, `GOOGLE_CLIENT_SECRET`, session id đầy đủ

**Monitoring Requirements:**
- `GET /actuator/health` trả `UP` khi SQLite mở được
- Không cần dashboard APM ở v0.1

**Audit Trail Requirements:**
- Mỗi `StockMovement` lưu `createdBy`, `createdAt`, `type`, `quantityDelta`, `reason`
- Mỗi lần gán vai lưu người gán và thời điểm — field `roleAssignedAt`, `roleAssignedBy` trên `User`
