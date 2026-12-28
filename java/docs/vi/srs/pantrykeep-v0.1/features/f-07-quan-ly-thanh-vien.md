## F-07 Quản lý thành viên hộ

### F-07.1 Description

**Feature Name:** Quản lý thành viên hộ

**Priority:** High

**Brief Description:**
Chủ hộ xem tài khoản đã đăng ký, gán vai Chủ hộ hoặc Thành viên, khóa tài khoản. Luôn giữ ít nhất một Chủ hộ.

**User Story:**
**As a** Chủ hộ, **I want to** gán Lan thành Thành viên **so that** Lan xem kho và tick đi chợ mà không sửa tồn.

**Feature Scope:**
**In Scope:**
- Danh sách user
- Gán vai
- Khóa/mở khóa

**Out of Scope:**
- Mời email
- Xóa cứng user seed

**Related Use Cases:**
- UC-04: Gán vai trò thành viên

---

### F-07.2 Stimulus/Response Sequences

**Sequence 1: Gán Thành viên**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Chủ hộ mở `/members` | Bảng user, gồm PENDING |
| 2 | Chọn Lan, vai Thành viên, Lưu | role = HOUSEHOLD_MEMBER, ghi audit |
| 3 | Lan refresh | Vào được dashboard chỉ đọc |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Chủ hộ duy nhất tự hạ vai | `Phải còn ít nhất một Chủ hộ.` | còn 1 owner |
| 2 | Thành viên mở `/members` | 403 | sai quyền |

---

### F-07.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-07-01 | Chủ hộ gán vai hợp lệ | High | Draft |
| FR-07-02 | Không để hộ mất Chủ hộ cuối | High | Draft |
| FR-07-03 | Chủ hộ khóa/mở tài khoản, trừ tự khóa chính mình khi là owner cuối | Medium | Draft |

**FR-07-01: Gán vai**

**Description:**
Khi Chủ hộ lưu vai mới cho một user, hệ thống cập nhật `role`, `roleAssignedAt`, `roleAssignedBy`. Request sau của user đó dùng quyền mới, không cần đăng nhập lại.

**Acceptance Criteria:**
- PENDING thành MEMBER thì vào được `/items` chỉ đọc
- Audit hiện trên dòng user

**Error Handling:**
- userId không tồn tại: 404 tiếng Việt

**FR-07-02: Giữ Chủ hộ cuối**

**Description:**
Khi thao tác làm số `HOUSEHOLD_OWNER` ACTIVE còn 0, hệ thống từ chối.

**Acceptance Criteria:**
- `admin@local` không bị hạ nếu là owner duy nhất
- Thông báo rõ nguyên nhân

**Error Handling:**
- Giữ vai cũ

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| userId | UUID | Yes | tồn tại |
| role | enum | Yes | OWNER/MEMBER/PENDING |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| members | list | email, role, status |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/members`

**Key UI Elements:**
- Bảng, dropdown vai, nút Khóa

**UI Reference:** `docs/vi/mockups/members.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-01: user phải đăng ký trước

**External Dependencies:**
- Không

---

**Assumptions:**
- Đăng ký mở; Chủ hộ chịu trách nhiệm gán vai
