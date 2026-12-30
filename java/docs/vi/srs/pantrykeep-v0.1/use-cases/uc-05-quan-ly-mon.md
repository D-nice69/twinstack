# Use Case: Quản lý món trong kho

**Use Case ID:** UC-05  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Quản lý món trong kho

**Brief Description:**
Chủ hộ thêm, sửa, xóa món kho nhà; form hộ không đổi. Admin shop thêm, sửa, xóa món kho shop, kèm giá vốn và giá bán (trống = 0). Thành viên từng nhóm chỉ xem kho của nhóm mình. API lưu `Item` và ghi `StockMovement` loại `IN` khi tạo món với số lượng > 0.

**Actor(s):**
- **Primary Actor:** Chủ hộ, Admin shop
- **Secondary Actor(s):** Thành viên hộ, Thành viên shop (chỉ xem)

**Priority:** High

**Preconditions:**
- Actor đã đăng nhập với vai dùng được kho: hộ hoặc shop

**Postconditions:**
- Kho phản ánh món mới/đã sửa/đã xóa
- Dashboard hạn dùng và danh sách đi chợ tính lại từ dữ liệu mới

**Trigger:**
Chủ hộ nhấn **Thêm món** hoặc mở **Kho**.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ hộ mở **Kho** (`/items`)
2. React `GET /api/v1/items` và hiện bảng món, mới cập nhật trước, phân trang 50
3. Chủ hộ nhấn **Thêm món**, nhập `Sữa tươi`, `DO_UONG`, `TU_LANH`, `HOP`, số lượng `2`, ngưỡng `1`, hạn `22/12/2026`
4. React `POST /api/v1/items`; API validate, lưu item, ghi movement `IN` +2
5. React mở lại `/items` với dòng Sữa tươi và banner thành công
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Thành viên xem kho
**Condition:** Actor là `HOUSEHOLD_MEMBER`

**Steps:**
1. React hiện bảng kho và bộ lọc
2. React ẩn nút Thêm / Sửa / Xóa; API vẫn 403 nếu gọi ghi
3. Use case kết thúc ở chế độ xem

### 3.2 Alternative Flow B: Sửa món
**Condition:** Chủ hộ nhấn **Sửa** trên một dòng

**Steps:**
1. React mở `/items/{id}/edit` với dữ liệu `GET /api/v1/items/{id}`
2. Chủ hộ đổi hạn dùng hoặc ngưỡng, nhấn **Lưu**
3. API `PUT` cập nhật item; nếu số lượng không đổi thì không ghi movement
4. Rejoin danh sách kho

### 3.3 Alternative Flow C: Lọc kho
**Condition:** Actor chọn vị trí `TU_LANH` và trạng thái `SOON`

**Steps:**
1. React gọi `GET /api/v1/items?location=TU_LANH&expiry=SOON`
2. API trả các món tủ lạnh sắp hết hạn trong 3 ngày
3. Use case kết thúc trên danh sách đã lọc

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Tên rỗng hoặc số lượng âm
**Condition:** Validate thất bại

**Steps:**
1. API không lưu, trả 400 kèm `fieldErrors`
2. React hiện lỗi dưới field
3. Form giữ giá trị đã nhập

### 4.2 Exception B: Thành viên gọi API thêm món
**Condition:** Request ghi từ `HOUSEHOLD_MEMBER`

**Steps:**
1. API trả 403
2. DB không đổi

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-05-01 | `quantity` ≥ 0; `reorderThreshold` ≥ 0 |
| BR-05-02 | Tên món unique trong cùng `location` sau khi trim và không phân biệt hoa thường — `[Cần xác nhận]` nếu cho trùng tên khác vị trí thì vẫn unique theo cặp `(name, location)` |
| BR-05-03 | Xóa món cần xác nhận trên UI; lịch sử `DISCARD`/`CONSUME` giữ để báo cáo |
| BR-05-04 | Thành viên không sửa món |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-02-01 | Khi Chủ hộ lưu form thêm món hợp lệ, hệ thống tạo `Item` và movement `IN` nếu số lượng > 0 |
| FR-02-02 | Khi Thành viên mở `/items`, UI gọi API và hiện danh sách chỉ đọc |
| FR-02-03 | Khi lọc `location` + trạng thái hạn, hệ thống trả đúng tập món trong ≤ 200 ms với ≤ 2.000 món |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| name | string | Yes | 1–80 ký tự |
| category | enum | Yes | thuộc danh sách nhóm |
| location | enum | Yes | thuộc danh sách vị trí |
| unit | enum | Yes | thuộc danh sách đơn vị |
| quantity | decimal | Yes | ≥ 0 |
| reorderThreshold | decimal | Yes | ≥ 0 |
| expiryDate | date | No | `DD/MM/YYYY` trên UI; JSON `YYYY-MM-DD` hoặc `DD/MM/YYYY` — TBD Basic Design, một format duy nhất |
| note | string | No | ≤ 200 ký tự |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| item.id | UUID | Món vừa tạo |
| expiryStatus | enum | `NONE`/`FRESH`/`SOON`/`EXPIRED` do server tính |

---

## 8. User Interface Requirements

**Screen/Page:** Kho (`/items`), Form món (`/items/new`, `/items/{id}/edit`)

**Key UI Elements:**
- Bảng kho, bộ lọc vị trí/hạn
- Nút Thêm món (Chủ hộ)
- Form món
- Hộp thoại xác nhận xóa

**UI Reference:** `docs/vi/mockups/items.html`, `docs/vi/mockups/item-form.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | follow-up | Điều chỉnh tồn trên món đã tạo |
| UC-07 | extends | Hạn dùng hiện trên dashboard |
| UC-08 | extends | Tồn thấp hơn ngưỡng đưa vào đi chợ |

---

## 10. Notes

Dữ liệu demo phỏng vấn: Sữa tươi 2 hộp hạn 22/12/2026; Trứng gà 10 cái kệ bếp; Gạo 5 kg kho ngưỡng 1 kg.
