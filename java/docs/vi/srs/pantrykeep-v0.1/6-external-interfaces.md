## 6. External Interface Requirements

### 6.1 User Interfaces

**UI Standards:**
- Toàn bộ nhãn, nút, thông báo bằng tiếng Việt; chuỗi nằm trong file locale React, không hard-code trong component
- Bám mockup: nền kem, sidebar xanh đậm 240px, thẻ trắng, một nút chính màu thương hiệu trên mỗi màn
- Ngày trên UI: `DD/MM/YYYY`; số lượng dùng dấu thập phân `.` trên form, hiển thị tối đa 3 chữ số lẻ
- Route React trùng tên màn SRS: `/login`, `/dashboard`, `/items`, `/items/new`, `/items/{id}/edit`, `/items/{id}/stock`, `/expiry`, `/shopping`, `/reports`, `/members`, `/pending`, `/register`
- Màn hẹp (< 860px): sidebar thành lưới 2 cột như mockup; bảng cuộn ngang nếu cần, không cắt nút hành động
- Trạng thái tải: skeleton hoặc chữ `Đang tải…` trên vùng nội dung; không để trang trắng
- Empty state có câu giải thích và, nếu Chủ hộ, nút hành động tiếp (ví dụ **Thêm món**)

**Standard UI Elements:**
- Form đăng nhập: email, mật khẩu, nút Đăng nhập, nút Đăng nhập bằng Google, link Đăng ký
- Bảng kho hộ: tên, vị trí, tồn, hạn, badge trạng thái hạn, hành động (giữ v0.2)
- Bảng kho shop: thêm giá vốn, giá bán; Admin shop có nút **Bán** và **Hao hụt**
- Badge hạn: `Còn hạn` / `Sắp hết hạn` / `Đã hết hạn` / `Không theo dõi hạn` — luôn kèm chữ, không chỉ màu
- Form món hộ: tên, nhóm, vị trí, đơn vị, số lượng, ngưỡng, hạn dùng, ghi chú
- Form món shop: thêm giá vốn, giá bán (VND, trống = 0)
- Danh sách đi chợ: nút hoặc checkbox Đã mua (Thành viên và Chủ hộ)
- Banner thành công màu xanh, banner lỗi màu đỏ, banner cảnh báo màu vàng; tự ẩn banner thành công sau 4 giây hoặc khi chuyển màn

**Error Message Standards:**
- Lỗi field hiện ngay dưới ô; lỗi nghiệp vụ hiện banner đỏ phía trên form
- Ví dụ: `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).`
- Không hiện stack trace; UI chỉ hiện `message` đã dịch từ API hoặc câu kết nối khi API không tới được
- Mất session giữa chừng: React chuyển `/login`, không để form treo

**UI Specification Reference:**
- Mockup HTML: `docs/vi/mockups/`
- Basic Design màn hình: [`../../basic_design/screen-detail.md`](../../basic_design/screen-detail.md)

### 6.2 Software Interfaces

| Component Name | Version | Purpose | Interface Type |
|----------------|---------|---------|---------------|
| SQLite JDBC (`org.xerial:sqlite-jdbc`) | 3.55.0.0 | Đọc/ghi `data/pantry.db` | JDBC |
| Google OAuth 2.0 / OpenID Connect | API hiện hành | Đăng nhập Google | HTTPS redirect qua Spring |
| Spring Boot Actuator health | 4.2.1 | App API đã start | HTTP `GET /actuator/health` — chỉ local, cổng 8080 |
| React SPA | 19.x TBD | UI | HTTP trình duyệt cổng 5173 |
| PantryKeep JSON API | v1 | Hợp đồng UI ↔ server | HTTP JSON cổng 8080 |

**Interface Details:**
- **Protocol:** HTTPS với Google; HTTP trên localhost giữa trình duyệt, Vite và Spring
- **Data Format:** JSON UTF-8 cho `/api/v1/**`; Google trả ID token / userinfo; UI là HTML/JS do Vite phục vụ
- **Service Level:** `GET /api/v1/items` ≤ 200 ms với ≤ 2.000 món trên máy học
- **Security:** CORS `Access-Control-Allow-Origin: http://localhost:5173` và `Allow-Credentials: true`; cookie session `HttpOnly`; request đổi dữ liệu gửi header CSRF; Google client secret để trong biến môi trường

