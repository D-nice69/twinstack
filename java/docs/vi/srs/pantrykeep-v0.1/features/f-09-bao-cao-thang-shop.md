## F-09 Báo cáo tháng shop

### F-09.1 Description

**Feature Name:** Báo cáo tháng shop

**Priority:** High

**Brief Description:**
Admin shop và Thành viên shop xem báo cáo tháng: mọi món shop còn trong kho, cộng món đã xóa có tiêu dùng / bán / hao hụt trong tháng. Mỗi dòng: tồn cuối tháng, bán ra, tự tiêu thụ, hao hụt, doanh thu, giá vốn hàng bán.

**User Story:**
**As a** Admin shop, **I want to** xem tháng 12 từng món còn bao nhiêu, bán bao nhiêu, nhà dùng bao nhiêu, hao bao nhiêu **so that** nhập hàng tháng sau cho đúng.

**Feature Scope:**
**In Scope:**
- Lọc tháng
- Đủ món theo BR-11-01 / BR-11-02
- Cột số lượng và tiền

**Out of Scope:**
- Xuất Excel
- Báo cáo hộ (F-06)

**Related Use Cases:**
- UC-11: Xem báo cáo tháng shop

---

### F-09.2 Stimulus/Response Sequences

**Sequence 1: Xem tháng hiện tại**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Admin shop mở `/reports` | React gọi `GET /api/v1/reports/shop-month` |
| 2 | API tổng hợp theo món shop | React vẽ bảng đủ cột |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Chủ hộ gọi shop-month | 403 | sai catalog |
| 2 | month không hợp lệ | Tháng hiện tại + cảnh báo | sai format |

---

### F-09.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-09-01 | Đủ món shop còn lại và món xóa có lịch sử trong tháng | High | Draft |
| FR-09-02 | Cột tồn cuối tháng, bán, tiêu thụ, hao hụt | High | Draft |
| FR-09-03 | Cột doanh thu và giá vốn hàng bán từ snapshot | High | Draft |
| FR-09-04 | SHOP_MEMBER xem được; vai hộ 403 | High | Draft |

**FR-09-01: Đủ dòng món**

**Description:**
Khi chọn `MM/YYYY` hợp lệ, hệ thống trả một dòng cho mỗi món shop `deleted = false`, và thêm món `deleted = true` nếu tháng đó có `CONSUME`, `SELL`, hoặc `DISCARD`.

**Acceptance Criteria:**
- Món không phát sinh vẫn hiện, cột phát sinh = 0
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
- `/reports` khi vai shop

**Key UI Elements:**
- Chọn tháng, bảng, dòng tổng

**UI Reference:** `docs/vi/mockups/shop/report.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-03, F-08, F-10: nguồn movement

**External Dependencies:**
- Không

---

**Assumptions:**
- Hao hụt shop = mọi `DISCARD` (hết hạn, hỏng, đổ)
