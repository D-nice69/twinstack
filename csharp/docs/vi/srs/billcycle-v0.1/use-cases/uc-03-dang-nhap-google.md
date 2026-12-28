# Use Case: Đăng nhập Google

**Use Case ID:** UC-03  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng nhập Google

**Brief Description:**
Người dùng đăng nhập Google. Hệ thống liên kết hoặc tạo user, tạo cookie, điều hướng theo vai.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Google Identity

**Priority:** High

**Preconditions:**
- Google client id/secret đã cấu hình

**Postconditions:**
- User có `googleSubject`
- Cookie được tạo
- User mới là `PENDING`

**Trigger:**
Nhấn **Đăng nhập bằng Google**.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng nhấn nút Google
2. Hệ thống redirect Google
3. Người dùng đồng ý consent
4. Google callback về BillCycle
5. Hệ thống tìm user theo `sub` hoặc email, tạo cookie
6. User đã có vai vào `/dashboard`
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Lần đầu
**Condition:** Chưa có user

**Steps:**
1. Tạo user PENDING với googleSubject
2. Mở `/pending`

### 3.2 Alternative Flow B: Email đã có mật khẩu
**Condition:** Trùng email chưa gắn Google

**Steps:**
1. Gắn googleSubject vào user hiện có
2. Đăng nhập theo vai hiện tại

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Thiếu cấu hình
**Condition:** Client id/secret trống

**Steps:**
1. Hiện `Đăng nhập Google chưa được cấu hình. Dùng email và mật khẩu.`
2. Ở lại `/login`

### 4.2 Exception B: Hủy consent
**Condition:** Google `access_denied`

**Steps:**
1. Hiện `Bạn đã hủy đăng nhập Google.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-03-01 | Google `sub` là khóa liên kết |
| BR-03-02 | Facebook ngoài phạm vi v0.1 |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-05 | Google hợp lệ tạo/liên kết user và cookie |
| FR-01-06 | Thiếu cấu hình Google vẫn login email được |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| googleSubject | string | Yes | từ Google |
| email | string | Yes | email đã xác minh |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| auth cookie | cookie | Phiên |

---

## 8. User Interface Requirements

**Screen/Page:** `/login`

**Key UI Elements:**
- Nút Google, thông báo lỗi

**UI Reference:** `docs/vi/mockups/login.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-01 | alternative | Email |
| UC-04 | follow-up | User mới chờ vai |

---

## 10. Notes

```mermaid
sequenceDiagram
    participant User as NguoiDung
    participant App as BillCycle
    participant Google as GoogleIdentity
    User->>App: Bam Google
    App->>Google: Redirect
    Google->>App: Callback
    App-->>User: Cookie + dashboard hoac pending
```
