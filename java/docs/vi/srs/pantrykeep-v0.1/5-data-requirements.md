## 5. Data Requirements

JSON API dùng cùng field logic; React không định nghĩa schema riêng. File `data/pantry.db` hiện có được nâng cấp tương thích: cột mới có default, không xóa `pantry.db`.

### 5.1 Logical Data Model

**Entity-Relationship Diagram:**

```mermaid
erDiagram
    USER ||--o{ STOCK_MOVEMENT : records
    USER ||--o{ SHOPPING_ITEM : ticks
    ITEM ||--o{ STOCK_MOVEMENT : has
    ITEM ||--o| SHOPPING_ITEM : generates
    USER {
        string id
        string email
        string displayName
        string passwordHash
        string googleSubject
        string role
        string status
    }
    ITEM {
        string id
        string catalog
        string name
        string category
        string location
        string unit
        decimal quantity
        decimal reorderThreshold
        date expiryDate
        int costPrice
        int sellPrice
        string note
        boolean deleted
    }
    STOCK_MOVEMENT {
        string id
        string itemId
        string itemName
        string catalog
        string type
        decimal quantityDelta
        int unitCostPrice
        int unitSellPrice
        string reason
        datetime createdAt
        string createdBy
    }
    SHOPPING_ITEM {
        string id
        string itemId
        decimal suggestedQty
        string status
        datetime purchasedAt
        string purchasedBy
    }
```

**Data Objects:**

| Data Object | Description | Key Attributes |
|-------------|-------------|----------------|
| User | Tài khoản đăng nhập | email, role, passwordHash, googleSubject |
| Item | Một món trong kho hộ hoặc kho shop | catalog, name, quantity, unit, location, expiryDate, costPrice, sellPrice |
| StockMovement | Một lần nhập, tiêu dùng, bán, điều chỉnh, hoặc hao hụt / bỏ hết hạn | type, quantityDelta, unitCostPrice, unitSellPrice, createdAt |
| ShoppingItem | Một dòng trên danh sách đi chợ của catalog tương ứng | itemId, suggestedQty, status |

### 5.2 Data Dictionary

| Element Name | Data Type | Length | Format | Allowed Values | Description |
|--------------|-----------|--------|--------|----------------|-------------|
| user.id | string | 36 | UUID | UUID v4 | Khóa tài khoản |
| user.email | string | 254 | email lowercase | unique | Dùng để đăng nhập |
| user.displayName | string | 80 | trim | 1–80 ký tự | Tên hiển thị |
| user.passwordHash | string | 60 | BCrypt | null nếu chỉ Google | Không trả ra UI hay JSON |
| user.googleSubject | string | 255 | Google `sub` | unique khi có | Liên kết OAuth |
| user.role | enum | — | — | `PENDING`, `HOUSEHOLD_OWNER`, `HOUSEHOLD_MEMBER`, `SHOP_ADMIN`, `SHOP_MEMBER` | Vai |
| user.status | enum | — | — | `ACTIVE`, `DISABLED` | Khóa tài khoản |
| item.id | string | 36 | UUID | UUID v4 | Khóa món |
| item.catalog | enum | — | — | `HOUSEHOLD`, `SHOP` | Kho hộ hoặc kho shop; món v0.2 nhận `HOUSEHOLD` |
| item.name | string | 80 | trim | 1–80 ký tự | Tên món |
| item.category | enum | — | — | `THUC_PHAM`, `DO_UONG`, `GIA_VI`, `VE_SINH`, `KHAC` | Nhóm món |
| item.location | enum | — | — | `TU_LANH`, `TU_DONG`, `KE_BEP`, `KHO` | Vị trí |
| item.unit | enum | — | — | `CAI`, `HOP`, `GOI`, `G`, `ML`, `LIT` | Đơn vị tồn |
| item.quantity | decimal | 12,3 | ≥ 0 | 0–999999.999 | Tồn hiện tại |
| item.reorderThreshold | decimal | 12,3 | ≥ 0 | cùng đơn vị với quantity | Khi quantity thấp hơn ngưỡng thì vào danh sách đi chợ |
| item.expiryDate | date | 10 | `YYYY-MM-DD` lưu; UI `DD/MM/YYYY` | null hoặc ngày hợp lệ | Hạn dùng |
| item.costPrice | int | — | VND nguyên | ≥ 0; null khi nhập = 0 | Giá vốn một đơn vị; hộ không hiện trên UI |
| item.sellPrice | int | — | VND nguyên | ≥ 0; null khi nhập = 0 | Giá bán một đơn vị; hộ không hiện trên UI |
| item.note | string | 200 | trim | optional | Ghi chú |
| item.deleted | boolean | — | — | true/false | Xóa mềm để báo cáo shop còn tên món |
| movement.type | enum | — | — | `IN`, `CONSUME`, `SELL`, `ADJUST`, `DISCARD` | Loại biến động; `SELL` chỉ catalog `SHOP` |
| movement.quantityDelta | decimal | 12,3 | ≠ 0 | có dấu | Dương = tăng tồn, âm = giảm tồn |
| movement.unitCostPrice | int | — | VND | ≥ 0; null nếu không phải `SELL` | Giá vốn tại lúc bán |
| movement.unitSellPrice | int | — | VND | ≥ 0; null nếu không phải `SELL` | Giá bán tại lúc bán |
| movement.itemName | string | 80 | snapshot | — | Tên lúc ghi; báo cáo món đã xóa vẫn đọc được |
| shopping.status | enum | — | — | `OPEN`, `PURCHASED` | Trạng thái dòng đi chợ |

