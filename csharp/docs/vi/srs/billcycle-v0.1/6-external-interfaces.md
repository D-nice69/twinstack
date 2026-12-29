## 6. External Interface Requirements

### 6.1 User Interfaces

**UI Standards:**
- Nhãn, nút, lỗi bằng tiếng Việt
- Tiền hiển thị `8.000.000 ₫` (dấu `.` hàng nghìn, ký hiệu `₫`)
- Ngày UI `DD/MM/YYYY`
- Mockup: `docs/vi/mockups/index.html`

**Standard UI Elements:**
- Form login/register giống PantryKeep về luồng, khác nhận diện màu
- Bảng hóa đơn: tên, nhóm, số tiền, chu kỳ, đến hạn, trạng thái
- Tab lịch: 7 ngày / 30 ngày / Quá hạn
- Nút Đã trả chỉ hiện với Chủ tài khoản
- Báo cáo tháng: tổng đã trả, tổng còn phải trả

**Error Message Standards:**
- Lỗi dưới field hoặc banner
- Ví dụ: `Kỳ đến hạn 15/12/2026 của Internet VNPT đã được đánh dấu đã trả.`
- Không hiện stack trace

**UI Specification Reference:**
- Mockup HTML: `docs/vi/mockups/`
- Basic Design màn hình: TBD sau khi duyệt mockup

### 6.2 Software Interfaces

| Component Name | Version | Purpose | Interface Type |
|----------------|---------|---------|---------------|
| Microsoft.EntityFrameworkCore.Sqlite | 10.0.16 | Đọc/ghi `data/bills.db` | EF Core |
| Google OAuth 2.0 | API hiện hành | Đăng nhập bên thứ ba | HTTPS redirect |
| ASP.NET Core Health Checks | 10.0.16 | `GET /health` | HTTP local |

**Interface Details:**
- **Protocol:** HTTPS với Google; HTTP localhost với trình duyệt
- **Data Format:** JSON giữa React và `/api/v1`; Google userinfo JSON
- **Service Level:** lịch 7 ngày ≤ 200 ms với ≤ 200 hóa đơn
- **Security:** client secret trong biến môi trường; cookie auth `HttpOnly`; antiforgery token trên POST

### 6.3 Hardware Interfaces

| Hardware Component | Description | Interface Type | Protocol |
|-------------------|-------------|----------------|----------|
| Không có | BillCycle không kết nối máy POS hay đầu đọc thẻ | — | — |

### 6.4 Communications Interfaces

**Communication Functions:**
- **Email:** v0.1 không gửi nhắc hạn — TBD
- **Web Browser:** Chrome, Safari, Edge bản hiện hành
- **Network Protocols:** HTTP localhost; HTTPS Google
- **Security:** cookie Identity; antiforgery; OAuth `state`
