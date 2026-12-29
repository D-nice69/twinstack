# Use Case: Xem báo cáo chi tháng

**Use Case ID:** UC-09  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Xem báo cáo chi tháng

**Brief Description:**
Chủ tài khoản hoặc Người xem chọn tháng. Hệ thống cộng Payment theo `paidOn`, nhóm theo hóa đơn và category, đồng thời liệt kê bill ACTIVE còn quá hạn.

**Actor(s):**
- **Primary Actor:** Chủ tài khoản
- **Secondary Actor(s):** Người xem

**Priority:** High

**Preconditions:**
- Đã đăng nhập OWNER hoặc VIEWER

**Postconditions:**
- Báo cáo hiển thị; dữ liệu không đổi

**Trigger:**
Mở `/reports`, chọn `12/2026`.

---

## 2. Main Success Scenario (Basic Flow)

1. Actor mở Báo cáo, tháng 12/2026
2. Hệ thống cộng Payment có paidOn trong tháng 12
3. Hiện từng khoản: Tiền nhà 8.000.000 ₫ đã trả; Internet 250.000 ₫ đã trả; Netflix chưa trả
4. Hiện tổng đã trả và danh sách còn nợ
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Tháng chưa có Payment
**Condition:** Không có paidOn trong tháng

**Steps:**
1. Tổng đã trả = 0 ₫
2. Vẫn hiện khoản quá hạn nếu có

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: PENDING mở báo cáo
**Condition:** PENDING

**Steps:**
1. Redirect `/pending`

### 4.2 Exception B: Tháng sai
**Condition:** `13/2026`

**Steps:**
1. Dùng tháng hiện tại
2. Cảnh báo tháng không hợp lệ

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-09-01 | Tổng đã trả = tổng Payment.amount theo paidOn trong tháng |
| BR-09-02 | Còn nợ = bill ACTIVE có nextDueDate ≤ ngày cuối tháng đang xem. Tách hai nhóm: "Quá hạn" (nextDueDate < hôm nay) và "Chưa đến hạn" (còn lại) |
| BR-09-03 | VIEWER xem được báo cáo |
| BR-09-04 | Tiền hiển thị VND |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-06-01 | Báo cáo tháng trả tổng đã trả và chi tiết Payment |
| FR-06-02 | Báo cáo liệt kê khoản còn nợ theo BR-09-02 |
| FR-06-03 | VIEWER mở được /reports |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| month | string | No | MM/YYYY |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| paidTotal | decimal | tổng đã trả |
| unpaidItems | list | khoản còn nợ |
| paidItems | list | payment trong tháng |

---

## 8. User Interface Requirements

**Screen/Page:** `/reports`

**Key UI Elements:**
- Chọn tháng
- Tổng đã trả
- Bảng đã trả / còn nợ

**UI Reference:** `docs/vi/mockups/report.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-07 | includes | Payment là nguồn đã trả |
| UC-06 | related | Quá hạn cũng hiện trên dashboard |

---

## 10. Notes

Người xem được xem báo cáo — đúng quyền đã chốt: chỉ xem lịch đến hạn và báo cáo tháng.
