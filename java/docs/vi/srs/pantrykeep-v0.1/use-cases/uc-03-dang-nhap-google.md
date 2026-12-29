# Use Case: Đăng nhập Google

**Use Case ID:** UC-03  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng nhập Google

**Brief Description:**
Người dùng chọn đăng nhập Google trên React. Trình duyệt chuyển sang Spring OAuth rồi Google. Sau callback, API tạo session và redirect về UI React theo vai.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Google Identity

**Priority:** High

**Preconditions:**
- `GOOGLE_CLIENT_ID` và `GOOGLE_CLIENT_SECRET` đã cấu hình trên API
- Người dùng có tài khoản Google
- Google Console khai báo redirect URI cổng 8080

**Postconditions:**
- User tồn tại với `googleSubject`
- Session được tạo
- User mới có `role = PENDING`

**Trigger:**
Người dùng nhấn **Đăng nhập bằng Google** trên `/login`.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng nhấn **Đăng nhập bằng Google**
2. React chuyển trình duyệt sang `http://localhost:8080/oauth2/authorization/google`
3. Hệ thống chuyển hướng sang Google với `state` hợp lệ
4. Người dùng đồng ý consent Google
5. Google redirect về Spring kèm mã ủy quyền
6. API lấy email và `sub`, tìm user theo `googleSubject` hoặc email
7. Nếu user đã có vai Chủ hộ hoặc Thành viên, API tạo session và redirect `http://localhost:5173/dashboard`
8. React gọi `GET /api/v1/auth/me` và hiện Dashboard
9. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Lần đầu đăng nhập Google
**Condition:** Chưa có user với `sub` hoặc email đó

**Steps:**
1. API tạo user `PENDING`, lưu `googleSubject`, `passwordHash = null`
2. API tạo session và redirect `http://localhost:5173/pending`
3. Use case kết thúc; chờ UC-04

### 3.2 Alternative Flow B: Email đã đăng ký bằng mật khẩu
**Condition:** Email Google trùng user đã có `passwordHash` và chưa có `googleSubject`

**Steps:**
1. API gắn `googleSubject` vào user hiện có
2. API đăng nhập theo `role` hiện tại và redirect UI tương ứng
3. Rejoin kết thúc thành công

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Thiếu cấu hình Google
**Condition:** Client ID hoặc secret trống

**Steps:**
1. React không bắt đầu OAuth (API `GET /api/v1/auth/google-status` trả `configured = false`) — chi tiết endpoint TBD Basic Design; tối thiểu nút Google hiện lỗi
2. UI hiện `Đăng nhập Google chưa được cấu hình. Dùng email và mật khẩu.`
3. Người dùng ở lại `/login`

### 4.2 Exception B: Người dùng hủy consent
**Condition:** Google trả `access_denied`

**Steps:**
1. API redirect UI `/login?error=google_cancelled`
2. React hiện `Bạn đã hủy đăng nhập Google.`
3. Flow kết thúc trên `/login`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-03-01 | Google `sub` là khóa liên kết ổn định |
| BR-03-02 | User chỉ-Google không đăng nhập form mật khẩu cho đến khi đặt mật khẩu — đặt mật khẩu TBD phase sau |
| BR-03-03 | Facebook OAuth ngoài phạm vi |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-05 | Khi Google trả hồ sơ hợp lệ, hệ thống tạo hoặc liên kết user rồi tạo session giống UC-01 và đưa trình duyệt về origin React |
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
    participant Ui as ReactSpa
    participant Api as SpringApi
    participant Google as GoogleIdentity
    User->>Ui: Bam Dang nhap Google
    Ui->>Api: Redirect oauth2 authorization
    Api->>Google: Redirect OAuth
    Google-->>User: Consent
    Google->>Api: Callback code
    Api->>Google: Doi code lay profile
    Api-->>Ui: Redirect 5173 dashboard hoac pending
```
