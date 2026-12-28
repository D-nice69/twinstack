## 8. Internationalization and Localization Requirements

**Supported Languages:**
- Tiếng Việt cho toàn bộ UI, thông báo lỗi, báo cáo
- Identifier code (class, enum, URL) bằng tiếng Anh

**Supported Locales:**
- `vi-VN`

**Formatting Requirements:**
- **Currency:** PantryKeep không xử lý tiền ở v0.1
- **Date/Time:** UI `DD/MM/YYYY`; lưu DB `YYYY-MM-DD`; timestamp ISO-8601 với offset `+07:00`; “hôm nay” theo `Asia/Ho_Chi_Minh`
- **Numbers:** số lượng dùng `.` làm dấu thập phân trên form (`1.5`); hiển thị bỏ số 0 thừa (`2` thay vì `2.000`)
- **Addresses:** không áp dụng

**Character Sets:**
- UTF-8 toàn bộ HTML, DB, log
- Tên món tiếng Việt có dấu: `Sữa tươi`, `Nước mắm`

**Cultural Considerations:**
- Vị trí kho theo nhà Việt Nam: Tủ lạnh, Tủ đông, Kệ bếp, Kho
- Đơn vị quen dùng: hộp, gói, cái, g, ml, lít
- Tuần bắt đầu thứ Hai khi lọc báo cáo tháng — báo cáo v0.1 lọc theo tháng dương lịch

**Regulatory Compliance:**
- Không có yêu cầu ghi nhãn thực phẩm pháp lý; hạn dùng do người dùng nhập, hệ thống không chứng nhận an toàn thực phẩm
