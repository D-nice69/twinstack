## 7. Non-Functional Requirements (Quality Attributes)

BillCycle là app cá nhân, ít bản ghi. NFR vẫn đo được để giải thích khi phỏng vấn: `decimal` cho tiền, index `nextDueDate`, tính quá hạn lúc đọc.

### 7.1 Usability

**Requirements:**
- **Ease of Use:** Chủ tài khoản tạo hóa đơn `Internet VNPT / 250000 / MONTHLY / ngày 15` trong ≤ 30 giây
- **Ease of Learning:** Người xem mở dashboard, thấy khoản đến hạn, không thấy nút Đã trả
- **Accessibility:** label cho input; trạng thái quá hạn có chữ `Quá hạn`, không chỉ màu đỏ
- **Error Handling:** thông báo tiếng Việt nêu tên hóa đơn và kỳ hạn khi trùng thanh toán

**UI Design Standards:**
- Một hành động chính mỗi màn
- Người xem không thấy menu Hóa đơn chỉnh sửa, Thành viên

**NFR-01:** Luồng tạo hóa đơn mẫu hoàn thành ≤ 30 giây trên máy học.

### 7.2 Performance

| Operation | Response Time Requirement |
|-----------|---------------------------|
| Lịch đến hạn 7/30 ngày (≤ 200 bill) | ≤ 200 ms |
| Đánh dấu đã trả | ≤ 150 ms |
| Báo cáo tháng | ≤ 200 ms |

**Throughput Requirements:**
- 1 hộ, tối đa 5 phiên trình duyệt đồng thời

**NFR-02:** Index SQLite trên `Bill.nextDueDate`, `Bill.status`, `Payment.paidOn`.

**NFR-03:** Trạng thái `OVERDUE` tính lúc đọc: `ACTIVE` và `nextDueDate` < hôm nay (`Asia/Ho_Chi_Minh`). Không cần job nền v0.1.

### 7.3 Security

**Requirements:**
- **Access Control:** trừ `/login`, `/register`, `/signin-google`, static files, mọi trang cần đăng nhập
- **Authentication:** Identity cookie + Google; seed admin vẫn qua form login
- **Authorization:** `VIEWER` bị 403 khi POST tạo bill, đánh dấu đã trả, tạm dừng, hủy, gán vai
- **Data Security:** mật khẩu hash Identity mặc định (PBKDF2 hoặc bản Identity .NET 11); không log mật khẩu
- **Privacy:** Người xem không xem hash hay Google subject

**Compliance:**
- Không PCI-DSS vì không xử lý thẻ
- Google consent khi bật OAuth

**NFR-04:** POST thiếu antiforgery token bị từ chối.

### 7.4 Safety

**Requirements:**
- BillCycle không chuyển tiền; nút **Đã trả** chỉ ghi nhận
- Hủy hóa đơn cần xác nhận; không xóa Payment cũ

**Safeguards:**
- Hộp thoại xác nhận Hủy / Tạm dừng
- Không cho trả trùng một kỳ

### 7.5 Others as relevant

**Availability:**
- Chạy khi `dotnet run`; không SLA 24/7

**Reliability:**
- Đánh dấu đã trả + cập nhật `nextDueDate` trong một transaction
- **NFR-05:** Restart app, lịch đến hạn khớp lần lưu cuối

**Maintainability:**
- Tách folder `Auth`, `Bills`, `Payments`, `Reports`
- Unit test quy tắc `nextDueDate` sau khi trả (tháng 12 → tháng 1 năm sau; weekly +7 ngày)
- **NFR-06:** README nêu `dotnet run`, URL, tài khoản demo
