# Use Case: Quản lý món trong kho

**Use Case ID:** UC-05  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Quản lý món trong kho

**Brief Description:**
Chủ hộ thêm, sửa, xóa món. Thành viên chỉ xem danh sách và lọc. Hệ thống lưu `Item` và ghi `StockMovement` loại `IN` khi tạo món với số lượng > 0.

**Actor(s):**
- **Primary Actor:** Chủ hộ
- **Secondary Actor(s):** Thành viên hộ (chỉ xem)

**Priority:** High

**Preconditions:**
- Actor đã đăng nhập với vai `HOUSEHOLD_OWNER` hoặc `HOUSEHOLD_MEMBER`

**Postconditions:**
- Kho phản ánh món mới/đã sửa/đã xóa
- Dashboard hạn dùng và danh sách đi chợ tính lại từ dữ liệu mới

**Trigger:**
Chủ hộ nhấn **Thêm món** hoặc mở **Kho**.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ hộ mở **Kho**
2. Hệ thống hiện bảng món, mới cập nhật trước, phân trang 50
3. Chủ hộ nhấn **Thêm món**, nhập `Sữa tươi`, `DO_UONG`, `TU_LANH`, `HOP`, số lượng `2`, ngưỡng `1`, hạn `22/12/2026`
4. Hệ thống validate, lưu item, ghi movement `IN` +2
5. Hệ thống mở lại danh sách kho với dòng Sữa tươi
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Thành viên xem kho
**Condition:** Actor là `HOUSEHOLD_MEMBER`

**Steps:**
1. Hệ thống hiện bảng kho và bộ lọc
2. Hệ thống ẩn nút Thêm / Sửa / Xóa
3. Use case kết thúc ở chế độ xem

### 3.2 Alternative Flow B: Sửa món
**Condition:** Chủ hộ nhấn **Sửa** trên một dòng

**Steps:**
1. Hệ thống mở form với dữ liệu hiện tại
2. Chủ hộ đổi hạn dùng hoặc ngưỡng, nhấn **Lưu**
3. Hệ thống cập nhật item; nếu số lượng không đổi thì không ghi movement
4. Rejoin danh sách kho

### 3.3 Alternative Flow C: Lọc kho
**Condition:** Actor chọn vị trí `TU_LANH` và trạng thái `SOON`

**Steps:**
1. Hệ thống trả các món tủ lạnh sắp hết hạn trong 3 ngày
2. Use case kết thúc trên danh sách đã lọc

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Tên rỗng hoặc số lượng âm
**Condition:** Validate form thất bại

**Steps:**
1. Hệ thống không lưu
2. Hệ thống hiện lỗi dưới field
3. Form giữ giá trị đã nhập

### 4.2 Exception B: Thành viên POST thêm món
**Condition:** Request ghi từ `HOUSEHOLD_MEMBER`

**Steps:**
1. Hệ thống trả 403
2. Hệ thống không đổi DB

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-05-01 | `quantity` ≥ 0; `reorderThreshold` ≥ 0 |
| BR-05-02 | Tên món unique trong cùng `location` sau khi trim và không phân biệt hoa thường — `[Cần xác nhận]` nếu cho trùng tên khác vị trí thì vẫn unique theo cặp `(name, location)` |
| BR-05-03 | Xóa món cần xác nhận; lịch sử `DISCARD`/`CONSUME` giữ để báo cáo |
| BR-05-04 | Thành viên không sửa món |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-02-01 | Khi Chủ hộ lưu form thêm món hợp lệ, hệ thống tạo `Item` và movement `IN` nếu số lượng > 0 |
| FR-02-02 | Khi Thành viên mở `/items`, hệ thống trả danh sách chỉ đọc |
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
| expiryDate | date | No | `DD/MM/YYYY` trên UI |
| note | string | No | ≤ 200 ký tự |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| item.id | UUID | Món vừa tạo |
| expiryStatus | enum | `NONE`/`FRESH`/`SOON`/`EXPIRED` |

---

## 8. User Interface Requirements

**Screen/Page:** Kho (`/items`), Form món (`/items/new`, `/items/{id}/edit`)

**Key UI Elements:**
- Bảng kho, bộ lọc vị trí/hạn
- Nút Thêm món (Chủ hộ)
- Form món

**UI Reference:** `docs/vi/mockups/items.html`, `docs/vi/mockups/item-form.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | follow-up | Điều chỉnh tồn trên món đã tạo |
| UC-07 | extends | Hạn dùng hiện trên dashboard |
| UC-08 | extends | Tồn ≤ ngưỡng đưa vào đi chợ |

---

## 10. Notes

Dữ liệu demo phỏng vấn: Sữa tươi 2 hộp hạn 22/12/2026; Trứng gà 10 cái kệ bếp; Gạo 5 kg kho ngưỡng 1 kg.
