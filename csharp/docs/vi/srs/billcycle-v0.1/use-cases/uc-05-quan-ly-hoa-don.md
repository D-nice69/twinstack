# Use Case: Quản lý hóa đơn định kỳ

**Use Case ID:** UC-05  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Quản lý hóa đơn định kỳ

**Brief Description:**
Chủ tài khoản tạo và sửa hóa đơn: tiền nhà, internet, Netflix. Hệ thống tính `nextDueDate` từ chu kỳ và ngày đến hạn.

**Actor(s):**
- **Primary Actor:** Chủ tài khoản
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Chủ tài khoản đã đăng nhập

**Postconditions:**
- Bill `ACTIVE` xuất hiện trên danh sách và lịch đến hạn nếu ngày nằm trong cửa sổ

**Trigger:**
Chủ tài khoản nhấn **Thêm hóa đơn**.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ tài khoản mở `/bills`
2. Hệ thống liệt kê hóa đơn
3. Chủ tài khoản nhấn Thêm, nhập `Internet VNPT`, `TIEN_ICH`, `250000`, `MONTHLY`, ngày `15`
4. Hệ thống tính `nextDueDate` = ngày 15 gần nhất chưa qua; nếu hôm nay đã qua 15 thì tháng sau
5. Hệ thống lưu bill `ACTIVE` và mở lại danh sách
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Sửa số tiền
**Condition:** Netflix tăng giá

**Steps:**
1. Chủ tài khoản sửa amount thành `280000`
2. Hệ thống lưu; Payment cũ giữ amount lúc trả
3. Kỳ sau dùng amount mới

### 3.2 Alternative Flow B: Chu kỳ tuần
**Condition:** cycle = WEEKLY, dueDay = 1 (Thứ Hai)

**Steps:**
1. Hệ thống đặt nextDueDate là thứ Hai gần nhất chưa qua
2. Use case kết thúc thành công

### 3.3 Alternative Flow C: Chu kỳ năm
**Condition:** cycle = YEARLY, ví dụ bảo hiểm xe dueDay = 10, dueMonth = 3

**Steps:**
1. Form hiện thêm ô tháng đến hạn
2. Hôm nay 19/12/2026 → nextDueDate = 10/03/2027
3. Use case kết thúc thành công

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Số tiền không hợp lệ
**Condition:** amount ≤ 0 hoặc có phần lẻ

**Steps:**
1. Không lưu
2. Hiện `Số tiền phải là số nguyên VND lớn hơn 0.`

### 4.2 Exception B: Người xem POST tạo bill
**Condition:** VIEWER gửi form

**Steps:**
1. 403
2. Không ghi DB

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-05-01 | amount là số nguyên VND > 0 |
| BR-05-02 | MONTHLY/YEARLY: dueDay 1–28; YEARLY bắt buộc thêm dueMonth 1–12 |
| BR-05-03 | WEEKLY: dueDay 1–7, 1 = Thứ Hai |
| BR-05-04 | Tên hóa đơn unique trong các bill ACTIVE và PAUSED sau trim, không phân biệt hoa thường. Tên của bill CANCELLED được dùng lại |
| BR-05-05 | Người xem không tạo/sửa hóa đơn |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-02-01 | Tạo bill hợp lệ và tính nextDueDate |
| FR-02-02 | Sửa amount/cycle/dueDay của bill ACTIVE hoặc PAUSED |
| FR-02-03 | Người xem không thấy form tạo hóa đơn |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| name | string | Yes | 1–80 |
| category | enum | Yes | danh sách nhóm |
| amount | decimal | Yes | VND nguyên > 0 |
| cycle | enum | Yes | WEEKLY/MONTHLY/YEARLY |
| dueDay | int | Yes | theo cycle |
| dueMonth | int | Khi YEARLY | 1–12 |
| note | string | No | ≤ 200 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| bill.id | UUID | hóa đơn mới |
| nextDueDate | date | kỳ tới |

---

## 8. User Interface Requirements

**Screen/Page:** Hóa đơn (`/bills`), Form (`/bills/new`)

**Key UI Elements:**
- Bảng hóa đơn
- Form tên, nhóm, tiền, chu kỳ, ngày đến hạn

**UI Reference:** `docs/vi/mockups/bills.html`, `docs/vi/mockups/bill-form.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | follow-up | Lịch đọc nextDueDate |
| UC-07 | follow-up | Đánh dấu đã trả |
| UC-08 | follow-up | Tạm dừng/hủy |

---

## 10. Notes

Ba hóa đơn demo: Tiền nhà 8.000.000 ₫ ngày 05; Internet 250.000 ₫ ngày 15; Netflix 260.000 ₫ ngày 20.
