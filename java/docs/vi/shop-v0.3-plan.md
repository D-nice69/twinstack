# Plan code — PantryKeep v0.3 shop

**Trạng thái:** chờ duyệt. Chưa code.  
**Nguồn:** SRS v0.3-draft, Basic Design, mockup shop [`mockups/shop/`](mockups/shop/dashboard.html).  
**Phạm vi:** thư mục `java/` (API + React). Không đụng `csharp/`. Không xóa `java/data/pantry.db`.

## 1. Mục tiêu

Sau đăng nhập, vai hộ (`HOUSEHOLD_OWNER`, `HOUSEHOLD_MEMBER`) giữ UI và luồng kho nhà như hiện tại. Vai shop (`SHOP_ADMIN`, `SHOP_MEMBER`) vào UI shop: giá vốn / giá bán, nút Bán, Hao hụt từng phần, báo cáo tháng shop.

Một bản cài = một kho hộ + một kho shop, tách bằng `item.catalog`.

## 2. Quyết định khi code (theo recommend đã chốt)

| Chủ đề | Quyết định |
|--------|------------|
| Seed shop | `shop.admin@local` / `Shop@local1` — `[Cần xác nhận]` mật khẩu; không đổi mật khẩu seed hộ |
| Xóa món hộ | Giữ xóa bản ghi như v0.2 |
| Xóa món shop | `deleted = true`, ẩn khỏi kho, giữ movement |
| Console | Giữ luồng hộ v0.2; shop làm trên React + API |
| Route React | Cùng path `/dashboard`, `/items`, … UI đổi theo vai |
| Help / Tài khoản | Vai shop vẫn vào được, cùng màn hiện tại; nhãn Help cập nhật sau |
| Tầng code | Giữ `Controller → ItemStore`; không thêm thư mục `application/` đợt này |
| Schema | `ALTER TABLE` cột thiếu + `CREATE TABLE IF NOT EXISTS`; không DROP, không xóa file DB |
| Tests | `@TempDir` / file tạm; không đụng `data/pantry.db` |

## 3. Rủi ro

**Tier:** MEDIUM — schema SQLite dùng chung, phân quyền, movement, báo cáo.

Không đụng Payment / migration Laravel. Vẫn phải giữ dữ liệu hộ hiện có: món cũ nhận `catalog = HOUSEHOLD`, `costPrice = 0`, `sellPrice = 0`, `deleted = 0`.

## 4. Thứ tự implement (TDD)

Mỗi bước: viết test đỏ → code xanh → `mvn test`. UI React sau khi API của bước đó xanh; `pnpm build` rồi kiểm tra trình duyệt.

### Bước A — Schema + catalog

**File:** `PantryDatabase.java`, `Item.java`, `StockMovement.java`, `ItemStore.java`

Cột thêm nếu chưa có:

- `items`: `catalog`, `cost_price`, `sell_price`, `deleted`
- `stock_movements`: `catalog`, `unit_cost_price`, `unit_sell_price`

Món / movement cũ: `HOUSEHOLD`. List/get/expiry/shopping lọc catalog của actor và `deleted = 0`.

**Test:** mở DB cũ giả lập thiếu cột; món hộ vẫn đọc được; món shop không lọt list hộ.

### Bước B — Vai shop + seed + members

**File:** `UserRole.java`, `User.java`, `UserStore.java`, `UserDatabase.java`, `SeedAdmin.java`, `SecurityConfig.java`, `MemberController.java`, `messages.properties`

- `canUsePantry()` true cho bốn vai kho
- Seed `shop.admin@local` nếu chưa có
- `countActive` giữ ≥ 1 Chủ hộ và ≥ 1 Admin shop
- Chủ hộ chỉ gán vai hộ + thấy PENDING; Admin shop chỉ gán vai shop + thấy PENDING
- `SecurityConfig`: báo cáo hộ giữ `HOUSEHOLD_OWNER`; `GET /reports/shop-month` cho `SHOP_ADMIN` + `SHOP_MEMBER`; API ghi kho shop chỉ `SHOP_ADMIN`; `POST .../sell` chỉ `SHOP_ADMIN`; GET kho cho bốn vai, lọc catalog ở controller/store

**Test:** `ApiAuthTest`, `ApiMembersTest`, `UserStoreTest` — shop không đọc kho hộ; hộ không gọi sell; hạ Admin shop cuối bị từ chối.

### Bước C — Giá món shop

**File:** `ItemWriteRequest`, `ItemResponse`, `PantryApiController`, React form món

Hộ gửi giá: bỏ qua, lưu 0, không hiện trên UI hộ. Shop: trống = 0, số nguyên ≥ 0.

**Test:** tạo món shop giá trống = 0; giá âm 400; list hộ không có field giá trên UI (JSON có thể trả 0).

### Bước D — Bán hàng

**File:** `MovementType.SELL`, `ItemStore.sell`, `POST /api/v1/items/{id}/sell`

