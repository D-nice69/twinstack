# Use Case: Đăng nhập bằng email

**Use Case ID:** UC-01  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng nhập bằng email

**Brief Description:**
Người dùng nhập email và mật khẩu trên màn Đăng nhập của React. UI gọi API; hệ thống kiểm tra tài khoản `ACTIVE` rồi tạo session cookie và điều hướng đúng màn theo vai.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- React đang chạy tại `http://localhost:5173` và API tại `http://localhost:8080`
- Tài khoản đã tồn tại, `status = ACTIVE`
- Tài khoản có `passwordHash` (không phải tài khoản chỉ Google)

**Postconditions:**
- Session hợp lệ được tạo (cookie HttpOnly trên cổng 8080)
- `HOUSEHOLD_OWNER` hoặc `HOUSEHOLD_MEMBER` vào Dashboard hộ (UI v0.2)
- `SHOP_ADMIN` hoặc `SHOP_MEMBER` vào Dashboard shop (UI mới)
- `PENDING` vào màn Chờ gán vai

**Trigger:**
Người dùng mở `/login` trên UI và nhấn **Đăng nhập**.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng mở `http://localhost:5173/login`
2. React hiện form email, mật khẩu, nút **Đăng nhập**, nút **Đăng nhập bằng Google**, link **Đăng ký**
3. Người dùng nhập `admin@local` và mật khẩu seed, nhấn **Đăng nhập**
4. React lấy CSRF rồi `POST /api/v1/auth/login` với JSON `{email, password}`
5. API so khớp BCrypt, tạo session, ghi log INFO đăng nhập thành công, trả `{role, displayName}`
6. React chuyển Chủ hộ tới `/dashboard`
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Tài khoản PENDING
**Condition:** Đăng nhập đúng nhưng `role = PENDING`

**Steps:**
1. API tạo session và trả `role = PENDING`
2. React chuyển `/pending` với nội dung `Tài khoản đang chờ Chủ hộ gán vai.`
3. Use case kết thúc; người dùng không vào được kho

### 3.2 Alternative Flow B: Thành viên hộ
**Condition:** `role = HOUSEHOLD_MEMBER`

**Steps:**
1. API tạo session
2. React chuyển `/dashboard` với menu chỉ gồm Kho, Hạn dùng, Đi chợ
3. Use case kết thúc thành công

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Sai email hoặc mật khẩu
**Condition:** Không tìm thấy email hoặc BCrypt không khớp

**Steps:**
1. API không tạo session, trả 401, `code = AUTH_FAILED`
2. React hiện `Email hoặc mật khẩu không đúng.`
3. API ghi log WARN
4. Người dùng ở lại `/login`

### 4.2 Exception B: Tài khoản DISABLED
**Condition:** `status = DISABLED`

**Steps:**
1. API từ chối đăng nhập
2. React hiện `Tài khoản đã bị khóa. Liên hệ Chủ hộ.`
3. Flow kết thúc trên `/login`

### 4.3 Exception C: API không chạy
**Condition:** `fetch` tới cổng 8080 thất bại

**Steps:**
1. React hiện `Không kết nối được máy chủ. Kiểm tra API cổng 8080.`
2. Không tạo session

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-01-01 | Seed `admin@local` vẫn phải đăng nhập; không bỏ qua form |
| BR-01-02 | Email so khớp không phân biệt hoa thường |
| BR-01-03 | Sau 5 lần sai liên tiếp trong 15 phút, hệ thống tạm khóa form 15 phút cho email đó — `[Cần xác nhận]` nếu muốn bỏ rate limit |
| BR-01-04 | Session hết hạn sau 8 giờ không thao tác |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-01 | Khi UI gửi `POST /api/v1/auth/login` với email và mật khẩu hợp lệ của tài khoản `ACTIVE`, hệ thống tạo session và trả vai trong ≤ 200 ms; React chuyển trang theo `role` |
| FR-01-02 | Khi email hoặc mật khẩu sai, hệ thống không tạo session; React giữ người dùng tại `/login` và hiện thông báo chung, không nói field nào sai |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| email | string | Yes | trim, lowercase, 3–254 ký tự |
| password | string | Yes | 8–72 ký tự |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| session | cookie HttpOnly | Phiên đăng nhập |
| role | enum | Để React chọn `/dashboard` hoặc `/pending` |

---

## 8. User Interface Requirements

**Screen/Page:** Đăng nhập (`/login` trên cổng 5173)

**Key UI Elements:**
- Ô Email, ô Mật khẩu
- Nút Đăng nhập
- Nút Đăng nhập bằng Google
- Link Đăng ký

**UI Reference:** `docs/vi/mockups/login.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-02 | related | Người chưa có tài khoản đi từ login sang đăng ký |
| UC-03 | alternative | Cùng màn login, chọn Google |
| UC-04 | follow-up | PENDING chờ Chủ hộ gán vai |

---

## 10. Notes

**Sequence Diagram:**

```mermaid
sequenceDiagram
    participant User as NguoiDung
    participant Ui as ReactSpa
    participant Api as SpringApi
    participant Db as SQLite
    User->>Ui: Nhap email password
    Ui->>Api: POST /api/v1/auth/login
    Api->>Db: Tim user theo email
    Db-->>Api: passwordHash role status
    Api-->>Ui: Set cookie + JSON role
    Ui-->>User: Chuyen /dashboard
```
