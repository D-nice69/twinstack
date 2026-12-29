## F-02 Quản lý món

### F-02.1 Description

**Feature Name:** Quản lý món

**Priority:** High

**Brief Description:**
Chủ hộ thêm, sửa, xóa món kho nhà; UI hộ không đổi. Admin shop làm tương tự trên kho shop và nhập giá vốn / giá bán (trống = 0). Thành viên từng nhóm chỉ xem kho của nhóm mình.

**User Story:**
**As a** Chủ hộ, **I want to** thêm sữa tươi vào tủ lạnh kèm hạn dùng **so that** cả nhà biết còn bao nhiêu và khi nào hết hạn.

**Feature Scope:**
**In Scope:**
- CRUD món phía Chủ hộ qua `/api/v1/items`
- Xem/lọc phía Thành viên
- Phân trang 50

**Out of Scope:**
- Barcode
- Ảnh món

**Related Use Cases:**
- UC-05: Quản lý món trong kho

---

### F-02.2 Stimulus/Response Sequences

**Sequence 1: Thêm món**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Chủ hộ mở `/items/new` | React hiện form trống, hạn mặc định để trống |
| 2 | Chủ hộ lưu Sữa tươi 2 hộp hạn 22/12/2026 | API validate, lưu item, ghi IN +2 |
| 3 | React mở `/items` | Dòng Sữa tươi hiện badge hạn |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | Để trống tên | `Tên món không được để trống.` | name blank |
| 2 | Thành viên POST API | HTTP 403 | sai quyền |

---

### F-02.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-02-01 | Chủ hộ tạo món hợp lệ | High | Draft |
| FR-02-02 | Thành viên xem kho chỉ đọc | High | Draft |
| FR-02-03 | Lọc theo vị trí và trạng thái hạn | High | Draft |
| FR-02-04 | Chủ hộ sửa và xóa món sau xác nhận | High | Draft |
| FR-02-05 | Admin shop lưu món kèm costPrice và sellPrice; trống = 0; giá âm bị từ chối | High | Draft |
| FR-02-06 | GET /items chỉ trả món đúng catalog của vai đang đăng nhập | High | Draft |

**FR-02-01: Tạo món**

**Description:**
Khi Chủ hộ gửi `POST /api/v1/items` hợp lệ, hệ thống lưu `Item` và nếu `quantity > 0` thì ghi `StockMovement` `IN`.

**Acceptance Criteria:**
- Món hiện trên `/items`
- Tên trùng trong cùng vị trí bị từ chối (409)
- Quantity âm bị từ chối

**Error Handling:**
- Field sai: lỗi dưới field trên React, không lưu

**FR-02-04: Xóa món**

**Description:**
Khi Chủ hộ xác nhận xóa, hệ thống xóa `Item` và dòng đi chợ gắn món; giữ `StockMovement` để báo cáo.

**Acceptance Criteria:**
- Món biến mất khỏi kho
- Báo cáo tháng vẫn thấy DISCARD cũ của món đó

**Error Handling:**
- Hủy hộp thoại: không xóa

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| name | string | Yes | 1–80 |
| quantity | decimal | Yes | ≥ 0 |
| expiryDate | date | No | ngày hợp lệ |
| costPrice | int | No | VND ≥ 0; trống = 0; chỉ form shop |
| sellPrice | int | No | VND ≥ 0; trống = 0; chỉ form shop |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| item list | list | món + expiryStatus |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/items`: danh sách kho
- `/items/new`, `/items/{id}/edit`: form món

**Key UI Elements:**
- Bảng, bộ lọc, nút Thêm món

**UI Reference:** `docs/vi/mockups/items.html`; shop: `docs/vi/mockups/shop/items.html`, `docs/vi/mockups/shop/item-form.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-01: phải đăng nhập
- F-04, F-05: đọc dữ liệu món

**External Dependencies:**
- Không

---

**Assumptions:**
- Người dùng tự nhập hạn từ bao bì