Giống CONSUME: `0 < amount ≤ quantity`. Snapshot `unitCostPrice` / `unitSellPrice`. Sửa giá sau không đổi movement cũ. Món hộ: 404/403.

**Test:** bán 1 còn 2 → tồn 1; bán vượt tồn 400; `SHOP_MEMBER` 403; đổi giá rồi báo cáo vẫn dùng snapshot.

### Bước E — Hao hụt shop

**File:** `StockAdjustRequest` nhận `amount` khi shop DISCARD; `ItemStore` rẽ nhánh theo catalog

Hộ: vẫn bỏ hết hạn, tồn về 0, chỉ `EXPIRED`.  
Shop: DISCARD + amount, không bắt buộc hết hạn, `confirm = true`.

**Test:** đổ 2 còn 5 → tồn 3; hộ gửi amount DISCARD vẫn rule cũ; shop chưa xác nhận 400.

### Bước F — Báo cáo tháng shop

**File:** `GET /api/v1/reports/shop-month`, domain tổng hợp RPT-04

Mọi món shop `deleted = false` + món xóa có CONSUME/SELL/DISCARD trong tháng. Cột: tồn cuối, bán, tiêu thụ, hao hụt, doanh thu, COGS. Tồn cuối món đã xóa = 0. Tháng theo `Asia/Ho_Chi_Minh`.

`GET /reports/waste` chỉ hộ, chỉ DISCARD hộ.

**Test:** món không phát sinh vẫn có dòng; món xóa có SELL vẫn hiện; `HOUSEHOLD_OWNER` gọi shop-month 403.

### Bước G — React UI shop

**File:** `auth.tsx` (Role + helper `isShopAdmin` / `isShopMember`), `App.tsx`, `AppLayout.tsx`, các page hiện có hoặc tách `shop/` nếu page hộ sẽ rối, `api.ts`, `types.ts`, `locales/vi.json`, `messages.properties`

- `RequireOwner` đổi thành guard theo quyền từng route: reports/members cho Chủ hộ **hoặc** Admin shop; shop member vào reports, không vào members
- `/items/:id/sell` chỉ Admin shop
- Nav Báo cáo: Chủ hộ, Admin shop, Thành viên shop
- i18n mọi chữ mới; không nối chuỗi đã dịch

Đối chiếu mockup:

| Màn | Admin shop | Thành viên shop |
|-----|------------|-----------------|
| Dashboard | Thêm món | Không Thêm món |
| Kho | Giá, Bán, Điều chỉnh, Sửa | Chỉ đọc + giá |
| Form món | Giá vốn, giá bán | Không vào |
| Bán | Số lượng, giá chỉ đọc | 403 / không route |
| Điều chỉnh | Hao hụt + số lượng | Không vào |
| Hạn dùng | Nút Hao hụt | Chỉ xem |
| Đi chợ | Tick + nhập kho + hạn mới | Tick, không nhập kho |
| Báo cáo | Tháng shop + dòng tổng | Cùng dữ liệu |
| Thành viên | Dropdown vai shop | Không vào |

### Bước H — Verify

- `mvn test` toàn bộ
- `pnpm build`
- Trình duyệt: `admin@local` vẫn UI hộ, không giá, không Bán, báo cáo hao hụt hộ
- `shop.admin@local`: kho giá, bán 1 hộp, hao hụt từng phần, báo cáo tháng
- Thành viên shop: xem giá và báo cáo, không bán
- Mobile `< 860px`: bảng kho / báo cáo cuộn ngang
- Không commit trừ khi được yêu cầu

## 5. File chạm chính

**Java domain / persistence:** `Item`, `ItemStore`, `StockMovement`, `MovementType`, `UserRole`, `User`, `UserStore`, `PantryDatabase`, `UserDatabase`

**Java API / auth:** `PantryApiController`, `ItemWriteRequest`, `ItemResponse`, `StockAdjustRequest`, DTO báo cáo shop, `MemberController`, `SecurityConfig`, `SeedAdmin`

**React:** `App.tsx`, `auth.tsx`, `AppLayout.tsx`, `ItemsPage`, `ItemNewPage`, `ItemEditPage`, `StockPage`, `ExpiryPage`, `ShoppingPage`, `ReportsPage`, `MembersPage`, `DashboardPage`, `HelpPage` (copy shop), `vi.json`

**Tests:** `ItemStoreTest`, `ItemTest`, `StockMovementTest`, `ApiFlowTest`, `ApiAuthTest`, `ApiMembersTest`; thêm `ApiShopTest` nếu `ApiFlowTest` quá dài

## 6. Ngoài phạm vi v0.3

Hóa đơn, khách hàng, thanh toán, xuất Excel, nhiều shop, gộp kho hộ–shop, đổi UI hộ sang có giá.

## 7. Cổng duyệt

Chưa code cho đến khi plan này được chấp nhận. Khi code, giữ `data/pantry.db`, không đụng `csharp/`, không commit nếu chưa được yêu cầu.