**Hợp đồng lỗi JSON (mọi API):**

```json
{
  "code": "CONSUME_EXCEEDS_STOCK",
  "message": "Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).",
  "fieldErrors": { "amount": "Số lượng phải lớn hơn 0." }
}
```

| HTTP | Khi nào |
|------|---------|
| 400 | Validate field hoặc quy tắc nghiệp vụ |
| 401 | Chưa đăng nhập hoặc session hết hạn |
| 403 | Sai vai, hoặc thiếu/sai CSRF |
| 404 | Không tìm thấy món / dòng đi chợ / user |
| 409 | Trùng tên món cùng vị trí, trùng email |
| 500 | Lỗi SQLite; `message` tiếng Việt chung, không lộ SQL |

**API tối thiểu (Operation ID):**

| Method + path | Operation ID | Ai gọi được |
|---------------|--------------|-------------|
| `GET /api/v1/auth/csrf` | `getCsrfToken` | Mọi người |
| `POST /api/v1/auth/login` | `loginWithEmail` | Chưa đăng nhập |
| `POST /api/v1/auth/logout` | `logout` | Đã đăng nhập |
| `GET /api/v1/auth/me` | `getCurrentUser` | Đã đăng nhập |
| `POST /api/v1/auth/register` | `registerAccount` | Chưa đăng nhập |
| `GET /api/v1/dashboard` | `getDashboard` | Vai dùng được kho; dữ liệu theo catalog |
| `GET /api/v1/items` | `listItems` | Vai dùng được kho; chỉ catalog của vai |
| `POST /api/v1/items` | `createItem` | Chủ hộ, Admin shop |
| `GET /api/v1/items/{id}` | `getItem` | Vai dùng được kho cùng catalog |
| `PUT /api/v1/items/{id}` | `updateItem` | Chủ hộ, Admin shop |
| `DELETE /api/v1/items/{id}` | `deleteItem` | Chủ hộ, Admin shop |
| `POST /api/v1/items/{id}/stock` | `adjustStock` | Chủ hộ, Admin shop |
| `POST /api/v1/items/{id}/sell` | `sellItem` | Admin shop |
| `GET /api/v1/expiry` | `getExpiryAlerts` | Vai dùng được kho |
| `GET /api/v1/shopping` | `listShopping` | Vai dùng được kho |
| `POST /api/v1/shopping/{id}/purchased` | `markShoppingPurchased` | Vai dùng được kho |
| `POST /api/v1/shopping/{id}/receive` | `receiveShopping` | Chủ hộ, Admin shop |
| `POST /api/v1/shopping` | `addManualShoppingLine` | Chủ hộ, Admin shop |
| `GET /api/v1/reports/waste` | `getWasteReport` | Chủ hộ |
| `GET /api/v1/reports/shop-month` | `getShopMonthReport` | Admin shop, Thành viên shop |
| `GET /api/v1/members` | `listMembers` | Chủ hộ, Admin shop |
| `PUT /api/v1/members/{id}/role` | `assignMemberRole` | Chủ hộ, Admin shop (trong nhóm vai) |
| `PATCH /api/v1/members/{id}/status` | `setMemberStatus` | Chủ hộ, Admin shop |

Chi tiết từng operation: TBD ở Basic Design API List / API Detail.

### 6.3 Hardware Interfaces

Không có thiết bị phần cứng ngoài máy tính và trình duyệt.

### 6.4 Communications Interfaces

**Communication Functions:**
- **Email:** không gửi mail ở v0.2
- **Web Browser:** Chrome, Safari, Edge hiện hành; bật cookie và JavaScript
- **Network Protocols:** HTTP localhost; HTTPS tới Google
- **Security:** không mở API ra `0.0.0.0` khi demo local — `[Cần xác nhận]` khi deploy AWS sau này
