# Use Case: Xem lịch đến hạn

**Use Case ID:** UC-06  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Xem lịch đến hạn

**Brief Description:**
Chủ tài khoản hoặc Người xem mở dashboard, chọn cửa sổ 7 ngày hoặc 30 ngày. Hệ thống liệt kê bill `ACTIVE` đến hạn trong cửa sổ và bill quá hạn chưa trả.

**Actor(s):**
- **Primary Actor:** Chủ tài khoản
- **Secondary Actor(s):** Người xem

**Priority:** High

**Preconditions:**
- Đã đăng nhập với vai OWNER hoặc VIEWER

**Postconditions:**
- Danh sách khớp nextDueDate; không đổi dữ liệu

**Trigger:**
Mở `/dashboard` buổi sáng hoặc khi cần biết khoản sắp đến hạn.

---

## 2. Main Success Scenario (Basic Flow)

1. Actor mở Dashboard ngày 19/12/2026, tab 7 ngày
2. Hệ thống lấy today = 19/12/2026
3. Hệ thống hiện bill ACTIVE có nextDueDate từ 19/12 đến 26/12, cộng bill quá hạn
4. Netflix hạn 20/12 hiện trong danh sách; tiền nhà hạn 05/01 hiện ở tab 30 ngày
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Tab 30 ngày
**Condition:** Actor chọn 30 ngày

**Steps:**
1. Hệ thống mở cửa sổ đến today+30
2. Vẫn giữ nhóm Quá hạn phía trên

### 3.2 Alternative Flow B: Người xem
**Condition:** VIEWER

**Steps:**
1. Hệ thống ẩn nút Đã trả
2. Vẫn hiện số tiền và ngày

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: PENDING
**Condition:** role PENDING

**Steps:**
1. Redirect `/pending`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-06-01 | Chỉ bill ACTIVE vào lịch |
| BR-06-02 | OVERDUE khi nextDueDate < today |
| BR-06-03 | PAUSED và CANCELLED không vào lịch |
| BR-06-04 | Người xem được xem lịch |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-03-01 | Tab 7 ngày trả đúng bill đến hạn và quá hạn |
| FR-03-02 | Tab 30 ngày trả đúng cửa sổ 30 ngày |
| FR-03-03 | VIEWER xem được lịch, không có nút Đã trả |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| windowDays | int | No | 7 hoặc 30; mặc định 7 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| dueItems | list | tên, amount, nextDueDate, overdue flag |

---

## 8. User Interface Requirements

**Screen/Page:** Dashboard (`/dashboard`)

**Key UI Elements:**
- Tab 7 ngày / 30 ngày
- Nhóm Quá hạn
- Nút Đã trả (Chủ tài khoản)

**UI Reference:** `docs/vi/mockups/dashboard.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-05 | includes | Đọc bill |
| UC-07 | extends | Chủ tài khoản đánh dấu đã trả từ lịch |

---

## 10. Notes

Ví dụ ngày 19/12/2026: cửa sổ 7 ngày là 19/12–26/12.
