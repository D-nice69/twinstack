# SRS — BillCycle v0.2

**Sản phẩm:** BillCycle  
**Phiên bản tài liệu:** v0.2-draft  
**Ngày:** 29/12/2026  
**Trạng thái:** Draft

Tài liệu này chỉ ghi **phần thay đổi so với [v0.1](../billcycle-v0.1/README.md)**. Nội dung không nhắc tới ở đây giữ nguyên theo v0.1.

## Vì sao có v0.2

v0.1 chỉ lưu một `nextDueDate` trên mỗi hóa đơn, nên không biểu diễn được các tình huống sau:

- Internet nợ kỳ 15/11 và 15/12 nhưng lịch chỉ hiện một dòng 250.000 ₫
- Đánh dấu đã trả nhầm nhưng không hoàn tác được
- Tạm dừng Netflix ba tháng, khi tiếp tục thì các kỳ đã dừng bị tính là quá hạn
- Tiền điện mỗi tháng một số khác nhau

## Tính năng mới

| ID | Tên | Priority | File |
|----|-----|----------|------|
| F-08 | Sổ kỳ hạn | High | [features/f-08-so-ky-han.md](features/f-08-so-ky-han.md) |
| F-09 | Hóa đơn biến động | High | [features/f-09-hoa-don-bien-dong.md](features/f-09-hoa-don-bien-dong.md) |
| F-14 | Mã VietQR | Medium | [features/f-14-ma-vietqr.md](features/f-14-ma-vietqr.md) |

F-08 phải làm trước vì F-09 và F-14 đọc dữ liệu từ kỳ hạn. Các ID bị bỏ cách (F-10 đến F-13, F-15) giữ chỗ cho ý tưởng chưa đưa vào v0.2, không đánh số lại.

## Use case mới

| ID | Tên | Actor | File |
|----|-----|-------|------|
| UC-10 | Bỏ qua kỳ và hoàn tác thanh toán | Chủ tài khoản | [use-cases/uc-10-bo-qua-hoan-tac.md](use-cases/uc-10-bo-qua-hoan-tac.md) |
| UC-11 | Nhập số tiền thật của kỳ | Chủ tài khoản | [use-cases/uc-11-nhap-so-tien-that.md](use-cases/uc-11-nhap-so-tien-that.md) |
| UC-12 | Mở mã VietQR để trả | Chủ tài khoản | [use-cases/uc-12-mo-ma-vietqr.md](use-cases/uc-12-mo-ma-vietqr.md) |

## Dữ liệu

[5-data-requirements.md](5-data-requirements.md)

## Quy tắc v0.1 bị thay thế

| v0.1 | v0.2 |
|------|------|
| `bill.nextDueDate` là cột lưu trong DB | Giá trị suy ra: `dueDate` của kỳ `UNPAID` sớm nhất |
| BR-06-02: bill quá hạn khi `nextDueDate` < hôm nay | Từng **kỳ** quá hạn khi `UNPAID` và `dueDate` < hôm nay |
| BR-07-06: `periodDueDate` phải bằng `nextDueDate` | Client gửi `periodId`; trả được bất kỳ kỳ `UNPAID` nào |
| Unique `Payment(billId, periodDueDate)` | Unique `BillPeriod(billId, dueDate)`; mỗi kỳ tối đa một Payment chưa hoàn tác |
| UC-08 3.1: tiếp tục thì kỳ đã qua thành quá hạn | Chủ tài khoản chọn **Bỏ qua** hoặc **Vẫn nợ** |
| BR-09-02: còn nợ tính theo bill | Còn nợ tính theo kỳ `UNPAID` có `dueDate` ≤ cuối tháng đang xem |
| Mục 9.1: không lưu số tài khoản ngân hàng | Cho phép lưu số tài khoản **người nhận** để tạo VietQR; xem F-14 |
| Mục 2.4: dữ liệu ở lại máy local | Bản local giữ nguyên. Bản demo trên AWS chỉ dùng dữ liệu mẫu |

Nên áp dụng mô hình kỳ hạn **ngay từ Phase 2**, khi chưa có migration nào phải sửa.

## Ngoài phạm vi v0.2

| Ý tưởng | ID giữ chỗ | Dự kiến |
|---------|-----------|---------|
| Nhắc hạn qua email | F-12 | v0.3 |
| Lịch ICS | F-13 | v0.3 |
| Chia tiền thành viên | F-16 | v1.0 |
| Nhiều hộ, OCR biên lai, thanh toán thật | — | Không làm |

## Điểm cần xác nhận

- `[Cần xác nhận]` Định dạng VietQR chưa đối chiếu với tài liệu NAPAS (F-14)
- `[Cần xác nhận]` Mockup cho `/bills/{id}`, hộp thoại tiếp tục và màn QR chưa có
