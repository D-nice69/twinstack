## F-10 Hao hụt shop

### F-10.1 Description

**Feature Name:** Hao hụt shop

**Priority:** High

**Brief Description:**
Admin shop ghi hao hụt số lượng tùy ý cho món hết hạn, hỏng, hoặc đổ. UI shop dùng tên **Hao hụt**. Nội bộ ghi `DISCARD`. Luồng hộ giữ **Bỏ hết hạn**.

**User Story:**
**As a** Admin shop, **I want to** ghi đổ 2 hộp sữa khi còn 5 **so that** tồn còn 3 và báo cáo tháng cộng hao hụt 2.

**Feature Scope:**
**In Scope:**
- Hao hụt từng phần
- Món chưa hết hạn
- Xác nhận UI

**Out of Scope:**
- Đổi luồng Bỏ hết hạn của hộ

**Related Use Cases:**
- UC-12: Ghi hao hụt shop

---

### F-10.2 Stimulus/Response Sequences

**Sequence 1: Đổ 2 hộp**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Admin shop mở điều chỉnh Sữa tươi còn 5 | React hiện loại Hao hụt |
| 2 | Nhập 2, lý do Đổ, xác nhận, Lưu | Tồn 3, ghi DISCARD -2 |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Hao hụt 6 khi còn 5 | `Số lượng hao hụt vượt tồn hiện tại (còn 5 hộp).` | vượt tồn |
| 2 | Chưa xác nhận | `Hãy tích ô xác nhận trước khi ghi hao hụt.` | confirm false |

---

### F-10.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-10-01 | Hao hụt hợp lệ giảm tồn và ghi DISCARD | High | Draft |
| FR-10-02 | Hao hụt vượt tồn bị từ chối | High | Draft |
| FR-10-03 | Cho phép món chưa hết hạn | High | Draft |
| FR-10-04 | UI shop dùng nhãn Hao hụt | Medium | Draft |

**FR-10-01: Ghi hao hụt**

**Description:**
Khi Admin shop lưu `DISCARD` với `0 < amount ≤ quantity` và `confirm = true` trên món shop, hệ thống giảm quantity và ghi movement.

**Acceptance Criteria:**
- Tồn mới = tồn cũ − amount
- Báo cáo tháng cộng amount vào cột hao hụt

**Error Handling:**
- Món hộ gửi amount DISCARD: từ chối; hộ vẫn bỏ hết hạn về 0

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| amount | decimal | Yes | > 0, ≤ quantity |
| confirm | boolean | Yes | true |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| quantity | decimal | tồn sau hao hụt |

---

**User Interface Requirements:**

**Screens/Pages:**
- Điều chỉnh tồn shop
- Hạn dùng shop: nút Hao hụt

**Key UI Elements:**
- Radio Hao hụt, ô số lượng, ô xác nhận

**UI Reference:** `docs/vi/mockups/shop/stock-adjust.html`, `docs/vi/mockups/shop/expiry.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-03: cùng API điều chỉnh tồn, khác rule theo catalog
- F-09: DISCARD vào báo cáo

**External Dependencies:**
- Không

---

**Assumptions:**
- Lý do tự do; báo cáo không tách hết hạn / hỏng / đổ ở v0.3
