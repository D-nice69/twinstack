# Use Case: Đăng nhập Google

**Use Case ID:** UC-03  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng nhập Google

**Brief Description:**
Người dùng chọn đăng nhập Google. Hệ thống liên kết hoặc tạo user theo Google `sub`/email, tạo session, rồi điều hướng theo vai.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Google Identity

**Priority:** High

**Preconditions:**
- `GOOGLE_CLIENT_ID` và `GOOGLE_CLIENT_SECRET` đã cấu hình
- Người dùng có tài khoản Google

**Postconditions:**
- User tồn tại với `googleSubject`
- Session được tạo
- User mới có `role = PENDING`

**Trigger:**
Người dùng nhấn **Đăng nhập bằng Google** trên `/login`.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng nhấn **Đăng nhập bằng Google**
2. Hệ thống chuyển hướng sang Google với `state` hợp lệ
3. Người dùng đồng ý consent Google
4. Google redirect về PantryKeep kèm mã ủy quyền
5. Hệ thống lấy email và `sub`, tìm user theo `googleSubject` hoặc email
6. Nếu user đã có vai Chủ hộ hoặc Thành viên, hệ thống tạo session và mở `/dashboard`
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Lần đầu đăng nhập Google
**Condition:** Chưa có user với `sub` hoặc email đó

**Steps:**
1. Hệ thống tạo user `PENDING`, lưu `googleSubject`, `passwordHash = null`
2. Hệ thống tạo session và mở `/pending`
3. Use case kết thúc; chờ UC-04

### 3.2 Alternative Flow B: Email đã đăng ký bằng mật khẩu
**Condition:** Email Google trùng user đã có `passwordHash` và chưa có `googleSubject`

**Steps:**
1. Hệ thống gắn `googleSubject` vào user hiện có
2. Hệ thống đăng nhập theo `role` hiện tại
3. Rejoin kết thúc thành công

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Thiếu cấu hình Google
**Condition:** Client ID hoặc secret trống

**Steps:**
1. Hệ thống không redirect Google
2. Hệ thống hiện `Đăng nhập Google chưa được cấu hình. Dùng email và mật khẩu.`
3. Người dùng ở lại `/login`

### 4.2 Exception B: Người dùng hủy consent
**Condition:** Google trả `access_denied`

**Steps:**
1. Hệ thống hiện `Bạn đã hủy đăng nhập Google.`
2. Flow kết thúc trên `/login`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-03-01 | Google `sub` là khóa liên kết ổn định |
| BR-03-02 | User chỉ-Google không đăng nhập form mật khẩu cho đến khi đặt mật khẩu — đặt mật khẩu TBD phase sau |
| BR-03-03 | Facebook OAuth ngoài phạm vi v0.1 |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-05 | Khi Google trả hồ sơ hợp lệ, hệ thống tạo hoặc liên kết user rồi tạo session giống UC-01 |
| FR-01-06 | Khi thiếu cấu hình Google, hệ thống vẫn cho đăng nhập email/mật khẩu |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| googleSubject | string | Yes | từ Google `sub` |
| email | string | Yes | email Google đã xác minh |
| displayName | string | No | lấy từ Google nếu user mới |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| session | cookie | Phiên đăng nhập |
| user.role | enum | Vai hiện tại |

---

## 8. User Interface Requirements

**Screen/Page:** Đăng nhập (`/login`)

**Key UI Elements:**
- Nút Đăng nhập bằng Google
- Thông báo lỗi cấu hình hoặc hủy consent

**UI Reference:** `docs/vi/mockups/login.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-01 | alternative | Đăng nhập bằng mật khẩu |
| UC-02 | alternative | Đăng ký bằng form |
| UC-04 | follow-up | User Google mới chờ gán vai |

---

## 10. Notes

```mermaid
sequenceDiagram
    participant User as NguoiDung
    participant App as PantryKeep
    participant Google as GoogleIdentity
    User->>App: Bam Dang nhap Google
    App->>Google: Redirect OAuth
    Google-->>User: Consent
    Google->>App: Callback code
    App->>Google: Doi code lay profile
    App-->>User: Session + dashboard hoac pending
```
