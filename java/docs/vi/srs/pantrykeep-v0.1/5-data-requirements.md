## 5. Data Requirements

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
        string name
        string category
        string location
        string unit
        decimal quantity
        decimal reorderThreshold
        date expiryDate
        string note
    }
    STOCK_MOVEMENT {
        string id
        string itemId
        string type
        decimal quantityDelta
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
| User | Tài khoản đăng nhập của một người trong hộ | email, role, passwordHash, googleSubject |
| Item | Một món trong kho | name, quantity, unit, location, expiryDate, reorderThreshold |
| StockMovement | Một lần nhập, tiêu dùng, điều chỉnh, hoặc bỏ vì hết hạn | type, quantityDelta, reason, createdAt |
| ShoppingItem | Một dòng trên danh sách đi chợ | itemId, suggestedQty, status |

### 5.2 Data Dictionary

| Element Name | Data Type | Length | Format | Allowed Values | Description |
|--------------|-----------|--------|--------|----------------|-------------|
| user.id | string | 36 | UUID | UUID v4 | Khóa tài khoản |
| user.email | string | 254 | email lowercase | unique | Dùng để đăng nhập |
| user.displayName | string | 80 | trim | 1–80 ký tự | Tên hiển thị |
| user.passwordHash | string | 60 | BCrypt | null nếu chỉ Google | Không trả ra UI |
| user.googleSubject | string | 255 | Google `sub` | unique khi có | Liên kết OAuth |
| user.role | enum | — | — | `PENDING`, `HOUSEHOLD_OWNER`, `HOUSEHOLD_MEMBER` | Vai trong hộ |
| user.status | enum | — | — | `ACTIVE`, `DISABLED` | Khóa tài khoản |
| item.id | string | 36 | UUID | UUID v4 | Khóa món |
| item.name | string | 80 | trim | 1–80 ký tự | Tên món, ví dụ `Sữa tươi` |
| item.category | enum | — | — | `THUC_PHAM`, `DO_UONG`, `GIA_VI`, `VE_SINH`, `KHAC` | Nhóm món |
| item.location | enum | — | — | `TU_LANH`, `TU_DONG`, `KE_BEP`, `KHO` | Vị trí trong nhà |
| item.unit | enum | — | — | `CAI`, `HOP`, `GOI`, `G`, `ML`, `LIT` | Đơn vị tồn |
| item.quantity | decimal | 12,3 | ≥ 0 | 0–999999.999 | Tồn hiện tại |
| item.reorderThreshold | decimal | 12,3 | ≥ 0 | cùng đơn vị với quantity | Khi quantity ≤ ngưỡng thì vào danh sách đi chợ |
| item.expiryDate | date | 10 | `YYYY-MM-DD` lưu; UI `DD/MM/YYYY` | null hoặc ngày hợp lệ | Hạn dùng; null = không theo dõi hạn |
| item.note | string | 200 | trim | optional | Ghi chú |
| movement.type | enum | — | — | `IN`, `CONSUME`, `ADJUST`, `DISCARD` | Loại biến động |
| movement.quantityDelta | decimal | 12,3 | ≠ 0 | có dấu | Dương = tăng tồn, âm = giảm tồn |
| shopping.status | enum | — | — | `OPEN`, `PURCHASED` | Trạng thái dòng đi chợ |

### 5.3 Reports

| Report ID | Report Name | Description | Frequency | Audience |
|-----------|-------------|-------------|-----------|----------|
| RPT-01 | Cảnh báo hạn dùng | Món `expiryDate` ≤ hôm nay + 3 ngày, tách **Sắp hết hạn** và **Đã hết hạn** | Mỗi lần mở dashboard | Chủ hộ, Thành viên hộ |
| RPT-02 | Danh sách đi chợ | Món `quantity` ≤ `reorderThreshold` và dòng `OPEN` | Mỗi lần mở màn Đi chợ | Chủ hộ, Thành viên hộ |
| RPT-03 | Hao hụt theo tháng | Tổng số lần `DISCARD` và số lượng bỏ, nhóm theo món, lọc tháng `MM/YYYY` | Khi Chủ hộ chọn tháng | Chủ hộ |

### 5.4 Data Acquisition, Integrity, Retention, and Disposal

**Data Integrity:**
- **Validation:** server từ chối quantity < 0, tên rỗng, email trùng, `CONSUME` lớn hơn tồn hiện tại; mọi thay đổi tồn ghi một `StockMovement` trong cùng transaction
- **Backups:** v0.1 không backup tự động; người học copy file `data/pantry.db` khi cần giữ dữ liệu demo

**Data Retention:**
- Tài khoản, món, biến động tồn, danh sách đi chợ giữ đến khi Chủ hộ xóa món hoặc người học xóa file DB
- Món đã xóa: xóa bản ghi `Item`; `StockMovement` của món đó giữ lại để báo cáo hao hụt — `[Cần xác nhận]` nếu muốn xóa luôn lịch sử

**Data Disposal:**
- Gỡ cài đặt = dừng app và xóa thư mục `data/`
- Không gửi dữ liệu ra dịch vụ ngoài, trừ email/profile khi đăng nhập Google
