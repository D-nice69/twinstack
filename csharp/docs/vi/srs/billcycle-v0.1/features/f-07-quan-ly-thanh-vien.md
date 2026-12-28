## F-07 Quản lý thành viên

### F-07.1 Description

**Feature Name:** Quản lý thành viên

**Priority:** High

**Brief Description:**
Chủ tài khoản gán vai Người xem hoặc Chủ tài khoản, khóa user. Luôn giữ ít nhất một Chủ tài khoản.

**User Story:**
**As a** Chủ tài khoản, **I want to** gán người nhà thành Người xem **so that** họ thấy hạn đóng tiền mà không sửa hóa đơn.

**Feature Scope:**
**In Scope:**
- Danh sách user
- Gán vai
- Khóa/mở

**Out of Scope:**
- Mời email

**Related Use Cases:**
- UC-04

---

### F-07.2 Stimulus/Response Sequences

**Sequence 1: Gán Người xem**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Mở `/members` | Bảng user PENDING |
| 2 | Gán VIEWER | Lưu vai + audit |
| 3 | User refresh | Xem dashboard, không sửa bill |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Hạ owner cuối | `Phải còn ít nhất một Chủ tài khoản.` | còn 1 owner |
| 2 | VIEWER mở `/members` | 403 | sai quyền |

---

### F-07.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-07-01 | Gán vai hợp lệ | High | Draft |
| FR-07-02 | Giữ Chủ tài khoản cuối | High | Draft |
| FR-07-03 | Khóa/mở tài khoản | Medium | Draft |

**FR-07-01: Gán vai**

**Description:**
Khi OWNER lưu vai mới, hệ thống cập nhật role và audit. Request sau dùng quyền mới.

**Acceptance Criteria:**
- PENDING → VIEWER thì vào được `/reports`
- VIEWER không vào `/members`

**Error Handling:**
- user không tồn tại: 404

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| userId | UUID | Yes | tồn tại |
| role | enum | Yes | OWNER/VIEWER/PENDING |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| members | list | email, role, status |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/members`

**Key UI Elements:**
- Bảng, dropdown, Khóa

**UI Reference:** `docs/vi/mockups/members.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-01

**External Dependencies:**
- Không

---

**Assumptions:**
- Đăng ký mở
