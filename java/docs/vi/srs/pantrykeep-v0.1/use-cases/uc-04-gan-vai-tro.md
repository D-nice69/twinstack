# Use Case: Gán vai trò thành viên

**Use Case ID:** UC-04  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Gán vai trò thành viên

**Brief Description:**
Chủ hộ hoặc Admin shop mở danh sách tài khoản trên React, chọn user `PENDING` hoặc đổi vai trong nhóm mình. UI gọi API; hệ thống lưu vai mới để request sau áp dụng quyền.

**Actor(s):**
- **Primary Actor:** Chủ hộ hoặc Admin shop
- **Secondary Actor(s):** Tài khoản được gán vai

**Priority:** High

**Preconditions:**
- Chủ hộ đã đăng nhập
- Có ít nhất một user khác `admin@local` hoặc user `PENDING`

**Postconditions:**
- `user.role` được cập nhật
- `roleAssignedAt` và `roleAssignedBy` được ghi
- User được gán vào được màn đúng quyền ở request tiếp theo

**Trigger:**
Chủ hộ mở `/members` và nhấn **Gán vai**.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ hộ mở **Thành viên**
2. React `GET /api/v1/members` và liệt kê email, tên, vai hiện tại, trạng thái
3. Chủ hộ chọn `lan@example.com`, chọn vai **Thành viên hộ**, nhấn **Lưu vai**
4. React `PUT /api/v1/members/{id}/role`
5. API cập nhật `HOUSEHOLD_MEMBER`, ghi audit
6. React hiện `Đã gán vai Thành viên hộ cho lan@example.com.`
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Nâng lên Chủ hộ
**Condition:** Chủ hộ chọn vai `HOUSEHOLD_OWNER`

**Steps:**
1. React yêu cầu xác nhận `Người này sẽ thêm/xóa món và gán vai.`
2. Chủ hộ xác nhận
3. API lưu `HOUSEHOLD_OWNER`
4. Rejoin bước 6 Main Flow

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Thành viên mở /members
**Condition:** Session là `HOUSEHOLD_MEMBER` hoặc `PENDING`

**Steps:**
1. API trả 403
2. React hiện `Bạn không có quyền quản lý thành viên.`
3. Flow kết thúc

### 4.2 Exception B: Tự hạ quyền admin seed khi là Chủ hộ duy nhất
**Condition:** Chủ hộ duy nhất đổi chính mình sang `HOUSEHOLD_MEMBER` hoặc `PENDING`

**Steps:**
1. API từ chối, trả 400
2. React hiện `Phải còn ít nhất một Chủ hộ.`
3. Vai không đổi

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-04-01 | `HOUSEHOLD_OWNER` chỉ gán `HOUSEHOLD_OWNER`, `HOUSEHOLD_MEMBER`, hoặc trả về `PENDING` |
| BR-04-02 | Luôn còn ≥ 1 `HOUSEHOLD_OWNER` `ACTIVE` |
| BR-04-03 | Không gán vai cho chính `PENDING` nếu người thao tác không phải Chủ hộ hoặc Admin shop |
| BR-04-04 | Đăng ký mở; Chủ hộ hoặc Admin shop gán vai sau |
| BR-04-05 | `SHOP_ADMIN` chỉ gán `SHOP_ADMIN`, `SHOP_MEMBER`, hoặc trả về `PENDING` |
| BR-04-06 | Luôn còn ≥ 1 `SHOP_ADMIN` `ACTIVE` |
| BR-04-07 | Không gán chéo nhóm hộ và nhóm shop |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-07-01 | Khi Chủ hộ lưu vai hợp lệ cho một user, hệ thống cập nhật `role` và audit trong cùng transaction |
| FR-07-02 | Khi thao tác làm hộ không còn Chủ hộ, hệ thống từ chối và giữ vai cũ |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| userId | UUID | Yes | user tồn tại |
| role | enum | Yes | Trong nhóm người gán: vai hộ hoặc vai shop, hoặc `PENDING` |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| user.role | enum | Vai mới |
| roleAssignedAt | datetime | Thời điểm gán |

---

## 8. User Interface Requirements

**Screen/Page:** Thành viên (`/members`)

**Key UI Elements:**
- Bảng tài khoản
- Dropdown vai
- Nút Lưu vai
- Nút Khóa / Mở khóa — khóa = `DISABLED`

**UI Reference:** `docs/vi/mockups/members.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-02 | includes | Chỉ gán vai cho user đã đăng ký |
| UC-01 | includes | Chủ hộ phải đăng nhập |
| UC-07 | follow-up | Thành viên sau khi được gán xem được hạn dùng |

---

## 10. Notes

Khóa tài khoản nằm cùng màn Thành viên để demo phân quyền trên một chỗ.
