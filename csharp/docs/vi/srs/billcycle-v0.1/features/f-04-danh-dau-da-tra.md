## F-04 Đánh dấu đã trả

### F-04.1 Description

**Feature Name:** Đánh dấu đã trả

**Priority:** High

**Brief Description:**
Chủ tài khoản ghi nhận đã trả một kỳ. Hệ thống lưu Payment và dời nextDueDate. Không chuyển tiền.

**User Story:**
**As a** Chủ tài khoản, **I want to** đánh dấu Internet đã trả **so that** lịch không còn báo quá hạn kỳ đó.

**Feature Scope:**
**In Scope:**
- Xác nhận số tiền và ngày trả
- Dời kỳ
- Chặn trả trùng

**Out of Scope:**
- Cổng thanh toán

**Related Use Cases:**
- UC-07

---

### F-04.2 Stimulus/Response Sequences

**Sequence 1: Trả Internet**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Nhấn Đã trả trên Internet kỳ 15/12 | Hộp xác nhận 250.000 ₫ |
| 2 | Xác nhận | Payment + nextDueDate 15/01/2027 |
| 3 | Dashboard | Internet biến mất khỏi cửa sổ hiện tại |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Trả lại cùng kỳ | Thông báo kỳ đã trả | trùng periodDueDate |
| 2 | VIEWER POST | 403 | sai quyền |

---

### F-04.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-04-01 | Ghi Payment và dời kỳ trong một transaction | High | Draft |
| FR-04-02 | Trả trùng kỳ bị từ chối | High | Draft |
| FR-04-03 | VIEWER không đánh dấu đã trả | High | Draft |

**FR-04-01: Ghi nhận trả**

**Description:**
Khi OWNER xác nhận đã trả bill ACTIVE, hệ thống insert Payment và cập nhật nextDueDate theo cycle trong ≤ 150 ms.

**Acceptance Criteria:**
- MONTHLY dueDay 15: 15/12 → 15/01 năm sau
- WEEKLY: +7 ngày
- YEARLY: +1 năm cùng dueDay và dueMonth
- Gửi hai lần cùng `periodDueDate` 15/12/2026 → một Payment, nextDueDate 15/01/2027

**Error Handling:**
- paidOn > today: `Ngày trả không được sau hôm nay.`

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| periodDueDate | date | Yes | = nextDueDate hiện tại |
| amount | decimal | Yes | VND > 0 |
| paidOn | date | Yes | ≤ today |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| payment.id | UUID | lần trả |
| nextDueDate | date | kỳ sau |

---

**User Interface Requirements:**

**Screens/Pages:**
- Dashboard, chi tiết bill

**Key UI Elements:**
- Nút Đã trả, hộp xác nhận

**UI Reference:** `docs/vi/mockups/dashboard.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02, F-03, F-06

**External Dependencies:**
- Không

---

**Assumptions:**
- Người dùng tự chuyển khoản bên ngoài rồi mới đánh dấu
