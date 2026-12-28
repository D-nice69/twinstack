# Use Case: Đăng nhập bằng email

**Use Case ID:** UC-01  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Đăng nhập bằng email

**Brief Description:**
Người dùng nhập email và mật khẩu trên màn Đăng nhập. Hệ thống kiểm tra tài khoản `ACTIVE` rồi tạo session và chuyển đúng màn theo vai.

**Actor(s):**
- **Primary Actor:** Người chưa đăng nhập
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Ứng dụng đang chạy tại `http://localhost:8080`
- Tài khoản đã tồn tại, `status = ACTIVE`
- Tài khoản có `passwordHash` (không phải tài khoản chỉ Google)

**Postconditions:**
- Session hợp lệ được tạo
- `HOUSEHOLD_OWNER` hoặc `HOUSEHOLD_MEMBER` vào Dashboard
- `PENDING` vào màn Chờ gán vai

**Trigger:**
Người dùng mở `/login` và nhấn **Đăng nhập**.

---

## 2. Main Success Scenario (Basic Flow)

1. Người dùng mở `/login`
2. Hệ thống hiện form email, mật khẩu, nút **Đăng nhập**, nút **Đăng nhập bằng Google**, link **Đăng ký**
3. Người dùng nhập `admin@local` và mật khẩu seed, nhấn **Đăng nhập**
4. Hệ thống so khớp BCrypt, tạo session, ghi log INFO đăng nhập thành công
5. Hệ thống chuyển Chủ hộ tới `/dashboard`
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Tài khoản PENDING
**Condition:** Đăng nhập đúng nhưng `role = PENDING`

**Steps:**
1. Hệ thống tạo session
2. Hệ thống chuyển tới `/pending` với nội dung `Tài khoản đang chờ Chủ hộ gán vai.`
3. Use case kết thúc; người dùng không vào được kho

### 3.2 Alternative Flow B: Thành viên hộ
**Condition:** `role = HOUSEHOLD_MEMBER`

**Steps:**
1. Hệ thống tạo session
2. Hệ thống chuyển `/dashboard` với menu chỉ gồm Kho, Hạn dùng, Đi chợ
3. Use case kết thúc thành công

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Sai email hoặc mật khẩu
**Condition:** Không tìm thấy email hoặc BCrypt không khớp

**Steps:**
1. Hệ thống không tạo session
2. Hệ thống hiện `Email hoặc mật khẩu không đúng.`
3. Hệ thống ghi log WARN
4. Người dùng ở lại `/login`

### 4.2 Exception B: Tài khoản DISABLED
**Condition:** `status = DISABLED`

**Steps:**
1. Hệ thống từ chối đăng nhập
2. Hệ thống hiện `Tài khoản đã bị khóa. Liên hệ Chủ hộ.`
3. Flow kết thúc trên `/login`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-01-01 | Seed `admin@local` vẫn phải đăng nhập; không bỏ qua form |
| BR-01-02 | Email so khớp không phân biệt hoa thường |
| BR-01-03 | Sau 5 lần sai liên tiếp trong 15 phút, hệ thống tạm khóa form 15 phút cho email đó — `[Cần xác nhận]` nếu muốn bỏ rate limit ở v0.1 |
| BR-01-04 | Session hết hạn sau 8 giờ không thao tác |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-01-01 | Khi người dùng gửi form `/login` với email và mật khẩu hợp lệ của tài khoản `ACTIVE`, hệ thống tạo session và chuyển trang theo `role` trong ≤ 200 ms |
| FR-01-02 | Khi email hoặc mật khẩu sai, hệ thống giữ người dùng tại `/login` và hiện thông báo chung, không nói field nào sai |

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
| redirect | URL | `/dashboard` hoặc `/pending` |

---

## 8. User Interface Requirements

**Screen/Page:** Đăng nhập (`/login`)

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

**Sequence Diagram (Optional):**

```mermaid
sequenceDiagram
    participant User as NguoiDung
    participant App as PantryKeep
    participant Db as SQLite
    User->>App: POST /login email password
    App->>Db: Tim user theo email
    Db-->>App: passwordHash role status
    App-->>User: Set cookie + redirect dashboard
```
