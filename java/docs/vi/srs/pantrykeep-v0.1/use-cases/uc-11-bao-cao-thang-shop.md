# Use Case: Xem báo cáo tháng shop

**Use Case ID:** UC-11  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Xem báo cáo tháng shop

**Brief Description:**
Admin shop hoặc Thành viên shop chọn tháng. API trả mọi món shop đang còn trong kho, cộng món đã xóa có tiêu dùng, bán, hoặc hao hụt trong tháng đó. Mỗi dòng có tồn cuối tháng, bán ra, tự tiêu thụ, hao hụt, doanh thu, giá vốn hàng bán.

**Actor(s):**
- **Primary Actor:** Admin shop
- **Secondary Actor(s):** Thành viên shop

**Priority:** High

**Preconditions:**
- Actor đã đăng nhập với `SHOP_ADMIN` hoặc `SHOP_MEMBER`

**Postconditions:**
- Báo cáo hiển thị; dữ liệu kho không đổi

**Trigger:**
Actor mở `/reports` và chọn tháng `12/2026`.

---

## 2. Main Success Scenario (Basic Flow)

1. Admin shop mở **Báo cáo**
2. React `GET /api/v1/reports/shop-month?month=12/2026`
3. API trả từng món, ví dụ `Sữa tươi — tồn cuối 1 hộp — bán 3 — tiêu thụ 1 — hao hụt 2 — doanh thu 36000 — giá vốn hàng bán 27000`
4. React hiện bảng đủ mọi món shop còn trong kho, kể cả món không phát sinh (các cột phát sinh = 0)
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Món đã xóa còn lịch sử
**Condition:** `Sữa tươi` đã xóa nhưng tháng đó có `SELL` hoặc `CONSUME` hoặc `DISCARD`

**Steps:**
1. Dòng món vẫn hiện trên báo cáo tháng đó
2. Tồn cuối tháng = 0
3. Các cột bán / tiêu thụ / hao hụt lấy từ movement trong tháng

### 3.2 Alternative Flow B: Thành viên shop xem báo cáo
**Condition:** Actor là `SHOP_MEMBER`

**Steps:**
1. Cùng dữ liệu với Admin shop
2. Không có nút sửa số trên báo cáo

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Vai hộ mở báo cáo shop
**Condition:** `HOUSEHOLD_OWNER` hoặc `HOUSEHOLD_MEMBER` gọi `GET /api/v1/reports/shop-month`

**Steps:**
1. API trả 403
2. UI hộ vẫn dùng `/reports` theo UC-09

### 4.2 Exception B: Tháng sai định dạng
**Condition:** Query `month=13/2026`

**Steps:**
1. API dùng tháng hiện tại và trả `monthInvalid = true`
2. React hiện `Tháng không hợp lệ. Đang xem tháng hiện tại.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-11-01 | Báo cáo shop gồm mọi món `catalog = SHOP` và `deleted = false` |
| BR-11-02 | Món đã xóa vẫn vào báo cáo tháng nếu tháng đó có `CONSUME`, `SELL`, hoặc `DISCARD` |
| BR-11-03 | Tồn cuối tháng tính theo lịch `Asia/Ho_Chi_Minh` như mục 5.3 SRS |
| BR-11-04 | `ADJUST` và `IN` không vào cột bán / tiêu thụ / hao hụt; chúng ảnh hưởng tồn cuối tháng |
| BR-11-05 | Doanh thu và giá vốn hàng bán dùng giá snapshot trên từng `SELL` |
| BR-11-06 | Chủ hộ không xem báo cáo shop; Admin shop không xem RPT-03 hộ |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-09-01 | Khi chọn tháng hợp lệ, hệ thống trả đủ dòng món theo BR-11-01 và BR-11-02 |
| FR-09-02 | Mỗi dòng có tồn cuối tháng, bán ra, tự tiêu thụ, hao hụt |
| FR-09-03 | Mỗi dòng có doanh thu và giá vốn hàng bán từ giá lúc bán |
| FR-09-04 | Thành viên shop xem được báo cáo; vai hộ bị 403 |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| month | string | No | `MM/YYYY`; mặc định tháng hiện tại |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| rows | list | tên, đơn vị, tồn cuối, bán, tiêu thụ, hao hụt, doanh thu, giá vốn hàng bán |
| totals | object | tổng bán, tiêu thụ, hao hụt, doanh thu, giá vốn hàng bán |

---

## 8. User Interface Requirements

**Screen/Page:** Báo cáo shop (`/reports`)

**Key UI Elements:**
- Chọn tháng
- Bảng món với các cột số lượng và tiền
- Dòng tổng

**UI Reference:** `docs/vi/mockups/shop/report.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-10 | includes | Đọc `SELL` |
| UC-06 | includes | Đọc `CONSUME` shop |
| UC-12 | includes | Đọc `DISCARD` shop |
| UC-09 | — | Báo cáo hộ tách biệt |

---

## 10. Notes

React chỉ vẽ bảng; tổng hợp nằm ở API. Tiền hiện `vi-VN`, đơn vị VND.
