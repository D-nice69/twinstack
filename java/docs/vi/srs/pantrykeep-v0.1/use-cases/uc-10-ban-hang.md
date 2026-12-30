# Use Case: Bán hàng tại shop

**Use Case ID:** UC-10  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Bán hàng tại shop

**Brief Description:**
Admin shop mở Kho shop, nhấn **Bán** trên một món, nhập số lượng. Hệ thống trừ tồn giống tiêu dùng, ghi `SELL`, và lưu giá vốn cùng giá bán đang có trên món tại thời điểm bán.

**Actor(s):**
- **Primary Actor:** Admin shop
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Admin shop đã đăng nhập
- Món thuộc `catalog = SHOP`, `deleted = false`, `quantity > 0`

**Postconditions:**
- `item.quantity` giảm đúng số bán, không âm
- Có movement `SELL` với `unitCostPrice` và `unitSellPrice` bằng giá món lúc bán
- Nếu tồn thấp hơn ngưỡng, món vào danh sách đi chợ shop

**Trigger:**
Admin shop nhấn **Bán** trên dòng món ở `/items`.

---

## 2. Main Success Scenario (Basic Flow)

1. Admin shop mở **Kho** (`/items`), thấy `Sữa tươi` còn 2 hộp, giá bán `12000`, giá vốn `9000`
2. Admin shop nhấn **Bán**, nhập số lượng `1`, nhấn **Lưu**
3. React `POST /api/v1/items/{id}/sell` với `{amount: 1}`
4. API trừ tồn còn 1 hộp, ghi `SELL` delta `-1`, `unitSellPrice = 12000`, `unitCostPrice = 9000`
5. React mở lại kho; vì 1 < ngưỡng 2, sữa hiện trên danh sách đi chợ
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Giá đang là 0
**Condition:** Món chưa điền giá, `sellPrice = 0`, `costPrice = 0`

**Steps:**
1. Bán vẫn thành công nếu số lượng hợp lệ
2. Movement lưu `unitSellPrice = 0`, `unitCostPrice = 0`
3. Báo cáo tháng cộng số lượng bán, doanh thu cộng 0

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Bán vượt tồn
**Condition:** Bán `3` khi còn `1`

**Steps:**
1. API không đổi tồn, trả 400
2. React hiện `Số lượng bán vượt tồn hiện tại (còn 1 hộp).`
3. Form giữ nguyên

### 4.2 Exception B: Thành viên shop hoặc vai hộ gọi API bán
**Condition:** Role khác `SHOP_ADMIN`

**Steps:**
1. API trả 403
2. Tồn không đổi

### 4.3 Exception C: Món hộ
**Condition:** `item.catalog = HOUSEHOLD`

**Steps:**
1. API trả 404 hoặc 403 — món hộ không bán
2. Không ghi `SELL`

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-10-01 | Chỉ `SHOP_ADMIN` bán hàng |
| BR-10-02 | Mọi món shop bán được; không có cờ “được bán” |
| BR-10-03 | Bán giống tiêu dùng: `0 < amount ≤ quantity` |
| BR-10-04 | Giá trên movement là giá món tại lúc bán, không đổi khi sửa giá sau này |
| BR-10-05 | Giá trống khi lưu món = 0 |
| BR-10-06 | Vai hộ không có nút Bán và không gọi được API bán |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-08-01 | Khi Admin shop lưu bán hợp lệ, hệ thống giảm quantity, ghi `SELL` và snapshot giá trong cùng transaction |
| FR-08-02 | Khi số bán > tồn, hệ thống từ chối và giữ nguyên tồn |
| FR-08-03 | Thành viên shop và mọi vai hộ không bán được |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| itemId | UUID | Yes | món shop còn tồn tại |
| amount | decimal | Yes | > 0 và ≤ quantity |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| item.quantity | decimal | Tồn sau bán |
| movement.unitSellPrice | int | Giá bán lúc giao dịch |
| movement.unitCostPrice | int | Giá vốn lúc giao dịch |

---

## 8. User Interface Requirements

**Screen/Page:** Kho shop (`/items`), form bán (dialog hoặc `/items/{id}/sell`)

**Key UI Elements:**
- Nút **Bán** trên mỗi dòng món shop khi Admin shop
- Ô số lượng bán
- Hiện giá bán hiện tại (chỉ đọc)

**UI Reference:** `docs/vi/mockups/shop/items.html`, `docs/vi/mockups/shop/sell.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-05 | includes | Món shop phải tồn tại |
| UC-08 | extends | Tồn thấp đưa vào đi chợ |
| UC-11 | follow-up | `SELL` vào báo cáo tháng shop |

---

## 10. Notes

```mermaid
sequenceDiagram
    participant Admin as AdminShop
    participant Ui as ReactSpa
    participant Api as SpringApi
    participant Db as SQLite
    Admin->>Ui: Ban 1 hop sua
    Ui->>Api: POST /api/v1/items/id/sell
    Api->>Db: BEGIN
    Api->>Db: quantity 2 -> 1
    Api->>Db: insert SELL -1 snapshot gia
    Api->>Db: COMMIT
    Api-->>Ui: JSON ton moi
    Ui-->>Admin: Kho shop + banner thanh cong
```
