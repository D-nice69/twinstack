## F-03 Tiêu dùng và điều chỉnh tồn

### F-03.1 Description

**Feature Name:** Tiêu dùng và điều chỉnh tồn

**Priority:** High

**Brief Description:**
Chủ hộ ghi tiêu dùng, nhập thêm, kiểm kê, bỏ hết hạn trên kho nhà — UI và rule v0.2. Admin shop ghi tiêu dùng, nhập thêm, kiểm kê trên kho shop; hao hụt shop mô tả ở F-10. Hệ thống không cho tồn âm.

**User Story:**
**As a** Chủ hộ, **I want to** trừ 1 hộp sữa khi pha cafe **so that** tồn kho khớp thực tế.

**Feature Scope:**
**In Scope:**
- CONSUME, IN, ADJUST, DISCARD
- Transaction quantity + movement

**Out of Scope:**
- Thành viên tự trừ tồn
- Bán hàng (F-08)
- Đổi Bỏ hết hạn của hộ thành hao hụt từng phần

**Related Use Cases:**
- UC-06: Tiêu dùng và điều chỉnh tồn

---

### F-03.2 Stimulus/Response Sequences

**Sequence 1: Tiêu dùng**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Chủ hộ mở điều chỉnh Sữa tươi còn 2 hộp | React hiện tồn hiện tại từ API |
| 2 | Chọn Tiêu dùng, nhập 1, Lưu | API quantity = 1, ghi CONSUME -1 |
| 3 | React mở kho | Nếu 1 < ngưỡng 2, món vào đi chợ |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Tiêu dùng 3 khi còn 1 | `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).` | vượt tồn |
| 2 | Thành viên POST | 403 | sai quyền |

---

### F-03.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-03-01 | Tiêu dùng hợp lệ giảm tồn và ghi CONSUME | High | Draft |
| FR-03-02 | Tiêu dùng vượt tồn bị từ chối | High | Draft |
| FR-03-03 | Bỏ hết hạn đưa tồn về 0 và ghi DISCARD | High | Draft |
| FR-03-04 | Kiểm kê ghi ADJUST theo chênh lệch | Medium | Draft |

**FR-03-01: Tiêu dùng**

**Description:**
Khi Chủ hộ lưu tiêu dùng với `0 < amount ≤ quantity`, hệ thống giảm quantity và ghi movement trong một transaction ≤ 150 ms.

**Acceptance Criteria:**
- Tồn mới = tồn cũ − amount
- Có movement `createdBy` là Chủ hộ

**Error Handling:**
- amount ≤ 0: `Số lượng phải lớn hơn 0.`

**FR-03-02: Chặn vượt tồn**

**Description:**
Khi amount > quantity, hệ thống không đổi DB.

**Acceptance Criteria:**
- Thông báo nêu tồn hiện tại và đơn vị
- Restart API vẫn thấy tồn cũ

**Error Handling:**
- Giữ form để sửa số

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| type | enum | Yes | CONSUME/IN/ADJUST/DISCARD |
| amount | decimal | tùy type | > 0 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| quantity | decimal | tồn sau lưu |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/items/{id}/stock`: điều chỉnh tồn

**Key UI Elements:**
- Radio loại, ô số lượng, nút Lưu

**UI Reference:** `docs/vi/mockups/stock-adjust.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02: món phải tồn tại
- F-05: tồn thấp mở dòng đi chợ
- F-06: DISCARD vào báo cáo

**External Dependencies:**
- Không

---

**Assumptions:**
- Hai tab cùng trừ: transaction SQLite tuần tự hóa ghi; React tải lại tồn sau mỗi lần lưu
