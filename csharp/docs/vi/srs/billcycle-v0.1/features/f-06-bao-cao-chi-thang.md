## F-06 Báo cáo chi tháng

### F-06.1 Description

**Feature Name:** Báo cáo chi tháng

**Priority:** High

**Brief Description:**
Chủ tài khoản và Người xem xem tổng đã trả trong tháng và các khoản còn nợ. Tiền hiển thị VND.

**User Story:**
**As a** Người xem, **I want to** xem tháng 12 đã chi bao nhiêu cho nhà, mạng, Netflix **so that** hộ nắm được chi định kỳ.

**Feature Scope:**
**In Scope:**
- Lọc tháng
- Tổng đã trả
- Danh sách còn nợ

**Out of Scope:**
- Xuất Excel
- Biểu đồ

**Related Use Cases:**
- UC-09

---

### F-06.2 Stimulus/Response Sequences

**Sequence 1: Xem 12/2026**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Mở `/reports` | Tháng hiện tại |
| 2 | Hệ thống cộng Payment | Tổng đã trả + bảng |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | PENDING mở reports | Redirect pending | chưa có vai |
| 2 | month sai | Tháng hiện tại + cảnh báo | format sai |

---

### F-06.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-06-01 | Tổng đã trả theo paidOn trong tháng | High | Draft |
| FR-06-02 | Liệt kê khoản còn nợ theo BR-09-02, tách "Quá hạn" và "Chưa đến hạn" | High | Draft |
| FR-06-03 | VIEWER xem được báo cáo | High | Draft |

**FR-06-01: Tổng đã trả**

**Description:**
Khi OWNER hoặc VIEWER chọn tháng hợp lệ, hệ thống cộng `Payment.amount` có `paidOn` thuộc tháng đó theo lịch Việt Nam.

**Acceptance Criteria:**
- Hiển thị `8.250.000 ₫` nếu đã trả nhà + internet
- ≤ 200 ms

**Error Handling:**
- Tháng trống: tổng 0 ₫, vẫn hiện còn nợ nếu có

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| month | string | No | MM/YYYY |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| paidTotal | decimal | tổng VND |
| unpaidItems | list | còn nợ |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/reports`

**Key UI Elements:**
- Chọn tháng, tổng, hai bảng

**UI Reference:** `docs/vi/mockups/report.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-04

**External Dependencies:**
- Không

---

**Assumptions:**
- Báo cáo theo ngày đã trả, không theo kỳ hạn
