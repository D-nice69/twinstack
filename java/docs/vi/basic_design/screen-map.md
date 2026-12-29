# Screen Map: PantryKeep

**Source Requirements:** SRS Section 6.1 (User Interfaces)

---

## 1. Design System Overview

Lấy từ mockup [`../mockups/styles.css`](../mockups/styles.css).

**Color Palette:**
- Primary: `#2f6f4e`
- Secondary / sidebar: `#1f3b2d`
- Accent cảnh báo: `#c9841a`
- Nguy hiểm: `#a33b32`
- Background: `#f4f1ea`
- Surface: `#fffdf8`
- Text: `#1f2a24`
- Muted: `#5d6b63`

**Typography:**
- Headings: `"Be Vietnam Pro", "Segoe UI", sans-serif`, h1 `1.6rem`
- Body: cùng họ font, `0.95rem` trong bảng
- Buttons: cùng họ font, padding `10px 14px`

**Spacing:**
- Base unit: 8px
- Card/panel padding 16px, radius 14px, sidebar 240px

---

## 2. Screen Map (Navigation Flow)

**Mermaid Flowchart:**

```mermaid
flowchart TD
    Login[Login] --> Dashboard[Dashboard]
    Login --> Register[Register]
    Login --> Pending[Pending]
    Dashboard --> Items[Kho]
    Dashboard --> Expiry[HanDung]
    Dashboard --> Shopping[DiCho]
    Dashboard --> Reports[BaoCao]
    Dashboard --> Members[ThanhVien]
    Items --> ItemNew[ThemMon]
    Items --> ItemEdit[SuaMon]
    Items --> Stock[DieuChinhTon]
    Items --> Sell[BanHang]
    Expiry --> Stock
```

**Detailed Navigation Map:**

```text
Entry: /login  (Phase 6; đợt này mở thẳng /dashboard)
    │
    ├─→ /dashboard
    │     ├─→ /items → /items/new | /items/{id}/edit | /items/{id}/stock
    │     ├─→ /expiry → /items/{id}/stock?type=DISCARD
    │     ├─→ /shopping
    │     ├─→ /reports
    │     └─→ /members
    ├─→ /register
    └─→ /pending
```

**Navigation Patterns:**
- **Primary Navigation:** Sidebar trái
- **Secondary Navigation:** nút Hủy / Về Kho
- **Modal/Overlay Screens:** xác nhận xóa món, xác nhận bỏ hết hạn, xác nhận nâng Chủ hộ
- **Deep Links:** mọi route trong bảng Screen Index mở trực tiếp được

**User Role-Based Navigation:**
- **Chưa đăng nhập (Phase 6):** `/login`, `/register`
- **PENDING:** `/pending`
- **HOUSEHOLD_MEMBER:** Dashboard, Kho (chỉ đọc), Hạn dùng, Đi chợ (tick, không nhập kho) — UI v0.2
- **HOUSEHOLD_OWNER:** mọi màn hộ sau đăng nhập — UI v0.2, không nút Bán, không giá
- **SHOP_MEMBER:** Dashboard shop, Kho shop (xem giá, chỉ đọc), Hạn dùng, Đi chợ (tick), Báo cáo tháng shop
- **SHOP_ADMIN:** mọi màn shop: giá, Bán, Hao hụt, nhập kho, thành viên shop
- **PENDING:** `/pending`

---

## 3. Quick Reference: Common UI Elements

**Card Component:**
```text
┌─────────────────────────────┐
│ Sắp hết hạn                 │
│ 1                           │
└─────────────────────────────┘
```

**Button:**
```text
┌──────────────┐
│ Thêm món     │
└──────────────┘
```

**Input Field:**
```text
┌──────────────────────────────┐
│ Tên món                      │
│ ┌──────────────────────────┐ │
│ │ Sữa tươi                 │ │
│ └──────────────────────────┘ │
└──────────────────────────────┘
```

