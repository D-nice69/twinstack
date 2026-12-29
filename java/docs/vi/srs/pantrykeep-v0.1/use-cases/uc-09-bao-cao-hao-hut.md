# Use Case: Xem báo cáo hao hụt hộ

**Use Case ID:** UC-09  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Xem báo cáo hao hụt

**Brief Description:**
Chủ hộ chọn tháng trên React. API tổng hợp các movement `DISCARD` của món `catalog = HOUSEHOLD` trong tháng đó theo món, kèm số lần và tổng số lượng bỏ. UI hộ giữ như v0.2. Báo cáo shop là UC-11.

**Actor(s):**
- **Primary Actor:** Chủ hộ
- **Secondary Actor(s):** Không

**Priority:** Medium

**Preconditions:**
- Chủ hộ đã đăng nhập

**Postconditions:**
- Báo cáo hiển thị; dữ liệu kho không đổi

**Trigger:**
Chủ hộ mở `/reports` và chọn tháng `12/2026`.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ hộ mở **Báo cáo**
2. React `GET /api/v1/reports/waste` mặc định tháng hiện tại
3. API liệt kê món đã bỏ, ví dụ `Sữa tươi — 1 lần — 1 hộp`
4. React hiện tổng số lần bỏ trong tháng
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Tháng không có hao hụt
**Condition:** Không có `DISCARD` trong tháng

**Steps:**
1. React hiện `Tháng 12/2026 không có món bỏ vì hết hạn.`
2. Use case kết thúc

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Thành viên mở báo cáo
**Condition:** `HOUSEHOLD_MEMBER` vào `/reports`

**Steps:**
1. API trả 403
2. React hiện `Chỉ Chủ hộ xem báo cáo hao hụt.`

### 4.2 Exception B: Tháng sai định dạng
**Condition:** Query `month=2026-13` hoặc `13/2026`

**Steps:**
1. API dùng tháng hiện tại và trả cờ `monthInvalid = true`
2. React hiện cảnh báo `Tháng không hợp lệ. Đang xem tháng hiện tại.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-09-01 | Chỉ tính `DISCARD`, không tính `CONSUME` |
| BR-09-02 | Tháng theo lịch `Asia/Ho_Chi_Minh` |
| BR-09-03 | Chỉ Chủ hộ xem báo cáo |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-06-01 | Khi Chủ hộ chọn tháng hợp lệ, hệ thống trả tổng hợp `DISCARD` theo món trong tháng đó |
| FR-06-02 | Khi tháng không có hao hụt, UI hiện empty state, tổng = 0 |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| month | string | No | `MM/YYYY`; mặc định tháng hiện tại |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| rows | list | tên món, số lần, tổng số lượng, đơn vị |
| totalDiscards | int | số movement DISCARD |

---

## 8. User Interface Requirements

**Screen/Page:** Báo cáo (`/reports`)

**Key UI Elements:**
- Chọn tháng
- Bảng hao hụt
- Tổng số lần bỏ

**UI Reference:** `docs/vi/mockups/report.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | includes | Báo cáo đọc movement DISCARD |

---

## 10. Notes

Báo cáo giúp demo aggregation khi phỏng vấn. React chỉ vẽ bảng; tổng hợp nằm ở API.
