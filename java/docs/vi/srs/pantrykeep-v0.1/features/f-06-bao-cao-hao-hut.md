## F-06 Báo cáo hao hụt

### F-06.1 Description

**Feature Name:** Báo cáo hao hụt

**Priority:** Medium

**Brief Description:**
Chủ hộ xem tổng hợp món nhà đã bỏ vì hết hạn theo tháng. UI và rule giữ như v0.2. Báo cáo tháng shop nằm ở F-09.

**User Story:**
**As a** Chủ hộ, **I want to** xem tháng này đã bỏ những món nào **so that** lần sau mua ít hơn.

**Feature Scope:**
**In Scope:**
- Lọc tháng
- Nhóm theo món
- Empty state

**Out of Scope:**
- Xuất Excel
- Biểu đồ nâng cao

**Related Use Cases:**
- UC-09: Xem báo cáo hao hụt

---

### F-06.2 Stimulus/Response Sequences

**Sequence 1: Xem tháng hiện tại**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Chủ hộ mở `/reports` | React gọi API, mặc định tháng hiện tại |
| 2 | API query DISCARD trong tháng | React vẽ bảng món + tổng lần bỏ |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Thành viên mở `/reports` | 403 | sai quyền |
| 2 | month không hợp lệ | Dùng tháng hiện tại + cảnh báo | sai format |

---

### F-06.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-06-01 | Tổng hợp DISCARD theo tháng | Medium | Draft |
| FR-06-02 | Empty state khi không có hao hụt | Medium | Draft |

**FR-06-01: Tổng hợp tháng**

**Description:**
Khi Chủ hộ chọn `MM/YYYY` hợp lệ, hệ thống trả mỗi món: số lần DISCARD, tổng số lượng bỏ, đơn vị.

**Acceptance Criteria:**
- CONSUME không vào báo cáo
- Ranh giới tháng theo `Asia/Ho_Chi_Minh`

**Error Handling:**
- Không có quyền: 403

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| month | string | No | MM/YYYY |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| report rows | list | tổng hợp theo món |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/reports`

**Key UI Elements:**
- Chọn tháng, bảng, tổng

**UI Reference:** `docs/vi/mockups/report.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-03: nguồn DISCARD

**External Dependencies:**
- Không

---

**Assumptions:**
- Hao hụt = bỏ vì hết hạn, chưa gồm làm đổ/hỏng khác; lý do khác ghi ở `reason` nhưng vẫn type DISCARD nếu Chủ hộ chọn Bỏ