**Table/List:**
```text
┌──────────┬──────────┬──────────┐
│ Món      │ Tồn      │ Hạn      │
├──────────┼──────────┼──────────┤
│ Sữa tươi │ 2 hộp    │ 22/12    │
└──────────┴──────────┴──────────┘
```

**Modal/Dialog:**
```text
        ┌─────────────────────┐
        │ Xóa món             │
        ├─────────────────────┤
        │ Xóa Sữa tươi?       │
        │ [Hủy] [Xóa]         │
        └─────────────────────┘
```

---

## 4. Screen Index

| Screen | Section (Detail Screen) | User Role | Purpose |
|--------|-------------------------|-----------|---------|
| Đăng nhập | 1 | Khách | UC-01, UC-03 — Phase 6 |
| Đăng ký | 2 | Khách | UC-02 — Phase 6 |
| Chờ gán vai | 3 | PENDING | F-01 — Phase 6 |
| Dashboard | 4 | Chủ hộ, Thành viên hộ, Admin shop, Thành viên shop | UC-07 |
| Kho | 5 | Cùng các vai kho | UC-05; shop thêm giá và nút Bán |
| Form món | 6 | Chủ hộ, Admin shop | UC-05; shop thêm giá |
| Điều chỉnh tồn | 7 | Chủ hộ, Admin shop | UC-06; shop Hao hụt từng phần |
| Hạn dùng | 8 | Các vai kho | UC-07 |
| Đi chợ | 9 | Các vai kho | UC-08 |
| Báo cáo | 10 | Chủ hộ: hao hụt hộ; Admin/Thành viên shop: báo cáo tháng | UC-09, UC-11 |
| Thành viên | 11 | Chủ hộ, Admin shop | UC-04 |
| Bán hàng | 12 | Admin shop | UC-10 |

---

## 5. Responsive Design Considerations

**Breakpoints:**
- Mobile: `< 860px` (khớp mockup)
- Tablet: `860px–1024px`
- Desktop: `> 1024px`

**Mobile Adaptations:**
- Sidebar thành lưới 2 cột
- Thẻ dashboard xếp 1 cột
- Bảng cuộn ngang, nút hành động không bị cắt

**Tablet Adaptations:**
- Giữ sidebar nếu đủ rộng; form 2 cột chuyển 1 cột dưới 860px

---

## 6. Common UI Patterns

**Buttons:**
- Primary: nền `#2f6f4e`, chữ trắng
- Secondary / ghost: viền `#d9d1c3`
- Danger: nền `#a33b32`

**Forms:**
- Input viền `#d9d1c3`, radius 10px
- Lỗi field: chữ đỏ dưới ô
- Submit: disable + `Đang lưu…`

**Tables/Lists:**
- Hàng kẻ dưới `#d9d1c3`
- Badge hạn kèm chữ

**Modals/Dialogs:**
- Overlay tối nhẹ
- Nút Hủy bên trái, hành động chính bên phải

---

## 7. Accessibility Considerations

**Keyboard Navigation:**
- Tab đi hết control; Enter gửi form
- Dialog bẫy focus

**Screen Reader Support:**
- Mỗi input có `<label>`
- Banner lỗi `role="alert"`

**Color Contrast:**
- Badge hạn luôn có chữ, không chỉ màu

---

## 8. Visual Resources

**Wireframe Files:**
- High-fidelity: [`../mockups/index.html`](../mockups/index.html)
- Mockup shop: [`../mockups/shop/dashboard.html`](../mockups/shop/dashboard.html)

**Prototype Links:**
- Mockup HTML tĩnh trong `docs/vi/mockups/` và `docs/vi/mockups/shop/`

---

## 9. Notes

**Visual Guidelines:**
- Giữ ví dụ thật: `Sữa tươi`, `2 hộp`
- Có empty / loading / error

**Future Enhancements:**
- Dark mode: không làm
- Phase 6: gắn login vào đầu flow
