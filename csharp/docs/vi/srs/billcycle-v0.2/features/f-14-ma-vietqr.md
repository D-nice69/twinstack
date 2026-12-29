## F-14 Mã VietQR

### F-14.1 Description

**Priority:** Medium

**Brief Description:**
Chủ tài khoản mở mã QR của một kỳ, quét bằng app ngân hàng và thấy sẵn người nhận, số tiền, nội dung. BillCycle không chuyển tiền và không biết giao dịch có thành công hay không.

**User Story:**
**As a** Chủ tài khoản, **I want to** quét mã để trả Internet **so that** tôi không phải gõ số tài khoản và số tiền.

**In Scope:** danh sách người nhận, tạo chuỗi QR ở backend, hiện QR trên React.

**Out of Scope:** kiểm tra giao dịch, tự đánh dấu đã trả, gọi API ngân hàng.

**Related Use Cases:** UC-12

**Concept C#:** `Span<T>`, thao tác bit, CRC-16, mã hóa TLV, unit test theo vector mẫu.

---

### F-14.2 Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-F14-01 | Chỉ Chủ tài khoản xem được QR, vì chuỗi QR chứa đủ số tài khoản |
| BR-F14-02 | Người xem chỉ thấy tên người nhận và 4 số cuối |
| BR-F14-03 | Kỳ `VARIABLE` chưa có số thật thì không tạo QR; không dùng số ước tính |
| BR-F14-04 | Mở QR không đổi trạng thái kỳ. Chủ tài khoản vẫn phải nhấn **Đã trả** |
| BR-F14-05 | Chuỗi QR sinh lúc đọc, không lưu DB, không ghi log |
| BR-F14-06 | Nội dung chuyển khoản: tên bill không dấu, viết hoa, kèm `MMYYYY` của kỳ, tối đa 25 ký tự `[Cần xác nhận]` |

---

### F-14.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-14-01 | Thêm, sửa, xóa người nhận; gắn vào bill | Medium | Draft |
| FR-14-02 | Tạo chuỗi QR đúng người nhận, số tiền, nội dung | Medium | Draft |
| FR-14-03 | Người xem gọi API QR nhận 403 | High | Draft |

**Acceptance Criteria:**

- **AC-14-01:** Internet VNPT 250.000 ₫, kỳ 15/12/2026 → chuỗi chứa `5406250000` (tag 54, dài 06, giá trị 250000) và nội dung `INTERNET VNPT 122026`
- **AC-14-02:** Hàm CRC-16/CCITT-FALSE (poly `0x1021`, init `0xFFFF`) với `123456789` trả `29B1`
- **AC-14-03:** Bill chưa có người nhận → không hiện nút QR; nút **Đã trả** vẫn dùng được
- **AC-14-04:** Điện EVN nhập số thật 533.000 ₫ → chuỗi chứa `5406533000`
- **AC-14-05:** Quét thử bằng ít nhất hai app ngân hàng → hiện đúng người nhận, số tiền, nội dung

---

### F-14.4 Định dạng chuỗi — `[Cần xác nhận]`

Bảng dưới là hiểu biết hiện tại về chuẩn EMVCo/NAPAS, **chưa đối chiếu tài liệu gốc**. Phải đối chiếu và quét thử (AC-14-05) trước khi viết code chính thức.

| Tag | Ý nghĩa | Giá trị dự kiến |
|-----|---------|-----------------|
| 00 | Phiên bản | `01` |
| 38 | Thông tin người nhận | GUID NAPAS `A000000727`, bank BIN, số tài khoản |
| 53 | Tiền tệ | `704` (VND) |
| 54 | Số tiền | `250000` |
| 58 | Quốc gia | `VN` |
| 62 | Nội dung bổ sung | Nội dung chuyển khoản |
| 63 | CRC-16 | 4 ký tự hex, luôn ở cuối |

---

### F-14.5 API

| Method và path | Operation ID | Kết quả lỗi chính |
|----------------|--------------|-------------------|
| `GET /api/v1/periods/{periodId}/vietqr` | `getPeriodVietQr` | 403 với Người xem; 409 nếu thiếu người nhận hoặc số thật |
| `GET /api/v1/payees` | `listPayees` | — |
| `POST /api/v1/payees` | `createPayee` | 400 nếu BIN hoặc số tài khoản sai |
| `PUT /api/v1/payees/{payeeId}` | `updatePayee` | 400 như trên |
| `DELETE /api/v1/payees/{payeeId}` | `deletePayee` | 409 nếu còn bill dùng |

**Error message:** `Hãy nhập số tiền thật của kỳ này trước khi tạo mã QR.`

---

### F-14.6 Dependencies

- F-08, F-09
- **UI Reference:** TBD — chưa có mockup màn QR và danh sách người nhận
