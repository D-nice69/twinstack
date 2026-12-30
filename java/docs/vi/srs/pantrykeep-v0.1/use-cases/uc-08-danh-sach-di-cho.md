# Use Case: Quản lý danh sách đi chợ

**Use Case ID:** UC-08  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Quản lý danh sách đi chợ

**Brief Description:**
API đưa món có tồn thấp hơn ngưỡng vào danh sách đi chợ của catalog. Người quản lý và thành viên nhóm xem trên React; cả hai được tick **Đã mua**. Chủ hộ nhập kho nhà; Admin shop nhập kho shop.

**Actor(s):**
- **Primary Actor:** Chủ hộ, Admin shop
- **Secondary Actor(s):** Thành viên hộ, Thành viên shop

**Priority:** High

**Preconditions:**
- Actor đã đăng nhập với vai dùng được kho hộ hoặc shop

**Postconditions:**
- Dòng được tick có `status = PURCHASED`
- Nếu Chủ hộ xác nhận nhập, tồn tăng và có movement `IN`

**Trigger:**
Actor mở `/shopping`, hoặc tồn một món vừa xuống ngưỡng sau UC-06.

---

## 2. Main Success Scenario (Basic Flow)

1. Actor mở **Đi chợ**
2. React `GET /api/v1/shopping` và hiện các dòng `OPEN`: Sữa tươi, đề xuất mua 1 hộp
3. Thành viên bấm **Đã mua** trên dòng Sữa tươi
4. React `POST /api/v1/shopping/{id}/purchased` với `{purchased: true}`; API lưu `PURCHASED`, `purchasedBy`, `purchasedAt`
5. Chủ hộ nhập số lượng thực nhận `2`, nhấn **Nhập kho**
6. React `POST /api/v1/shopping/{id}/receive`; API cộng tồn, ghi `IN`, đóng dòng
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Chủ hộ thêm tay
**Condition:** Chủ hộ thêm món chưa có trong kho, ví dụ `Hành lá`

**Steps:**
1. Chủ hộ nhập tên, số lượng đề xuất, đơn vị
2. React `POST /api/v1/shopping`; API tạo item tồn 0 rồi gắn dòng `OPEN` để sau nhập kho dùng UC-06
3. Rejoin danh sách

### 3.2 Alternative Flow B: Bỏ tick
**Condition:** Actor tick nhầm

**Steps:**
1. Actor bỏ tick khi dòng chưa được nhập kho
2. API đưa `status` về `OPEN`
3. Use case kết thúc

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Thành viên nhập kho
**Condition:** Thành viên gọi receive

**Steps:**
1. API trả 403
2. Tồn không đổi; dòng vẫn `PURCHASED`

### 4.2 Exception B: Số lượng nhập ≤ 0
**Condition:** Chủ hộ nhập 0 hoặc số âm

**Steps:**
1. API từ chối
2. React hiện `Số lượng nhập phải lớn hơn 0.`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-08-01 | Món `quantity < reorderThreshold` tự có dòng `OPEN` nếu chưa có; tồn bằng hoặc cao hơn ngưỡng thì đóng dòng OPEN |
| BR-08-02 | Thành viên được tick/bỏ tick; không nhập kho |
| BR-08-03 | `suggestedQty = max(reorderThreshold − quantity, đơn vị nhỏ nhất 1)` với đơn vị đếm; với g/ml dùng hiệu số ngưỡng |
| BR-08-04 | Tick đã mua không tự cộng tồn |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-05-01 | Khi tồn món thấp hơn ngưỡng, hệ thống bảo đảm có một dòng đi chợ `OPEN` cho món đó |
| FR-05-02 | Khi Thành viên hoặc Chủ hộ tick Đã mua, hệ thống lưu `PURCHASED` kèm người tick và thời điểm |
| FR-05-03 | Khi Chủ hộ xác nhận nhập kho với số lượng > 0, hệ thống tăng tồn và ghi `IN` |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| shoppingItemId | UUID | Yes | dòng tồn tại |
| purchased | boolean | Yes khi tick | true/false |
| receivedQty | decimal | Yes khi nhập kho | > 0 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| shopping.status | enum | `OPEN`/`PURCHASED` |
| item.quantity | decimal | Tồn sau nhập |

---

## 8. User Interface Requirements

**Screen/Page:** Đi chợ (`/shopping`)

**Key UI Elements:**
- Hai nhóm: Cần mua / Đã mua chờ nhập kho
- Nút Đã mua
- Form nhập kho (Chủ hộ)

**UI Reference:** `docs/vi/mockups/shopping.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | includes | Tồn thấp kích hoạt dòng đi chợ |
| UC-05 | includes | Dòng gắn với món trong kho |

---

## 10. Notes

Luồng demo: tiêu dùng sữa còn 1 hộp → hiện đi chợ → thành viên tick đã mua → chủ hộ nhập 2 hộp.
