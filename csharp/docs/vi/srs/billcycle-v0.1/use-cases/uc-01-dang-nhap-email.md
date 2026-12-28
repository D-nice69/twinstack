# Use Case: Đăng nhập bằng email

**Use Case ID:** UC-01  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng nhập bằng email

**Brief Description:**
Người dùng nhập email và mật khẩu. Hệ thống tạo cookie Identity và điều hướng theo vai `ACCOUNT_OWNER`, `VIEWER`, hoặc `PENDING`.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- App chạy local
- Tài khoản `ACTIVE` có mật khẩu

**Postconditions:**
- Cookie đăng nhập được tạo
- Chủ tài khoản / Người xem vào Dashboard
- PENDING vào `/pending`

**Trigger:**
Người dùng nhấn **Đăng nhập** trên `/login`.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng mở `/login`
2. Hệ thống hiện form email, mật khẩu, nút Google, link Đăng ký
3. Người dùng nhập `admin@local` và mật khẩu seed
4. Hệ thống xác thực Identity, tạo cookie
5. Hệ thống mở `/dashboard` với lịch đến hạn
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: PENDING
**Condition:** `role = PENDING`

**Steps:**
1. Hệ thống tạo cookie
2. Hệ thống mở `/pending`
3. Use case kết thúc

### 3.2 Alternative Flow B: Người xem
**Condition:** `role = VIEWER`

**Steps:**
1. Hệ thống mở dashboard không có nút tạo hóa đơn hay Đã trả
2. Use case kết thúc thành công

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Sai thông tin
**Condition:** Email không có hoặc mật khẩu sai

**Steps:**
1. Hệ thống không tạo cookie
2. Hiện `Email hoặc mật khẩu không đúng.`
3. Ở lại `/login`

### 4.2 Exception B: DISABLED
**Condition:** `status = DISABLED`

**Steps:**
1. Từ chối đăng nhập
2. Hiện `Tài khoản đã bị khóa. Liên hệ Chủ tài khoản.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-01-01 | Seed admin vẫn phải đăng nhập |
| BR-01-02 | Email không phân biệt hoa thường |
| BR-01-03 | Cookie hết hạn sau 8 giờ không thao tác |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-01 | Đăng nhập hợp lệ tạo cookie và điều hướng theo vai |
| FR-01-02 | Sai thông tin không tạo cookie |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| email | string | Yes | trim, lowercase |
| password | string | Yes | 8–72 ký tự |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| auth cookie | cookie HttpOnly | Phiên đăng nhập |

---

## 8. User Interface Requirements

**Screen/Page:** Đăng nhập (`/login`)

**Key UI Elements:**
- Email, Mật khẩu, Đăng nhập, Google, Đăng ký

**UI Reference:** `docs/vi/mockups/login.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-02 | related | Sang đăng ký |
| UC-03 | alternative | Google |
| UC-04 | follow-up | PENDING chờ gán vai |

---

## 10. Notes

```mermaid
sequenceDiagram
    participant User as NguoiDung
    participant App as BillCycle
    User->>App: POST /login
    App-->>User: Cookie + dashboard
```
