## F-01 Xác thực và phân quyền

### F-01.1 Description

**Feature Name:** Xác thực và phân quyền

**Priority:** High

**Brief Description:**
BillCycle dùng ASP.NET Core Identity: đăng nhập email/mật khẩu hoặc Google. Seed `admin@local` vẫn qua form login. Vai: `PENDING`, `ACCOUNT_OWNER`, `VIEWER`.

**User Story:**
**As a** người học, **I want to** demo login admin và user chỉ xem **so that** người phỏng vấn thấy phân quyền rõ.

**Feature Scope:**
**In Scope:**
- Login, register, Google
- Cookie, antiforgery
- Chặn trang theo vai

**Out of Scope:**
- Facebook
- Reset mật khẩu email

**Related Use Cases:**
- UC-01, UC-02, UC-03

---

### F-01.2 Stimulus/Response Sequences

**Sequence 1: Login admin**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Mở `/login` | Form tiếng Việt |
| 2 | Gửi admin@local + mật khẩu seed | Cookie OWNER |
| 3 | Mở dashboard | Lịch đến hạn + nút Đã trả |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Sai mật khẩu | `Email hoặc mật khẩu không đúng.` | xác thực thất bại |
| 2 | VIEWER mở `/bills/new` | 403 | sai quyền |

---

### F-01.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-01-01 | Login email hợp lệ tạo cookie theo vai | High | Draft |
| FR-01-02 | Sai thông tin không tạo cookie | High | Draft |
| FR-01-03 | Đăng ký tạo PENDING | High | Draft |
| FR-01-04 | Email trùng bị từ chối | High | Draft |
| FR-01-05 | Google tạo/liên kết user | High | Draft |
| FR-01-06 | Thiếu Google config vẫn login email | Medium | Draft |
| FR-01-07 | PENDING chỉ vào `/pending` | High | Draft |
| FR-01-08 | POST thiếu antiforgery bị từ chối | High | Draft |

**FR-01-01: Login email**

**Description:**
Khi email/mật khẩu đúng và user ACTIVE, hệ thống tạo cookie HttpOnly và mở dashboard hoặc pending.

**Acceptance Criteria:**
- admin vào dashboard OWNER
- VIEWER không thấy nút Đã trả

**Error Handling:**
- DISABLED: `Tài khoản đã bị khóa. Liên hệ Chủ tài khoản.`

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| email | string | Yes | hợp lệ |
| password | string | Yes | 8–72 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| auth cookie | cookie | phiên |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/login`, `/register`, `/pending`

**Key UI Elements:**
- Nút Google

**UI Reference:** `docs/vi/mockups/login.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-07 gán vai sau đăng ký

**External Dependencies:**
- Google OAuth

---

**Assumptions:**
- Cùng mô hình auth với PantryKeep để so sánh hai stack khi phỏng vấn
