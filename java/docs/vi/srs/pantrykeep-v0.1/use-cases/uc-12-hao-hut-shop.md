# Use Case: Ghi hao hụt shop

**Use Case ID:** UC-12  
**Version:** 1.0  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Ghi hao hụt shop

**Brief Description:**
Admin shop ghi hao hụt khi món hết hạn, hỏng, hoặc đổ. Nhập số lượng tùy ý, không bắt buộc đưa tồn về 0, áp dụng cả món chưa hết hạn. Hệ thống trừ tồn và ghi `DISCARD`. Trên UI shop thao tác và báo cáo dùng tên **Hao hụt**.

**Actor(s):**
- **Primary Actor:** Admin shop
- **Secondary Actor(s):** Không

**Priority:** High

**Preconditions:**
- Admin shop đã đăng nhập
- Món shop còn tồn > 0

**Postconditions:**
- quantity giảm đúng số hao hụt
- Có movement `DISCARD`
- Báo cáo tháng cộng cột hao hụt

**Trigger:**
Admin shop chọn **Hao hụt** từ Kho hoặc từ màn Hạn dùng.

---

## 2. Main Success Scenario (Basic Flow)

1. Admin shop mở điều chỉnh `Sữa tươi` còn 5 hộp
2. Chọn **Hao hụt**, nhập `2`, lý do `Đổ`, xác nhận, **Lưu**
3. React `POST /api/v1/items/{id}/stock` với `{type: DISCARD, amount: 2, reason: Đổ, confirm: true}`
4. API còn tồn 3 hộp, ghi `DISCARD` delta `-2`
5. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Hao hụt hết tồn
**Condition:** Admin shop nhập đúng số đang còn, hoặc xác nhận hao hụt toàn bộ

**Steps:**
1. Tồn về 0
2. Món vẫn còn trong kho shop để nhập lại sau

### 3.2 Alternative Flow B: Từ màn Hạn dùng
**Condition:** Món `EXPIRED`

**Steps:**
1. Nút **Hao hụt** mở form với số lượng mặc định = tồn hiện tại
2. Admin shop sửa số nếu chỉ bỏ một phần
3. Rejoin bước 3 Main Flow

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: Vượt tồn
**Condition:** Hao hụt `6` khi còn `5`

**Steps:**
1. API trả 400 `Số lượng hao hụt vượt tồn hiện tại (còn 5 hộp).`
2. Tồn không đổi

### 4.2 Exception B: Chưa xác nhận
**Condition:** `confirm` không phải true

**Steps:**
1. API trả 400 `Hãy tích ô xác nhận trước khi ghi hao hụt.`

### 4.3 Exception C: Vai hộ dùng API hao hụt shop
**Condition:** Chủ hộ gửi `DISCARD` kèm `amount` trên món hộ

**Steps:**
1. Món hộ vẫn theo UC-06: chỉ bỏ hết hạn, đưa tồn về 0, không nhận số lượng hao hụt từng phần

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-12-01 | Chỉ Admin shop ghi hao hụt shop |
| BR-12-02 | Hao hụt gồm hết hạn, hỏng, đổ; UI gọi chung là Hao hụt |
| BR-12-03 | `0 < amount ≤ quantity`; không bắt buộc hết hạn |
| BR-12-04 | Nội bộ vẫn `movement.type = DISCARD` |
| BR-12-05 | Phải xác nhận trên UI |
| BR-12-06 | Luồng hộ giữ **Bỏ hết hạn** như v0.2 |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-10-01 | Khi Admin shop lưu hao hụt hợp lệ, hệ thống giảm quantity và ghi `DISCARD` |
| FR-10-02 | Hao hụt vượt tồn bị từ chối |
| FR-10-03 | Hao hụt áp dụng món chưa hết hạn |
| FR-10-04 | UI shop hiện nhãn Hao hụt; UI hộ giữ Bỏ hết hạn |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| itemId | UUID | Yes | món shop |
| type | enum | Yes | `DISCARD` |
| amount | decimal | Yes | > 0 và ≤ quantity |
| reason | string | No | ≤ 200; ví dụ `Hết hạn`, `Đổ`, `Hỏng` |
| confirm | boolean | Yes | true |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| item.quantity | decimal | Tồn sau hao hụt |

---

## 8. User Interface Requirements

**Screen/Page:** Điều chỉnh tồn shop, Hạn dùng shop

**Key UI Elements:**
- Lựa chọn **Hao hụt**
- Ô số lượng
- Ô xác nhận
- Nút Lưu

**UI Reference:** `docs/vi/mockups/shop/stock-adjust.html`, `docs/vi/mockups/shop/expiry.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-06 | includes | Hao hụt là một loại điều chỉnh tồn shop |
| UC-11 | follow-up | `DISCARD` vào cột hao hụt báo cáo tháng |
| UC-09 | — | Báo cáo hộ không đổi |

---

## 10. Notes

Chủ hộ vẫn dùng UC-06 Alternative Flow C: chỉ món hết hạn, tồn về 0.
