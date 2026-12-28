# Use Case: Đăng ký tài khoản

**Use Case ID:** UC-02  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng ký tài khoản

**Brief Description:**
Người mới đăng ký bằng email. Hệ thống tạo user `PENDING`. Chủ tài khoản gán vai sau.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Email chưa tồn tại

**Postconditions:**
- User `PENDING` được lưu
- Người dùng được bảo đăng nhập và chờ gán vai

**Trigger:**
Người dùng mở `/register` và gửi form hợp lệ.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng mở `/register`
2. Nhập tên, email, mật khẩu, nhập lại mật khẩu
3. Hệ thống tạo user `PENDING`
4. Hệ thống chuyển `/login` với thông báo chờ gán vai
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Hủy
**Condition:** Nhấn quay lại đăng nhập

**Steps:**
1. Không lưu user
2. Mở `/login`

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Email trùng
**Condition:** Email đã có

**Steps:**
1. Không tạo user
2. Hiện `Email này đã được đăng ký.`

### 4.2 Exception B: Mật khẩu không hợp lệ
**Condition:** < 8 ký tự hoặc hai ô không khớp

**Steps:**
1. Hiện lỗi dưới field
2. Không lưu

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-02-01 | Đăng ký mở |
| BR-02-02 | User mới luôn PENDING |
| BR-02-03 | Không đăng ký `admin@local` |
| BR-02-04 | v0.1 không xác minh email |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-03 | Đăng ký hợp lệ tạo user PENDING |
| FR-01-04 | Email trùng bị từ chối |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| displayName | string | Yes | 1–80 |
| email | string | Yes | unique |
| password | string | Yes | 8–72 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| user.role | enum | PENDING |

---

## 8. User Interface Requirements

**Screen/Page:** Đăng ký (`/register`)

**Key UI Elements:**
- Form đăng ký, nút Tạo tài khoản

**UI Reference:** `docs/vi/mockups/register.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-01 | follow-up | Đăng nhập sau đăng ký |
| UC-04 | follow-up | Gán vai |

---

## 10. Notes

Cùng mô hình auth với PantryKeep để người học so sánh Spring Security và ASP.NET Core Identity.
