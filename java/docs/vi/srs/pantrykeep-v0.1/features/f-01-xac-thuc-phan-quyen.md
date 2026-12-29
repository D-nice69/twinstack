## F-01 Xác thực và phân quyền

### F-01.1 Description

**Feature Name:** Xác thực và phân quyền

**Priority:** High

**Brief Description:**
PantryKeep bắt buộc đăng nhập bằng email/mật khẩu hoặc Google. UI React gọi API session. Seed admin dùng để demo vẫn qua màn login. Phân quyền theo `PENDING`, `HOUSEHOLD_OWNER`, `HOUSEHOLD_MEMBER`, `SHOP_ADMIN`, `SHOP_MEMBER`. Vai hộ vào UI hộ v0.2. Vai shop vào UI shop.

**User Story:**
**As a** người học, **I want to** đăng nhập `admin@local` trên React và tạo user demo **so that** tôi trình bày được auth, cookie khác cổng, và phân quyền khi phỏng vấn.

**Feature Scope:**
**In Scope:**
- Màn login/register React
- Google OAuth qua Spring, redirect về React
- Session cookie, CSRF, CORS, BCrypt
- Chặn API và route UI theo vai

**Out of Scope:**
- Facebook
- Reset mật khẩu qua email
- 2FA
- JWT

**Related Use Cases:**
- UC-01: Đăng nhập bằng email
- UC-02: Đăng ký tài khoản
- UC-03: Đăng nhập Google

---

### F-01.2 Stimulus/Response Sequences

**Sequence 1: Đăng nhập admin demo**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Người học mở `/login` trên 5173 | React hiện form tiếng Việt |
| 2 | Người học gửi `admin@local` + mật khẩu seed | API tạo session Chủ hộ |
| 3 | React chuyển `/dashboard` | Dashboard hiện cảnh báo hạn và tồn thấp |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Gửi sai mật khẩu | Hiện `Email hoặc mật khẩu không đúng.` | BCrypt không khớp |
| 2 | Mở `/items` khi chưa login | React chuyển `/login`; API trả 401 | Không có session |

---

### F-01.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-01-01 | Đăng nhập email hợp lệ tạo session và điều hướng theo vai | High | Draft |
| FR-01-02 | Sai thông tin đăng nhập không tạo session | High | Draft |
| FR-01-03 | Đăng ký mở tạo user PENDING | High | Draft |
| FR-01-04 | Email trùng bị từ chối | High | Draft |
| FR-01-05 | Google login tạo/liên kết user và tạo session | High | Draft |
| FR-01-06 | Thiếu cấu hình Google vẫn login được bằng email | Medium | Draft |
| FR-01-07 | PENDING chỉ vào `/pending` | High | Draft |
| FR-01-08 | Mọi request đổi dữ liệu yêu cầu CSRF token | High | Draft |
| FR-01-09 | API chỉ chấp nhận CORS từ `http://localhost:5173` kèm cookie | High | Draft |
| FR-01-10 | Sau login, vai shop vào UI shop; vai hộ vào UI hộ | High | Draft |
| FR-01-11 | Vai hộ gọi API shop (bán, báo cáo shop) bị 403; vai shop không đọc kho hộ | High | Draft |

**FR-01-01: Đăng nhập email**

**Description:**
Khi người dùng gửi email/mật khẩu đúng của tài khoản `ACTIVE` tới `POST /api/v1/auth/login`, hệ thống tạo session HttpOnly và React chuyển `/dashboard` hoặc `/pending` theo vai trong ≤ 200 ms phía API.

**Acceptance Criteria:**
- `admin@local` vào dashboard Chủ hộ
- `shop.admin@local` vào dashboard shop — `[Cần xác nhận]` mật khẩu seed
- User PENDING vào `/pending`
- Cookie session có `HttpOnly`
- React không lưu mật khẩu

**Error Handling:**
- Sai mật khẩu: thông báo chung, không tạo session
- Tài khoản DISABLED: `Tài khoản đã bị khóa. Liên hệ Chủ hộ.`

**FR-01-07: Chặn PENDING**

**Description:**
Khi user `PENDING` mở `/items` hoặc `/shopping`, React chuyển `/pending`; API kho trả 403.

**Acceptance Criteria:**
- Không lộ dữ liệu kho
- Màn pending giải thích chờ Chủ hộ gán vai

**Error Handling:**
- Session hết hạn: API 401, React chuyển `/login`

**FR-01-09: CORS + cookie**

**Description:**
Khi React tại origin được phép gọi API với `credentials: "include"`, trình duyệt gửi cookie session. Origin khác bị từ chối.

**Acceptance Criteria:**
- Preflight OPTIONS thành công cho 5173
- `fetch` từ origin khác không đọc được JSON kho

**Error Handling:**
- Sai CSRF: 403, UI hiện lỗi phiên, yêu cầu tải lại trang

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| email | string | Yes với form | email hợp lệ |
| password | string | Yes với form | 8–72 ký tự |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| session cookie | cookie | Phiên đăng nhập |
| role | enum | Vai hiện tại |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/login`: đăng nhập
- `/register`: đăng ký
- `/pending`: chờ gán vai

**Key UI Elements:**
- Nút Đăng nhập bằng Google
- Thông báo lỗi tiếng Việt

**UI Reference:** `docs/vi/mockups/login.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-07: sau đăng ký, Chủ hộ gán vai

**External Dependencies:**
- Google OAuth: cần client id/secret

---

**Assumptions:**
- Một hộ / một bản cài
- Reviewer chấp nhận seed admin local
- Hai cổng localhost cùng site nên cookie Lax dùng được
