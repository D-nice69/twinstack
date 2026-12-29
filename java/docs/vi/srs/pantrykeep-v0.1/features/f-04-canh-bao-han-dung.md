## F-04 Cảnh báo hạn dùng

### F-04.1 Description

**Feature Name:** Cảnh báo hạn dùng

**Priority:** High

**Brief Description:**
Dashboard và màn Hạn dùng liệt kê món sắp hết hạn trong 3 ngày và món đã hết hạn, theo lịch Việt Nam, trong catalog của vai đang đăng nhập. Server tính trạng thái lúc đọc; React chỉ hiện badge. Nút hộ vẫn **Bỏ hết hạn**. Nút shop là **Hao hụt** (F-10).

**User Story:**
**As a** Thành viên hộ, **I want to** thấy sữa hết hạn ngày kia **so that** nhà dùng trước khi bỏ.

**Feature Scope:**
**In Scope:**
- Tính FRESH/SOON/EXPIRED/NONE lúc đọc phía API
- Empty state

**Out of Scope:**
- Push notification
- Job nền
- Tính hạn trên trình duyệt

**Related Use Cases:**
- UC-07: Xem cảnh báo hạn dùng

---

### F-04.2 Stimulus/Response Sequences

**Sequence 1: Mở dashboard**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Thành viên mở `/dashboard` ngày 19/12/2026 | API lấy today = 19/12/2026 |
| 2 | API quét món quantity > 0 có hạn | Sữa hạn 22/12 vào Sắp hết hạn |
| 3 | React vẽ bảng | Badge chữ + vị trí + tồn |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | PENDING mở dashboard | React chuyển `/pending` | chưa có vai |

---

### F-04.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-04-01 | Dashboard hiện đúng SOON và EXPIRED | High | Draft |
| FR-04-02 | Empty state khi không có cảnh báo | Medium | Draft |
| FR-04-03 | Món không hạn hoặc tồn 0 không vào cảnh báo | High | Draft |

**FR-04-01: Tính cảnh báo**

**Description:**
Khi Chủ hộ hoặc Thành viên mở dashboard, API phân loại món theo `expiryDate` và ngày `Asia/Ho_Chi_Minh` trong ≤ 200 ms với ≤ 2.000 món.

**Acceptance Criteria:**
- Hạn = hôm nay → SOON
- Hạn = hôm nay + 3 → SOON
- Hạn = hôm nay + 4 → FRESH, không vào thẻ cảnh báo
- Hạn = hôm qua → EXPIRED

**Error Handling:**
- DB lỗi: API 500, React hiện trang/banner lỗi tiếng Việt, log WARN

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| today | date | Yes | hệ thống |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| soonItems | list | món SOON |
| expiredItems | list | món EXPIRED |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/dashboard`
- `/expiry`

**Key UI Elements:**
- Thẻ đếm, bảng, badge chữ

**UI Reference:** `docs/vi/mockups/dashboard.html`; shop: `docs/vi/mockups/shop/dashboard.html`, `docs/vi/mockups/shop/expiry.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-02: dữ liệu món
- F-03: Chủ hộ bỏ món hết hạn

**External Dependencies:**
- Không

---

**Assumptions:**
- JVM dùng `Asia/Ho_Chi_Minh` tường minh; đồng hồ trình duyệt không dùng để phân loại hạn
