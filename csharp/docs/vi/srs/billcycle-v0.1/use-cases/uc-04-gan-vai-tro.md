# Use Case: Gán vai trò

**Use Case ID:** UC-04  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Gán vai trò

**Brief Description:**
Chủ tài khoản gán `ACCOUNT_OWNER` hoặc `VIEWER` cho user đã đăng ký, hoặc đưa về `PENDING`.

**Actor(s):**
- **Primary Actor:** Chủ tài khoản
- **Secondary Actor(s):** User được gán vai

**Priority:** High

**Preconditions:**
- Chủ tài khoản đã đăng nhập

**Postconditions:**
- Vai mới có hiệu lực ở request sau
- Audit được ghi

**Trigger:**
Chủ tài khoản mở `/members` và lưu vai.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ tài khoản mở **Thành viên**
2. Chọn user PENDING, vai **Người xem**, Lưu
3. Hệ thống cập nhật `VIEWER`
4. Hiện thông báo thành công
5. Use case kết thúc

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Nâng Chủ tài khoản
**Condition:** Chọn `ACCOUNT_OWNER`

**Steps:**
1. Hệ thống hỏi xác nhận
2. Lưu vai mới

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Người xem mở /members
**Condition:** `VIEWER` hoặc `PENDING`

**Steps:**
1. 403
2. `Bạn không có quyền quản lý thành viên.`

### 4.2 Exception B: Mất Chủ tài khoản cuối
**Condition:** Hạ owner duy nhất

**Steps:**
1. Từ chối
2. `Phải còn ít nhất một Chủ tài khoản.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-04-01 | Chỉ ACCOUNT_OWNER gán vai |
| BR-04-02 | Luôn còn ≥ 1 ACCOUNT_OWNER ACTIVE |
| BR-04-03 | Đăng ký mở, gán vai sau |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-07-01 | Gán vai hợp lệ cập nhật role và audit |
| FR-07-02 | Không để mất Chủ tài khoản cuối |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| userId | UUID | Yes | tồn tại |
| role | enum | Yes | OWNER/VIEWER/PENDING |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| user.role | enum | Vai mới |

---

## 8. User Interface Requirements

**Screen/Page:** `/members`

**Key UI Elements:**
- Bảng user, dropdown vai, Khóa

**UI Reference:** `docs/vi/mockups/members.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-02 | includes | User đã đăng ký |
| UC-06 | follow-up | VIEWER xem lịch đến hạn |

---

## 10. Notes

Người xem = vai chỉ đọc lịch và báo cáo, đúng yêu cầu đã chốt.
