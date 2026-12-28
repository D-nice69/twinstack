# Use Case: Tạm dừng hoặc hủy hóa đơn

**Use Case ID:** UC-08  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Tạm dừng hoặc hủy hóa đơn

**Brief Description:**
Chủ tài khoản tạm dừng theo dõi (ví dụ tạm ngưng Netflix) hoặc hủy hẳn. Bill không ACTIVE biến mất khỏi lịch đến hạn. Payment cũ giữ nguyên.

**Actor(s):**
- **Primary Actor:** Chủ tài khoản
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Bill tồn tại
- Chủ tài khoản đã đăng nhập

**Postconditions:**
- PAUSED hoặc CANCELLED
- Lịch đến hạn không còn bill đó

**Trigger:**
Chủ tài khoản nhấn **Tạm dừng** hoặc **Hủy** trên trang hóa đơn.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ tài khoản mở Netflix
2. Nhấn **Tạm dừng**, xác nhận
3. Hệ thống đặt `PAUSED`, ghi statusChangedAt/By
4. Dashboard không còn Netflix
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Tiếp tục theo dõi
**Condition:** Bill PAUSED, Chủ tài khoản nhấn **Tiếp tục**

**Steps:**
1. Hệ thống đặt ACTIVE
2. Nếu nextDueDate đã qua, bill hiện nhóm Quá hạn
3. Use case kết thúc

### 3.2 Alternative Flow B: Hủy
**Condition:** Nhấn Hủy và xác nhận

**Steps:**
1. Hệ thống đặt CANCELLED
2. Không cho Tiếp tục ở v0.1 — muốn theo dõi lại thì tạo bill mới
3. Use case kết thúc

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Hủy khi chưa xác nhận
**Condition:** Đóng hộp thoại

**Steps:**
1. Status không đổi

### 4.2 Exception B: Người xem đổi status
**Condition:** VIEWER POST

**Steps:**
1. 403

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-08-01 | PAUSED có thể trở lại ACTIVE |
| BR-08-02 | CANCELLED là trạng thái cuối ở v0.1 |
| BR-08-03 | Payment cũ không xóa khi pause/hủy |
| BR-08-04 | Chỉ OWNER đổi status |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-05-01 | Tạm dừng đưa bill khỏi lịch đến hạn |
| FR-05-02 | Tiếp tục đưa bill PAUSED về ACTIVE |
| FR-05-03 | Hủy đặt CANCELLED và giữ lịch sử Payment |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| billId | UUID | Yes | tồn tại |
| action | enum | Yes | PAUSE/RESUME/CANCEL |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| bill.status | enum | trạng thái mới |

---

## 8. User Interface Requirements

**Screen/Page:** Chi tiết hóa đơn `/bills/{id}`

**Key UI Elements:**
- Nút Tạm dừng, Tiếp tục, Hủy
- Hộp xác nhận

**UI Reference:** `docs/vi/mockups/bills.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-05 | includes | Bill phải tồn tại |
| UC-06 | follow-up | Lịch lọc theo status |

---

## 10. Notes

Tạm dừng Netflix là kịch bản demo rõ cho phỏng vấn.
