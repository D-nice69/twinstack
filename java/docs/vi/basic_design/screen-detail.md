# Screen Detail: PantryKeep

**Source Requirements:** SRS Section 6.1; Screen Map [`screen-map.md`](screen-map.md)

Layout chung sau đăng nhập:

```text
┌──────────┬─────────────────────────────────────┐
│ PantryKeep│ Hôm nay DD/MM/YYYY                 │
│ Dashboard│ Tiêu đề                    [Hành động]│
│ Kho      │ [banner]                            │
│ Hạn dùng │ nội dung                            │
│ Đi chợ   │                                     │
│ Báo cáo  │                                     │
└──────────┴─────────────────────────────────────┘
```

Loading: chữ `Đang tải…`. Lỗi API: banner đỏ. Mất kết nối: `Không kết nối được máy chủ. Kiểm tra API cổng 8080.`

---

## 1. Screen: Đăng nhập

**Purpose:** UC-01 / UC-03. **Phase 6.**  
**User Role:** Khách  
**SRS Reference:** F-01, UC-01

Wireframe: mockup `login.html`. Field email, mật khẩu. Thành công → `/dashboard` hoặc `/pending`.

---

## 2. Screen: Đăng ký

**Purpose:** UC-02. **Phase 6.**  
**SRS Reference:** F-01, UC-02

---

## 3. Screen: Chờ gán vai

**Purpose:** PENDING. **Phase 6.**  
**SRS Reference:** F-01

---

## 4. Screen: Dashboard

**Purpose:** Ba thẻ đếm và bảng cảnh báo hạn.  
**User Role:** Chủ hộ, Thành viên hộ, Admin shop, Thành viên shop  
**SRS Reference:** F-04, UC-07  
**Wireframe shop:** `shop/dashboard.html`, `shop/dashboard-member.html`

### 4.1 Visual Wireframe

```text
┌──────────┬──────────────────────────────────────────┐
│ Sidebar  │ Hôm nay 28/12/2026                       │
│          │ Xin chào, Chủ hộ            [Thêm món]   │
│          │ [Sắp hết hạn 1] [Đã hết hạn 0] [Đi chợ 2]│
│          │ Cảnh báo hạn                             │
│          │ Món | Vị trí | Hạn | Trạng thái          │
└──────────┴──────────────────────────────────────────┘
```

### 4.2 Layout Structure

| Component | Position | Width/Height | Description |
|-----------|----------|--------------|-------------|
| Sidebar | Trái | 240px | Menu |
| Topbar | Trên main | auto | Ngày + tiêu đề + Thêm món |
| Cards | Main | 3 cột | Đếm |
| Panel | Main | 100% | Bảng cảnh báo |

### 4.3 Component Details

**Thẻ đếm:** số lớn lấy từ `GET /api/v1/dashboard`.  
**Bảng cảnh báo:** hết hạn trước, rồi sắp hết hạn.

### 4.4 User Interactions

- Thêm món → `/items/new`
- Xem tất cả → `/expiry`

### 4.5 Field Validation

N/A — không có form.

Empty: `Không có món sắp hết hạn hay đã hết hạn.`

---

## 5. Screen: Kho

**Purpose:** Danh sách, lọc, vào điều chỉnh.  
**SRS Reference:** F-02, UC-05

### 5.1 Visual Wireframe

```text
│ Kho nhà                              [Thêm món] │
│ [Mọi vị trí] [Mọi hạn dùng] [Lọc]               │
│ Món | Vị trí | Tồn | Ngưỡng | Hạn | Điều chỉnh │
│ Shop: thêm Giá vốn | Giá bán | Bán (chỉ SHOP_ADMIN) │
```

### 5.4 User Interactions

- Lọc gọi lại `GET /api/v1/items?location=&expiry=`
- Điều chỉnh → `/items/{id}/stock`
- Empty: `Kho đang trống. Bấm Thêm món để bắt đầu.`

Sửa/Xóa: SRS có; đợt này chưa có API update/delete — không hiện nút.

Wireframe shop: `shop/items.html`, `shop/items-member.html`.

---

## 6. Screen: Form món

**Purpose:** Thêm món.  
**SRS Reference:** F-02

Form hộ 2 cột: tên, nhóm, vị trí, đơn vị, số lượng, ngưỡng, hạn `DD/MM/YYYY`, ghi chú. Form shop thêm giá vốn và giá bán (VND, trống = 0). Lưu → `POST /api/v1/items` → `/items`. Lỗi giữ nguyên chữ đã gõ.

| Field | Required | Validation |
|-------|----------|------------|
| name | Yes | 1–80 |
| quantity | Yes | ≥ 0, tối đa 3 số lẻ |
| expiry | No | ngày hợp lệ hoặc trống |
| costPrice | No (shop) | số nguyên VND ≥ 0; trống = 0 |
| sellPrice | No (shop) | số nguyên VND ≥ 0; trống = 0 |

---

## 7. Screen: Điều chỉnh tồn

**Purpose:** CONSUME / IN / ADJUST / DISCARD.  
**SRS Reference:** F-03, UC-06, F-10, UC-12

Hộ: giữ Bỏ hết hạn, tồn về 0, chỉ món EXPIRED. Shop: nhãn Hao hụt, nhập số lượng, món chưa hết hạn được. DISCARD cần xác nhận. Lưu → `POST /api/v1/items/{id}/stock`. Thành công về `/items`. Wireframe shop: `shop/stock-adjust.html`.

---

## 8. Screen: Hạn dùng

Hai bảng: sắp hết hạn, đã hết hạn. Nút đỏ Bỏ hết hạn → stock với `type=DISCARD`. Shop Admin: nút **Hao hụt**. Thành viên shop: không nút.  
**SRS Reference:** F-04  
**Wireframe shop:** `shop/expiry.html`, `shop/expiry-member.html`

---

## 9. Screen: Đi chợ

Nhóm Cần mua (nút Đã mua) và Đã mua chờ nhập (ô số + Nhập kho + Bỏ tick). Admin shop nhập kho; Thành viên shop chỉ tick.  
**SRS Reference:** F-05, UC-08  
**Wireframe shop:** `shop/shopping.html`, `shop/shopping-member.html`

---

## 10. Screen: Báo cáo

Hộ: ô tháng `MM/YYYY`, thẻ tổng lần bỏ, bảng món.  
**SRS Reference:** F-06, UC-09

Shop: ô tháng, bảng mọi món shop với tồn cuối tháng, bán ra, tự tiêu thụ, hao hụt, doanh thu, giá vốn hàng bán, dòng tổng.  
**SRS Reference:** F-09, UC-11  
**Wireframe shop:** `shop/report.html`

---

## 11. Screen: Thành viên

Bảng user, gán vai, khóa. Chủ hộ chỉ chọn vai hộ. Admin shop chỉ chọn vai shop. Cả hai thấy `PENDING`. Mockup hộ `members.html`. Mockup shop `shop/members.html`.

---

## 12. Screen: Bán hàng

**Purpose:** Admin shop trừ tồn khi bán.  
**SRS Reference:** F-08, UC-10  
**User Role:** `SHOP_ADMIN`

Wireframe: mockup `shop/sell.html`. Form: tên món, tồn hiện tại, giá bán hiện tại (chỉ đọc), số lượng bán. Lưu → `POST /api/v1/items/{id}/sell` `{amount}` → `/items`.

| Field | Required | Validation |
|-------|----------|------------|
| amount | Yes | > 0, ≤ tồn, tối đa 3 số lẻ |

Lỗi vượt tồn: `Số lượng bán vượt tồn hiện tại (còn 1 hộp).`
