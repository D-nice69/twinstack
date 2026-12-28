## F-05 Tạm dừng và hủy

### F-05.1 Description

**Feature Name:** Tạm dừng và hủy

**Priority:** High

**Brief Description:**
Chủ tài khoản tạm dừng hoặc hủy hóa đơn. PAUSED có thể tiếp tục. CANCELLED là trạng thái cuối v0.1. Payment cũ giữ lại.

**User Story:**
**As a** Chủ tài khoản, **I want to** tạm dừng Netflix **so that** lịch không nhắc khi nhà ngưng gói.

**Feature Scope:**
**In Scope:**
- Pause, resume, cancel
- Xác nhận

**Out of Scope:**
- Khôi phục bill đã hủy

**Related Use Cases:**
- UC-08

---

### F-05.2 Stimulus/Response Sequences

**Sequence 1: Tạm dừng Netflix**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Mở Netflix, Tạm dừng, xác nhận | status = PAUSED |
| 2 | Mở dashboard | Netflix không còn trên lịch |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Hủy hộp thoại | Status giữ nguyên | chưa xác nhận |
| 2 | VIEWER POST | 403 | sai quyền |

---

### F-05.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-05-01 | Pause đưa bill khỏi lịch | High | Draft |
| FR-05-02 | Resume đưa PAUSED về ACTIVE | High | Draft |
| FR-05-03 | Cancel đặt CANCELLED, giữ Payment | High | Draft |

**FR-05-01: Pause**

**Description:**
Khi OWNER xác nhận tạm dừng bill ACTIVE, hệ thống đặt PAUSED và ghi audit.

**Acceptance Criteria:**
- Lịch không còn bill đó
- Trang hóa đơn hiện nút Tiếp tục

**Error Handling:**
- Bill đã CANCELLED: không pause

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| action | enum | Yes | PAUSE/RESUME/CANCEL |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| status | enum | trạng thái mới |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/bills/{id}`

**Key UI Elements:**
- Tạm dừng, Tiếp tục, Hủy

**UI Reference:** `docs/vi/mockups/bills.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02, F-03

**External Dependencies:**
- Không

---

**Assumptions:**
- Hủy không xóa lịch sử chi
