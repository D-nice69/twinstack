## 8. Internationalization and Localization Requirements

**Supported Languages:**
- Tiếng Việt cho UI, lỗi, báo cáo
- Identifier code tiếng Anh

**Supported Locales:**
- `vi-VN`

**Formatting Requirements:**
- **Currency:** VND, số nguyên, hiển thị `250.000 ₫`; nhập form cho phép `250000` hoặc `250.000`; lưu `decimal` không phần lẻ
- **Date/Time:** UI `DD/MM/YYYY`; lưu `YYYY-MM-DD`; “hôm nay” theo `Asia/Ho_Chi_Minh`
- **Numbers:** dấu `.` hàng nghìn trên UI; không dùng dấu `,` thập phân vì VND v0.1 không có xu
- **Addresses:** không áp dụng

**Character Sets:**
- UTF-8
- Tên khoản tiếng Việt: `Tiền nhà`, `Internet VNPT`

**Cultural Considerations:**
- Tuần bắt đầu thứ Hai (`dueDay = 1` với `WEEKLY`)
- Tháng dương lịch cho báo cáo
- Ba khoản demo mặc định khi seed dữ liệu mẫu: tiền nhà, internet, Netflix — seed mẫu TBD lúc implement, `[Cần xác nhận]`

**Regulatory Compliance:**
- Không xuất hóa đơn VAT; số tiền do người dùng nhập
