# Use Case: Đánh dấu đã trả

**Use Case ID:** UC-07  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đánh dấu đã trả

**Brief Description:**
Chủ tài khoản xác nhận đã trả một kỳ. Hệ thống ghi Payment và dời `nextDueDate` sang kỳ sau. BillCycle không chuyển tiền.

**Actor(s):**
- **Primary Actor:** Chủ tài khoản
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Bill `ACTIVE`
- Kỳ `nextDueDate` chưa có Payment

**Postconditions:**
- Có Payment cho `periodDueDate` cũ
- `nextDueDate` = kỳ kế tiếp theo cycle

**Trigger:**
Chủ tài khoản nhấn **Đã trả** trên dashboard hoặc trang hóa đơn.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ tài khoản nhấn Đã trả trên `Internet VNPT`, kỳ 15/12/2026, 250.000 ₫
2. Hệ thống hiện xác nhận số tiền và ngày trả mặc định hôm nay
3. Chủ tài khoản xác nhận
4. Hệ thống ghi Payment, đặt nextDueDate = 15/01/2027
5. Dòng biến mất khỏi lịch quá hạn/đến hạn hiện tại
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Trả khác số tiền kỳ này
**Condition:** Chủ tài khoản sửa amount lúc xác nhận, ví dụ internet tháng này 270.000 ₫

**Steps:**
1. Hệ thống lưu Payment.amount = 270000
2. bill.amount giữ 250000 cho kỳ sau trừ khi sửa bill
3. nextDueDate vẫn dời một kỳ

### 3.2 Alternative Flow B: Chu kỳ tuần
**Condition:** WEEKLY

**Steps:**
1. nextDueDate mới = nextDueDate cũ + 7 ngày

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Trả trùng kỳ
**Condition:** `periodDueDate` client gửi lên đã có Payment, ví dụ nhấn Đã trả hai lần hoặc mở hai tab

**Steps:**
1. Từ chối; không ghi Payment cho kỳ 15/01/2027
2. Hiện `Kỳ đến hạn 15/12/2026 của Internet VNPT đã được đánh dấu đã trả.`

### 4.2 Exception B: Người xem nhấn Đã trả
**Condition:** VIEWER POST

**Steps:**
1. 403
2. Không ghi Payment

### 4.3 Exception C: Bill PAUSED hoặc CANCELLED
**Condition:** status khác ACTIVE

**Steps:**
1. Từ chối
2. Hiện `Chỉ hóa đơn đang theo dõi mới đánh dấu đã trả.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-07-01 | Chỉ ACCOUNT_OWNER đánh dấu đã trả |
| BR-07-02 | Một kỳ một Payment |
| BR-07-03 | MONTHLY: nextDueDate mới = cùng dueDay tháng sau |
| BR-07-04 | YEARLY: nextDueDate mới = cùng ngày năm sau |
| BR-07-05 | paidOn không được sau hôm nay |
| BR-07-06 | Client phải gửi `periodDueDate` đang hiển thị. Hệ thống chỉ ghi khi giá trị này bằng `nextDueDate` hiện tại |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-04-01 | Đánh dấu đã trả ghi Payment và dời nextDueDate trong một transaction |
| FR-04-02 | Trả trùng kỳ bị từ chối |
| FR-04-03 | VIEWER không đánh dấu đã trả |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| billId | UUID | Yes | ACTIVE |
| periodDueDate | date | Yes | = nextDueDate hiện tại |
| amount | decimal | Yes | VND nguyên > 0 |
| paidOn | date | Yes | ≤ today |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| payment.id | UUID | lần trả |
| bill.nextDueDate | date | kỳ sau |

---

## 8. User Interface Requirements

**Screen/Page:** Dashboard và `/bills/{id}`

**Key UI Elements:**
- Nút Đã trả
- Hộp xác nhận số tiền và ngày trả

**UI Reference:** `docs/vi/mockups/dashboard.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | includes | Thao tác từ lịch |
| UC-09 | follow-up | Payment vào báo cáo tháng |

---

## 10. Notes

```mermaid
sequenceDiagram
    participant ChuTk as ChuTaiKhoan
    participant App as BillCycle
    participant Db as SQLite
    ChuTk->>App: Xac nhan Da tra Internet 15/12
    App->>Db: BEGIN insert Payment update nextDueDate
    App->>Db: COMMIT
    App-->>ChuTk: Lich cap nhat
```
