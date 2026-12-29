# Use Case: Tiêu dùng và điều chỉnh tồn

**Use Case ID:** UC-06  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Tiêu dùng và điều chỉnh tồn

**Brief Description:**
Chủ hộ ghi nhận dùng bớt, nhập thêm, kiểm kê, hoặc bỏ món hết hạn trên React. API cập nhật `quantity` và ghi `StockMovement` trong một transaction. React không tự trừ tồn.

**Actor(s):**
- **Primary Actor:** Chủ hộ (kho nhà), Admin shop (kho shop, trừ hao hụt shop ở UC-12)
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Chủ hộ đã đăng nhập
- Món còn tồn tại trong kho

**Postconditions:**
- `item.quantity` bằng giá trị mới, không âm
- Có movement mới với `createdBy` = Chủ hộ
- Nếu quantity ≤ ngưỡng, dòng đi chợ `OPEN` được tạo hoặc giữ

**Trigger:**
Chủ hộ nhấn **Điều chỉnh tồn** trên một dòng kho.

---

## 2. Main Success Scenario (Basic Flow)

1. Chủ hộ mở `/items/{id}/stock` của `Sữa tươi` đang còn 2 hộp
2. React hiện tồn hiện tại, đơn vị, các lựa chọn Tiêu dùng / Nhập thêm / Kiểm kê / Bỏ hết hạn
3. Chủ hộ chọn **Tiêu dùng**, nhập `1`, ghi chú `Pha cafe`, nhấn **Lưu**
4. React `POST /api/v1/items/{id}/stock` với `{type: CONSUME, amount: 1, reason: Pha cafe}`
5. API trừ tồn còn 1 hộp, ghi `CONSUME` delta `-1`
6. React mở lại kho; vì 1 ≤ ngưỡng 1, Sữa tươi xuất hiện trên danh sách đi chợ
7. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Nhập thêm
**Condition:** Chủ hộ chọn **Nhập thêm** số lượng `2`

**Steps:**
1. API cộng tồn, ghi `IN` delta `+2`
2. Nếu tồn > ngưỡng và dòng đi chợ đang `OPEN` do hệ thống tạo, hệ thống đóng dòng đó — `[Cần xác nhận]` khớp code Phase 3: xóa dòng OPEN khi tồn vượt ngưỡng
3. Use case kết thúc thành công

### 3.2 Alternative Flow B: Kiểm kê
**Condition:** Chủ hộ chọn **Kiểm kê**, nhập tồn thực tế `3`

**Steps:**
1. API tính delta = 3 − tồn cũ
2. API ghi `ADJUST` với delta đó
3. Use case kết thúc thành công

### 3.3 Alternative Flow C: Bỏ hết hạn
**Condition:** Món `EXPIRED`, Chủ hộ chọn **Bỏ hết hạn**

**Steps:**
1. React yêu cầu xác nhận (hộp thoại hoặc checkbox)
2. API đưa quantity về 0, ghi `DISCARD` với toàn bộ số lượng cũ
3. Món vẫn còn trong kho với tồn 0 để Chủ hộ xóa hoặc nhập lại sau

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Tiêu dùng vượt tồn
**Condition:** Tiêu dùng `3` khi còn `1`

**Steps:**
1. API không đổi tồn, trả 400
2. React hiện `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).`
3. Form giữ nguyên

### 4.2 Exception B: Thành viên gọi API điều chỉnh
**Condition:** `HOUSEHOLD_MEMBER` `POST /api/v1/items/{id}/stock`

**Steps:**
1. API trả 403
2. Tồn không đổi

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-06-01 | Chỉ Chủ hộ điều chỉnh tồn |
| BR-06-02 | `CONSUME` và `DISCARD` không làm quantity < 0 |
| BR-06-03 | Mọi thay đổi quantity ghi một movement |
| BR-06-04 | Thành viên không trừ tồn |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-03-01 | Khi Chủ hộ lưu tiêu dùng hợp lệ, hệ thống giảm quantity và ghi `CONSUME` trong cùng transaction |
| FR-03-02 | Khi số tiêu dùng > tồn, hệ thống từ chối và giữ nguyên tồn |
| FR-03-03 | Khi bỏ hết hạn được xác nhận, hệ thống ghi `DISCARD` và đưa quantity về 0 |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| itemId | UUID | Yes | món tồn tại |
| type | enum | Yes | `CONSUME`/`IN`/`ADJUST`/`DISCARD` |
| amount | decimal | Yes trừ DISCARD | > 0; CONSUME ≤ quantity |
| countedQuantity | decimal | Yes nếu ADJUST | ≥ 0 |
| reason | string | No | ≤ 200 ký tự |
| confirm | boolean | Yes nếu DISCARD | true |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| item.quantity | decimal | Tồn sau điều chỉnh |
| movement.id | UUID | Bản ghi lịch sử |

---

## 8. User Interface Requirements

**Screen/Page:** Điều chỉnh tồn (`/items/{id}/stock`)

**Key UI Elements:**
- Tồn hiện tại
- Radio loại điều chỉnh
- Ô số lượng / tồn kiểm kê
- Nút Lưu

**UI Reference:** `docs/vi/mockups/stock-adjust.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-05 | includes | Món phải tồn tại |
| UC-08 | extends | Tồn thấp đưa vào đi chợ |
| UC-09 | follow-up | DISCARD vào báo cáo hao hụt |

---

## 10. Notes

```mermaid
sequenceDiagram
    participant ChuHo as ChuHo
    participant Ui as ReactSpa
    participant Api as SpringApi
    participant Db as SQLite
    ChuHo->>Ui: Luu tieu dung 1 hop
    Ui->>Api: POST /api/v1/items/id/stock
    Api->>Db: BEGIN
    Api->>Db: quantity 2 -> 1
    Api->>Db: insert CONSUME -1
    Api->>Db: COMMIT
    Api-->>Ui: JSON ton moi
    Ui-->>ChuHo: Kho + banner thanh cong
```
