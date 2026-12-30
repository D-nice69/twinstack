## F-05 Danh sách đi chợ

### F-05.1 Description

**Feature Name:** Danh sách đi chợ

**Priority:** High

**Brief Description:**
Món tồn thấp hơn ngưỡng tự vào danh sách đi chợ của catalog tương ứng. Thành viên và người quản lý nhóm tick đã mua. Chủ hộ nhập kho nhà; Admin shop nhập kho shop. UI hộ giữ như v0.2.

**User Story:**
**As a** Thành viên hộ, **I want to** tick sữa đã mua **so that** Chủ hộ biết việc đi chợ đã xong.

**Feature Scope:**
**In Scope:**
- Tự tạo dòng OPEN
- Tick/bỏ tick
- Nhập kho sau khi mua
- Thêm tay món mới

**Out of Scope:**
- Đặt hàng siêu thị

**Related Use Cases:**
- UC-08: Quản lý danh sách đi chợ

---

### F-05.2 Stimulus/Response Sequences

**Sequence 1: Tick đã mua rồi nhập kho**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Tồn sữa còn 0, ngưỡng 1 | API tạo dòng OPEN đề xuất 1 hộp |
| 2 | Thành viên tick Đã mua | status = PURCHASED |
| 3 | Chủ hộ nhập 2 hộp | quantity += 2, ghi IN |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Thành viên nhập kho | 403 | sai quyền |
| 2 | Nhập 0 | `Số lượng nhập phải lớn hơn 0.` | receivedQty ≤ 0 |

---

### F-05.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-05-01 | Tồn thấp hơn ngưỡng thì có dòng OPEN | High | Draft |
| FR-05-02 | Thành viên tick đã mua | High | Draft |
| FR-05-03 | Chủ hộ nhập kho sau khi mua | High | Draft |
| FR-05-04 | Chủ hộ thêm tay món đi chợ | Medium | Draft |

**FR-05-01: Tự sinh danh sách**

**Description:**
Sau mỗi lần tồn thay đổi, nếu `quantity < reorderThreshold` và chưa có dòng đang mở cho món đó, hệ thống tạo dòng OPEN với `suggestedQty`. Khi tồn bằng hoặc cao hơn ngưỡng, dòng OPEN của món đó bị đóng.

**Acceptance Criteria:**
- Không tạo trùng hai dòng OPEN cho cùng một món
- Món tồn 0 vẫn hiện nếu ngưỡng > 0
- Món tồn bằng ngưỡng không hiện trên danh sách đi chợ

**Error Handling:**
- Transaction tồn thất bại thì không tạo dòng đi chợ

**FR-05-02: Tick đã mua**

**Description:**
Khi Thành viên hoặc Chủ hộ tick Đã mua, hệ thống lưu người tick và thời điểm; tồn chưa đổi.

**Acceptance Criteria:**
- Dòng chuyển nhóm Đã mua
- Bỏ tick được khi chưa nhập kho

**Error Handling:**
- PENDING không vào `/shopping`

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| purchased | boolean | Yes | — |
| receivedQty | decimal | khi nhập | > 0 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| shopping list | list | OPEN và PURCHASED |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/shopping`

**Key UI Elements:**
- Nút Đã mua
- Form nhập kho

**UI Reference:** `docs/vi/mockups/shopping.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02, F-03

**External Dependencies:**
- Không

---

**Assumptions:**
- Tick đã mua là tín hiệu trong nhà, chưa phải hóa đơn mua hàng
