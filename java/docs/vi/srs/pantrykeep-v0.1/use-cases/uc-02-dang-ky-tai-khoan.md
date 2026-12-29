# Use Case: Đăng ký tài khoản

**Use Case ID:** UC-02  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng ký tài khoản

**Brief Description:**
Người mới tạo tài khoản bằng email, tên hiển thị và mật khẩu trên React. API lưu user `PENDING` rồi UI yêu cầu đăng nhập.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- UI và API đang chạy
- Email chưa tồn tại trong `User`

**Postconditions:**
- Bản ghi `User` mới với `role = PENDING`, `status = ACTIVE`
- Người dùng được chuyển về `/login` kèm thông báo chờ gán vai

**Trigger:**
Người dùng nhấn **Đăng ký** trên `/login` hoặc mở `/register`.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng mở `/register`
2. React hiện form tên hiển thị, email, mật khẩu, nhập lại mật khẩu
3. Người dùng nhập `Lan Nguyễn`, `lan@example.com`, mật khẩu hợp lệ, nhấn **Tạo tài khoản**
4. React `POST /api/v1/auth/register`
5. API hash mật khẩu, lưu user `PENDING`
6. React chuyển `/login` với thông báo `Đăng ký thành công. Đăng nhập rồi chờ Chủ hộ gán vai.`
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Hủy đăng ký
**Condition:** Người dùng nhấn **Quay lại đăng nhập**

**Steps:**
1. Hệ thống không lưu user
2. React mở `/login`
3. Use case kết thúc

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Email đã dùng
**Condition:** Email trùng user hiện có

**Steps:**
1. API không tạo user, trả 409
2. React hiện `Email này đã được đăng ký.`
3. Người dùng sửa email hoặc sang đăng nhập

### 4.2 Exception B: Mật khẩu không khớp hoặc quá ngắn
**Condition:** Mật khẩu < 8 ký tự hoặc hai ô mật khẩu khác nhau

**Steps:**
1. React giữ dữ liệu đã nhập trừ mật khẩu
2. Hiện lỗi dưới field tương ứng (client); API cũng từ chối nếu request tới server
3. Flow quay lại bước 3 của Main Flow

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-02-01 | Mọi đăng ký mở; không cần lời mời |
| BR-02-02 | User mới luôn `PENDING` cho đến khi Chủ hộ gán vai |
| BR-02-03 | Không cho đăng ký email `admin@local` |
| BR-02-04 | Không gửi email xác minh |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-03 | Khi khách gửi đăng ký hợp lệ với email chưa dùng, hệ thống tạo user `PENDING` và không cấp quyền xem kho |
| FR-01-04 | Khi email đã tồn tại, hệ thống từ chối tạo user và UI hiện lỗi trên form đăng ký |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| displayName | string | Yes | trim, 1–80 ký tự |
| email | string | Yes | định dạng email, unique |
| password | string | Yes | 8–72 ký tự |
| passwordConfirm | string | Yes | khớp password (kiểm tra trên UI; API nhận `password`) |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| user.id | UUID | Tài khoản mới |
| user.role | enum | `PENDING` |

---

## 8. User Interface Requirements

**Screen/Page:** Đăng ký (`/register`)

**Key UI Elements:**
- Tên hiển thị, Email, Mật khẩu, Nhập lại mật khẩu
- Nút Tạo tài khoản
- Link Quay lại đăng nhập

**UI Reference:** `docs/vi/mockups/register.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-01 | follow-up | Sau đăng ký, người dùng đăng nhập |
| UC-04 | follow-up | Chủ hộ gán vai cho tài khoản mới |
| UC-03 | alternative | Tạo tài khoản qua Google |

---

## 10. Notes

Đăng ký mở phù hợp demo phỏng vấn: reviewer tự tạo user, rồi đăng nhập admin để gán vai.
