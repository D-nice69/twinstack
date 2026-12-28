## F-03 Lịch đến hạn

### F-03.1 Description

**Feature Name:** Lịch đến hạn

**Priority:** High

**Brief Description:**
Dashboard hiện bill ACTIVE đến hạn trong 7 hoặc 30 ngày, cộng nhóm quá hạn. Người xem được xem.

**User Story:**
**As a** Người xem, **I want to** thấy khoản đến hạn tuần này **so that** tôi nhắc Chủ tài khoản.

**Feature Scope:**
**In Scope:**
- Tab 7/30
- Nhóm quá hạn
- Ẩn nút Đã trả với VIEWER

**Out of Scope:**
- Lịch tháng dạng calendar grid — có thể làm sau, v0.1 dùng danh sách

**Related Use Cases:**
- UC-06

---

### F-03.2 Stimulus/Response Sequences

**Sequence 1: Tab 7 ngày**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Mở dashboard 19/12/2026 | today = 19/12 |
| 2 | Hệ thống lọc ACTIVE | Netflix 20/12 vào danh sách |
| 3 | VIEWER xem | Không có nút Đã trả |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | PENDING mở dashboard | Redirect `/pending` | chưa có vai |

---

### F-03.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-03-01 | Cửa sổ 7 ngày đúng | High | Draft |
| FR-03-02 | Cửa sổ 30 ngày đúng | High | Draft |
| FR-03-03 | VIEWER xem lịch không có Đã trả | High | Draft |
| FR-03-04 | PAUSED/CANCELLED không vào lịch | High | Draft |

**FR-03-01: Cửa sổ 7 ngày**

**Description:**
Khi user OWNER hoặc VIEWER mở tab 7 ngày, hệ thống trả bill ACTIVE có nextDueDate ≤ today+7, gồm cả nextDueDate < today.

**Acceptance Criteria:**
- Quá hạn nằm nhóm riêng phía trên
- ≤ 200 ms với 200 bill

**Error Handling:**
- DB lỗi: trang lỗi tiếng Việt

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| windowDays | int | No | 7 hoặc 30 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| dueItems | list | khoản đến hạn |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/dashboard`

**Key UI Elements:**
- Tab, nhóm Quá hạn, badge chữ

**UI Reference:** `docs/vi/mockups/dashboard.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02

**External Dependencies:**
- Không

---

**Assumptions:**
- Tính OVERDUE lúc đọc
