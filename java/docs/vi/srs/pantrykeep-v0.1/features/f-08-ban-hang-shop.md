## F-08 Bán hàng shop

### F-08.1 Description

**Feature Name:** Bán hàng shop

**Priority:** High

**Brief Description:**
Admin shop bán mọi món trong kho shop. Số lượng trừ tồn giống tiêu dùng. Movement `SELL` lưu giá vốn và giá bán tại lúc bán. Thành viên shop và vai hộ không bán.

**User Story:**
**As a** Admin shop, **I want to** bán 1 hộp sữa từ màn Kho **so that** tồn giảm và báo cáo tháng có doanh thu đúng giá lúc bán.

**Feature Scope:**
**In Scope:**
- Nút **Bán** trên Kho shop
- Trừ tồn, chặn vượt tồn
- Snapshot `costPrice` / `sellPrice`

**Out of Scope:**
- Hóa đơn, khách hàng, giảm giá, thanh toán
- Bán trên kho hộ

**Related Use Cases:**
- UC-10: Bán hàng tại shop

---

### F-08.2 Stimulus/Response Sequences

**Sequence 1: Bán 1 hộp**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Admin shop mở Kho shop, Sữa tươi còn 2 hộp, giá bán 12000 | React hiện nút Bán |
| 2 | Nhập 1, Lưu | Tồn 1, ghi SELL, snapshot giá |
| 3 | React mở lại kho | Nếu tồn thấp hơn ngưỡng, món vào đi chợ shop |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Bán 3 khi còn 1 | `Số lượng bán vượt tồn hiện tại (còn 1 hộp).` | vượt tồn |
| 2 | Thành viên shop POST sell | 403 | sai quyền |

---

### F-08.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-08-01 | Bán hợp lệ giảm tồn, ghi SELL, lưu giá lúc bán | High | Draft |
| FR-08-02 | Bán vượt tồn bị từ chối | High | Draft |
| FR-08-03 | Chỉ SHOP_ADMIN bán; mọi món shop bán được | High | Draft |
| FR-08-04 | Giá trống lưu 0; bán giá 0 vẫn ghi số lượng | Medium | Draft |

**FR-08-01: Ghi bán**

**Description:**
Khi Admin shop gửi `POST /api/v1/items/{id}/sell` với `0 < amount ≤ quantity` trên món `SHOP`, hệ thống giảm quantity, ghi `SELL` với `unitCostPrice` và `unitSellPrice` bằng giá món lúc đó, trong một transaction ≤ 150 ms.

**Acceptance Criteria:**
- Tồn mới = tồn cũ − amount
- Đổi giá món sau đó không đổi movement cũ
- `createdBy` là Admin shop

**Error Handling:**
- amount ≤ 0: `Số lượng phải lớn hơn 0.`

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| amount | decimal | Yes | > 0, ≤ quantity |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| quantity | decimal | tồn sau bán |
| unitSellPrice | int | giá bán snapshot |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/items` kho shop: nút Bán
- Form bán: số lượng, giá bán hiện tại chỉ đọc

**Key UI Elements:**
- Nút Bán cạnh Điều chỉnh
- Thành viên shop không thấy nút Bán

**UI Reference:** `docs/vi/mockups/shop/items.html`, `docs/vi/mockups/shop/sell.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02: món shop có giá
- F-05: tồn thấp mở đi chợ
- F-09: SELL vào báo cáo tháng

**External Dependencies:**
- Không

---

**Assumptions:**
- Không in hóa đơn ở v0.3
