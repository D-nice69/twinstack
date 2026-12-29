## F-09 Hóa đơn biến động

### F-09.1 Description

**Priority:** High

**Brief Description:**
Tiền điện, nước thay đổi mỗi kỳ. Hệ thống ước tính từ các kỳ đã trả, sau đó Chủ tài khoản nhập số thật khi có giấy báo.

**User Story:**
**As a** Chủ tài khoản, **I want to** thấy trước tiền điện khoảng bao nhiêu **so that** tôi chuẩn bị đủ tiền trong tuần.

**In Scope:** loại `VARIABLE`, ước tính, nhập số thật, nhãn "ước tính".

**Out of Scope:** đọc chỉ số công tơ, tính theo bậc giá điện, lấy hóa đơn tự động từ EVN.

**Related Use Cases:** UC-05, UC-07, UC-11

**Concept C#:** strategy, LINQ, nullable reference/value types, làm tròn `decimal`.

---

### F-09.2 Quy tắc tính tiền

| Rule ID | Description |
|---------|-------------|
| BR-F09-01 | `FIXED`: số tiền của kỳ = `expectedAmount` |
| BR-F09-02 | `VARIABLE` đã nhập số thật: số tiền của kỳ = `actualAmount` |
| BR-F09-03 | `VARIABLE` chưa có số thật: ước tính = trung bình Payment chưa hoàn tác của tối đa 3 kỳ `PAID` gần nhất, làm tròn đến 1.000 ₫ (nửa thì làm tròn lên) |
| BR-F09-04 | Không có kỳ `PAID` nào: hiện `Chưa có số tiền` và không cộng vào tổng |
| BR-F09-05 | Ước tính được tính lúc đọc, không lưu DB |
| BR-F09-06 | Trả kỳ chưa nhập số thật: số tiền trong Payment được ghi luôn vào `actualAmount` |
| BR-F09-07 | Không đổi `amountType` sau khi bill đã có Payment |

---

### F-09.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-09-01 | Tạo bill `VARIABLE` không cần `amount` | High | Draft |
| FR-09-02 | Hiện ước tính kèm chữ `ước tính` và dấu `~` | High | Draft |
| FR-09-03 | Nhập, sửa `actualAmount` khi kỳ còn `UNPAID` | High | Draft |
| FR-09-04 | Tổng phải trả ghi rõ phần ước tính | High | Draft |

**Acceptance Criteria** (hôm nay 19/12/2026):

- **AC-09-01:** Điện EVN trả ba kỳ gần nhất 420.000, 510.000, 480.000 → kỳ 25/12/2026 hiện `~470.000 ₫ (ước tính)`
- **AC-09-02:** Tab 7 ngày có Internet quá hạn 250.000 ₫, Netflix 260.000 ₫, Điện ~470.000 ₫ → tổng 980.000 ₫, ghi "gồm 470.000 ₫ ước tính"
- **AC-09-03:** Nhập số thật 533.000 ₫ → mất chữ `ước tính`, tổng thành 1.043.000 ₫
- **AC-09-04:** Bill mới chưa trả kỳ nào → hiện `Chưa có số tiền`, tổng không đổi
- **AC-09-05:** Hoàn tác một Payment → kỳ đó không còn được dùng để ước tính

---

### F-09.4 API

| Method và path | Operation ID | Kết quả lỗi chính |
|----------------|--------------|-------------------|
| `PUT /api/v1/periods/{periodId}/actual-amount` | `setActualAmount` | 409 nếu kỳ không còn `UNPAID`; 400 nếu bill là `FIXED` |

**Error message:** `Số tiền phải là số nguyên VND lớn hơn 0.`

---

### F-09.5 Dependencies

- F-08
- **UI Reference:** TBD — cần bổ sung vào `docs/vi/mockups/bill-form.html` và `dashboard.html`
