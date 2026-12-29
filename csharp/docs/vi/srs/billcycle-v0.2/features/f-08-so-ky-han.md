## F-08 Sổ kỳ hạn

### F-08.1 Description

**Priority:** High

**Brief Description:**
Mỗi kỳ của hóa đơn là một dòng riêng với trạng thái `UNPAID`, `PAID` hoặc `SKIPPED`. Nhờ đó Chủ tài khoản thấy đủ các kỳ đang nợ, bỏ qua được kỳ không phải trả và hoàn tác được thanh toán ghi nhầm.

**User Story:**
**As a** Chủ tài khoản, **I want to** thấy từng kỳ Internet chưa trả **so that** tôi biết đúng số tiền đang nợ.

**In Scope:** sinh kỳ, trả theo kỳ, bỏ qua, hoàn tác, chọn cách xử lý khi tiếp tục bill.

**Out of Scope:** trả một phần kỳ, gộp nhiều kỳ vào một Payment.

**Related Use Cases:** UC-05, UC-06, UC-07, UC-08, UC-09, UC-10

**Concept C#:** aggregate, `yield return`, `TimeProvider`, transaction, optimistic concurrency.

---

### F-08.2 Quy tắc sinh kỳ

| Rule ID | Description |
|---------|-------------|
| BR-F08-01 | Kỳ được sinh từ `firstDueDate` đến hôm nay + 30 ngày, và luôn có ít nhất một kỳ từ hôm nay trở đi |
| BR-F08-02 | Hệ thống sinh kỳ còn thiếu khi tạo, tiếp tục, trả bill và trước khi đọc lịch. Chạy lại nhiều lần không tạo kỳ trùng |
| BR-F08-03 | Sửa `amount` chỉ đổi `expectedAmount` của kỳ `UNPAID` có `dueDate` ≥ hôm nay. Kỳ quá hạn giữ số cũ |
| BR-F08-04 | Sửa `cycle`, `dueDay` hoặc `dueMonth`: xóa kỳ `UNPAID` có `dueDate` ≥ hôm nay rồi sinh lại. Kỳ quá hạn, `PAID`, `SKIPPED` giữ nguyên |
| BR-F08-05 | Sau khi sửa lịch, kỳ mới đầu tiên nằm ở tuần/tháng/năm **sau** kỳ mới nhất còn giữ lại, để không trả hai lần trong một chu kỳ |
| BR-F08-06 | Bill `PAUSED` và `CANCELLED` không sinh kỳ mới và không vào lịch |

---

### F-08.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-08-01 | Sinh kỳ theo BR-F08-01 đến BR-F08-06 | High | Draft |
| FR-08-02 | Lịch và báo cáo hiện mỗi kỳ `UNPAID` một dòng | High | Draft |
| FR-08-03 | Trả một kỳ theo `periodId`; gửi trùng không tạo Payment thứ hai | High | Draft |
| FR-08-04 | Bỏ qua kỳ `UNPAID` và bỏ đánh dấu bỏ qua | High | Draft |
| FR-08-05 | Hoàn tác Payment, đưa kỳ về `UNPAID` | High | Draft |
| FR-08-06 | Khi tiếp tục bill, chọn **Bỏ qua** hoặc **Vẫn nợ** cho các kỳ rơi vào thời gian dừng | High | Draft |
| FR-08-07 | Người xem gọi các thao tác ghi ở trên nhận 403 | High | Draft |

**Acceptance Criteria** (hôm nay 19/12/2026 nếu không ghi khác):

- **AC-08-01:** Tạo Internet VNPT 250.000 ₫, MONTHLY ngày 15, `firstDueDate` 15/11/2026 → nhóm Quá hạn có hai dòng 15/11 và 15/12, tổng 500.000 ₫; kỳ 15/01/2027 là `UNPAID`
- **AC-08-02:** Gửi hai lần yêu cầu trả kỳ 15/12/2026 → một Payment; lần hai nhận 409; kỳ 15/01/2027 vẫn `UNPAID`
- **AC-08-03:** Hoàn tác Payment 250.000 ₫ có `paidOn` 19/12/2026 → kỳ về `UNPAID`; tổng đã trả tháng 12/2026 giảm 250.000 ₫; Payment vẫn còn, có `voidedAt`
- **AC-08-04:** Netflix ngày 20, tạm dừng 19/12/2026, tiếp tục 25/03/2027, chọn **Bỏ qua** → bốn kỳ 20/12, 20/01, 20/02, 20/03 là `SKIPPED`; kỳ tới 20/04/2027
- **AC-08-05:** Như trên nhưng chọn **Vẫn nợ** → bốn kỳ `UNPAID`, quá hạn 1.040.000 ₫
- **AC-08-06:** Internet đã trả kỳ 15/12/2026, đổi `dueDay` từ 15 sang 20 → kỳ tới là 20/01/2027, không phải 20/12/2026

---

### F-08.4 API

| Method và path | Operation ID | Kết quả lỗi chính |
|----------------|--------------|-------------------|
| `GET /api/v1/periods?windowDays=7` | `listDuePeriods` | — |
| `POST /api/v1/periods/{periodId}/payments` | `payPeriod` | 409 nếu kỳ không còn `UNPAID` |
| `POST /api/v1/periods/{periodId}/skip` | `skipPeriod` | 409 nếu kỳ không còn `UNPAID` |
| `POST /api/v1/periods/{periodId}/unskip` | `unskipPeriod` | 409 nếu kỳ không phải `SKIPPED` |
| `POST /api/v1/payments/{paymentId}/void` | `voidPayment` | 409 nếu đã hoàn tác |
| `POST /api/v1/bills/{billId}/resume` | `resumeBill` | 400 nếu thiếu lựa chọn `SKIP` hoặc `KEEP` |

**Error messages:**

| Tình huống | Câu hiển thị |
|-----------|--------------|
| Trả kỳ đã trả | `Kỳ đến hạn 15/12/2026 của Internet VNPT đã được đánh dấu đã trả.` |
| Hoàn tác hai lần | `Thanh toán này đã được hoàn tác.` |
| `firstDueDate` không khớp lịch | `Kỳ đầu tiên phải trùng với ngày đến hạn của hóa đơn.` |

---

### F-08.5 Dependencies

- Thay đổi F-02, F-03, F-04, F-05, F-06; xem bảng thay thế trong [README](../README.md)
- **UI Reference:** TBD — chưa có mockup `/bills/{id}` và hộp thoại tiếp tục
