# API Detail: PantryKeep

**Source Requirements:** SRS Section 6.2; [`api-list.md`](api-list.md)

JSON ngày: `YYYY-MM-DD`. Instant: ISO-8601. Enum: mã (`TU_LANH`), không nhãn tiếng Việt.

---

## 1. Detailed Endpoint Specifications

### 1.1 `GET /api/v1/dashboard`

**Summary:** Thẻ đếm và danh sách cảnh báo hạn.  
**Operation ID:** `getDashboard`  
**SRS Reference:** F-04, UC-07  
**Authentication:** Phase 6; đợt này không bắt

**200:**
```json
{
  "today": "2026-12-28",
  "soonCount": 1,
  "expiredCount": 0,
  "toBuyCount": 2,
  "alerts": [{ "id": "...", "name": "Sữa tươi", "location": "TU_LANH", "expiryDate": "2026-12-29", "expiryStatus": "SOON" }]
}
```

---

### 1.2 `GET /api/v1/items`

**Operation ID:** `listItems`  
**SRS Reference:** F-02, UC-05

**Query:** `location`, `expiry`, `page`, `size`

**200:** `{ "data": [ ItemResponse ], "pagination": { ... } }`

---

### 1.3 `POST /api/v1/items`

**Operation ID:** `createItem`  
**SRS Reference:** FR-02-01

**Body:**
```json
{
  "name": "Sữa tươi",
  "category": "DO_UONG",
  "location": "TU_LANH",
  "unit": "HOP",
  "quantity": 2,
  "reorderThreshold": 1,
  "expiryDate": "2026-12-30",
  "costPrice": 9000,
  "sellPrice": 12000,
  "note": null
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| name | string | Yes | 1–80 |
| category | enum | Yes | danh sách nhóm |
| location | enum | Yes | danh sách vị trí |
| unit | enum | Yes | danh sách đơn vị |
| quantity | number | Yes | ≥ 0, scale ≤ 3 |
| reorderThreshold | number | Yes | ≥ 0 |
| expiryDate | string | No | `YYYY-MM-DD` hoặc null |
| costPrice | int | No | VND ≥ 0; bỏ hoặc null = 0; hộ bỏ qua / lưu 0 |
| sellPrice | int | No | VND ≥ 0; bỏ hoặc null = 0 |
| note | string | No | ≤ 200 |

**201:** `ItemResponse`  
**400:** tên trống, số âm  
**409:** trùng tên cùng vị trí

---

### 1.4 `GET /api/v1/items/{id}`

**Operation ID:** `getItem`  
**404** nếu không có món

---

### 1.5 `POST /api/v1/items/{id}/stock`

**Operation ID:** `adjustStock`  
**SRS Reference:** F-03, UC-06

```json
{
  "type": "CONSUME",
  "amount": 1,
  "countedQuantity": null,
  "reason": "Pha cafe",
  "confirm": false
}
```

| type | amount | countedQuantity | confirm |
|------|--------|-----------------|---------|
| CONSUME / IN | bắt buộc > 0 | bỏ | bỏ |
| ADJUST | bỏ | bắt buộc ≥ 0 | bỏ |
| DISCARD hộ | bỏ (tồn về 0) | bỏ | phải `true`; món phải EXPIRED |
| DISCARD shop | bắt buộc > 0 và ≤ tồn | bỏ | phải `true`; không bắt buộc hết hạn |

**200:** `ItemResponse` tồn mới  
**400:** vượt tồn, chưa xác nhận DISCARD

---

### 1.6 `GET /api/v1/expiry`

**Operation ID:** `getExpiryAlerts`

```json
{ "soon": [ ItemResponse ], "expired": [ ItemResponse ] }
```

---

### 1.7 `GET /api/v1/shopping`

**Operation ID:** `listShopping`

Mỗi dòng: `id`, `itemId`, `itemName`, `unit`, `suggestedQty`, `quantity`, `reorderThreshold`, `status`, `purchasedAt`

---

### 1.8 `POST /api/v1/shopping/{id}/purchased`

**Body:** `{ "purchased": true }`  
**200:** dòng sau cập nhật

---

### 1.9 `POST /api/v1/shopping/{id}/receive`

**Body:** `{ "receivedQty": 2 }`  
**200:** `ItemResponse`  
**400:** chưa PURCHASED hoặc qty ≤ 0

---

### 1.10 `GET /api/v1/reports/waste`

**Query:** `month=12/2026` tùy chọn

```json
{
  "month": "12/2026",
  "monthInvalid": false,
  "total": 1,
  "lines": [{ "itemName": "Rau cải", "unit": "GOI", "discardCount": 1, "discardedQty": 1 }]
}
```

Tháng sai: `monthInvalid = true`, dùng tháng hiện tại.

---

### 1.11 `POST /api/v1/items/{id}/sell`

**Operation ID:** `sellItem`  
**SRS Reference:** F-08, UC-10  
**Authentication:** `SHOP_ADMIN`

**Body:** `{ "amount": 1 }`  
**200:** `ItemResponse` tồn mới; movement lưu `unitCostPrice`, `unitSellPrice`  
**400:** vượt tồn  
**403:** không phải Admin shop  
**404:** món không thuộc catalog shop

---

### 1.12 `GET /api/v1/reports/shop-month`

**Operation ID:** `getShopMonthReport`  
**SRS Reference:** F-09, UC-11  
**Authentication:** `SHOP_ADMIN` hoặc `SHOP_MEMBER`

**Query:** `month=12/2026` tùy chọn

```json
{
  "month": "12/2026",
  "monthInvalid": false,
  "lines": [{
    "itemName": "Sữa tươi",
    "unit": "HOP",
    "closingQty": 1,
    "soldQty": 3,
    "consumedQty": 1,
    "wastedQty": 2,
    "revenue": 36000,
    "cogs": 27000
  }],
  "totals": {
    "revenue": 36000,
    "cogs": 27000,
    "soldQty": 3,
    "consumedQty": 1,
    "wastedQty": 2
  }
}
```

---

## 2. Data Models

### 2.1 ItemResponse

```json
{
  "id": "uuid",
  "name": "Sữa tươi",
  "category": "DO_UONG",
  "location": "TU_LANH",
  "unit": "HOP",
  "quantity": 2,
  "reorderThreshold": 1,
  "expiryDate": "2026-12-30",
  "costPrice": 9000,
  "sellPrice": 12000,
  "catalog": "SHOP",
  "note": null,
  "expiryStatus": "SOON"
}
```

---

## 3. Error Handling

```json
{
  "code": "CONSUME_EXCEEDS_STOCK",
  "message": "Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).",
  "fieldErrors": {}
}
```

| code | HTTP | Description |
|------|------|-------------|
| `VALIDATION` | 400 | Field / quy tắc |
| `NOT_FOUND` | 404 | Không thấy món hoặc dòng |
| `CONFLICT` | 409 | Trùng tên + vị trí |
| `STORAGE` | 500 | SQLite |

Đợt này map `IllegalArgumentException`: message `Không tìm thấy món.` / `Không tìm thấy dòng đi chợ.` → 404; `Tên món đã tồn tại ở vị trí này.` → 409; còn lại 400.

---

## 4. Rate Limiting

Không áp dụng (app local, 1 hộ).

---

## 5. Webhooks

Không có.

---

## 6. Future Enhancements

- Auth + CSRF
- PUT/DELETE item, POST shopping thủ công
- OpenAPI
