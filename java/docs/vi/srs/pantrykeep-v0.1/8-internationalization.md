## 8. Internationalization and Localization Requirements

**Supported Languages:**
- Tiếng Việt cho toàn bộ UI, thông báo lỗi, báo cáo (mặc định)
- Identifier code (class, enum, URL, JSON field) bằng tiếng Anh
- Thêm ngôn ngữ sau: thêm file locale, không sửa component để đổi câu

**Supported Locales:**
- `vi-VN` (bắt buộc)
- Locale khác: TBD khi có nhu cầu; kiến trúc phải chịu được `en` mà không đổi API

**Nơi chứa chuỗi:**
- React: `java/web/src/locales/vi.json` (và `en.json` khi thêm)
- API: `messages.properties` mặc định tiếng Việt; JSON lỗi có `code` ổn định và `message` đã dịch theo `Accept-Language` (mặc định `vi`)
- React ưu tiên dịch theo `code`; nếu thiếu key thì hiện `message` từ API
- Tên món, ghi chú, lý do người dùng nhập **không** đưa vào file locale

**Formatting Requirements:**
- **Currency:** Vai hộ không hiện tiền. Vai shop hiện VND theo `vi-VN` (ví dụ `12.000 ₫`); lưu số nguyên đồng
- **Date/Time:** UI `DD/MM/YYYY`; lưu DB `YYYY-MM-DD`; timestamp ISO-8601 với offset `+07:00`; “hôm nay” theo `Asia/Ho_Chi_Minh` phía server
- **Numbers:** số lượng dùng `.` làm dấu thập phân trên form (`1.5`); hiển thị bỏ số 0 thừa (`2` thay vì `2.000`)
- **Addresses:** không áp dụng

**Character Sets:**
- UTF-8 toàn bộ HTML, JSON, DB, log
- Tên món tiếng Việt có dấu: `Sữa tươi`, `Nước mắm`

**Cultural Considerations:**
- Vị trí kho theo nhà Việt Nam: Tủ lạnh, Tủ đông, Kệ bếp, Kho
- Đơn vị quen dùng: hộp, gói, cái, g, ml, lít
- Báo cáo lọc theo tháng dương lịch

**Regulatory Compliance:**
- Không có yêu cầu ghi nhãn thực phẩm pháp lý; hạn dùng do người dùng nhập, hệ thống không chứng nhận an toàn thực phẩm
