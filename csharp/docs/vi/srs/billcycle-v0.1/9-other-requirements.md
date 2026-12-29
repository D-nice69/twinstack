## 9. Other Requirements

### 9.1 Legal and Regulatory Compliance

**Legal Requirements:**
- BillCycle ghi nhận nội bộ; không phải phần mềm kế toán hay trung gian thanh toán
- Google login hiện consent Google

**Regulatory Compliance:**
- Facebook login: TBD phase sau
- Không lưu số tài khoản ngân hàng ở v0.1

**Standards Compliance:**
- ASP.NET Core Identity + antiforgery
- Tiền dùng `decimal`

### 9.2 Installation and Configuration

**Installation Requirements:**
- Cài .NET 10 SDK, Node.js và pnpm
- Chạy API bằng `dotnet run`, chạy giao diện React bằng `pnpm dev` ở terminal thứ hai
- Mở URL do Kestrel in ra, mặc định `http://localhost:5080` — `[Cần xác nhận]` cổng lúc scaffold để không đụng PantryKeep `8080`
- Demo: `admin@local` / mật khẩu seed trong README; đề xuất `Admin@local1`

**Configuration Requirements:**
- `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` qua biến môi trường hoặc User Secrets
- DB mặc định `./data/bills.db`

**Startup/Shutdown Requirements:**
- Lần đầu: tạo schema, seed `admin@local` role `ACCOUNT_OWNER`
- Dừng bằng Ctrl+C

### 9.3 Logging and Monitoring

**Logging Requirements:**
- INFO: start/stop, login thành công (email), đánh dấu đã trả (tên bill, kỳ)
- WARN: login sai, 403, trả trùng kỳ
- Không log mật khẩu, secret, connection token

**Monitoring Requirements:**
- `GET /health` kiểm tra SQLite
- Không cần APM v0.1

**Audit Trail Requirements:**
- Mỗi Payment lưu `createdBy`, `createdAt`, `paidOn`, `periodDueDate`, `amount`
- Đổi status bill lưu thời điểm và người đổi — field `statusChangedAt`, `statusChangedBy`