JSON API trả enum bằng đúng mã (`TU_LANH`, `SHOP_ADMIN`), không trả nhãn tiếng Việt. React lấy nhãn từ file locale.

Xóa món shop: đặt `deleted = true`, ẩn khỏi kho, giữ `StockMovement`. Xóa món hộ giữ hành vi v0.2 (xóa bản ghi `Item`, giữ movement) trừ khi implement thống nhất xóa mềm — `[Cần xác nhận]` khi code; báo cáo hộ v0.2 vẫn đọc DISCARD theo `itemName` trên movement.

### 5.3 Reports

| Report ID | Report Name | Description | Frequency | Audience |
|-----------|-------------|-------------|-----------|----------|
| RPT-01 | Cảnh báo hạn dùng | Món `expiryDate` ≤ hôm nay + 3 ngày, tách **Sắp hết hạn** và **Đã hết hạn**, trong catalog của người xem | Mỗi lần mở dashboard | Vai dùng được kho tương ứng |
| RPT-02 | Danh sách đi chợ | Món `quantity` ≤ `reorderThreshold` và dòng `OPEN` trong catalog | Mỗi lần mở màn Đi chợ | Vai dùng được kho tương ứng |
| RPT-03 | Hao hụt hộ theo tháng | Tổng số lần `DISCARD` và số lượng bỏ, nhóm theo món hộ, lọc tháng `MM/YYYY` | Khi Chủ hộ chọn tháng | Chủ hộ |
| RPT-04 | Báo cáo tháng shop | Mọi món shop đang còn (`deleted = false`) cộng món đã xóa có `CONSUME`/`SELL`/`DISCARD` trong tháng. Mỗi dòng: tồn cuối tháng, bán ra, tự tiêu thụ, hao hụt, doanh thu, giá vốn hàng bán | Khi Admin shop hoặc Thành viên shop chọn tháng | Admin shop, Thành viên shop |

**RPT-04 công thức:**
- **Tồn cuối tháng:** tổng `quantityDelta` của mọi movement món đó từ lúc tạo đến 23:59:59.999 ngày cuối tháng (`Asia/Ho_Chi_Minh`). Món đã xóa: tồn cuối tháng = `0`. Tháng hiện tại với món còn trong kho: bằng `item.quantity`.
- **Bán ra:** tổng `|quantityDelta|` của `SELL` trong tháng
- **Tự tiêu thụ:** tổng `|quantityDelta|` của `CONSUME` trong tháng
- **Hao hụt:** tổng `|quantityDelta|` của `DISCARD` trong tháng
- **Doanh thu:** tổng `|quantityDelta| * unitSellPrice` của `SELL` trong tháng
- **Giá vốn hàng bán:** tổng `|quantityDelta| * unitCostPrice` của `SELL` trong tháng
- Món không phát sinh trong tháng vẫn hiện, các cột phát sinh = 0

### 5.4 Data Acquisition, Integrity, Retention, and Disposal

**Data Integrity:**
- **Validation:** server từ chối quantity < 0, tên rỗng, email trùng, `CONSUME`/`SELL`/`DISCARD` lớn hơn tồn, giá âm; mọi thay đổi tồn ghi một `StockMovement` trong cùng transaction. `SELL` chụp `costPrice` và `sellPrice` hiện tại của món vào movement
- **Backups:** không backup tự động; người học copy file `data/pantry.db` khi cần giữ dữ liệu demo

**Data Retention:**
- Tài khoản, món, biến động tồn, danh sách đi chợ giữ đến khi bị xóa hoặc người học xóa file DB
- Món shop đã xóa: `deleted = true`; movement giữ để RPT-04

**Data Disposal:**
- Gỡ cài đặt = dừng hai process và xóa thư mục `data/`
- Không gửi dữ liệu ra dịch vụ ngoài, trừ email/profile khi đăng nhập Google
