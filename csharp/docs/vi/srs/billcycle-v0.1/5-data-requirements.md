## 5. Data Requirements

### 5.1 Logical Data Model

**Entity-Relationship Diagram:**

```mermaid
erDiagram
    USER ||--o{ BILL : owns
    USER ||--o{ PAYMENT : records
    BILL ||--o{ PAYMENT : has
    USER {
        string id
        string email
        string displayName
        string passwordHash
        string googleSubject
        string role
        string status
    }
    BILL {
        string id
        string name
        string category
        decimal amount
        string cycle
        int dueDay
        int dueMonth
        date nextDueDate
        string status
        datetime statusChangedAt
        string statusChangedBy
        string note
    }
    PAYMENT {
        string id
        string billId
        decimal amount
        date paidOn
        date periodDueDate
        string createdBy
        datetime createdAt
    }
```

**Data Objects:**

| Data Object | Description | Key Attributes |
|-------------|-------------|----------------|
| User | Tài khoản đăng nhập | email, role, passwordHash, googleSubject |
| Bill | Một khoản định kỳ | name, amount, cycle, dueDay, nextDueDate, status |
| Payment | Một lần đánh dấu đã trả | billId, amount, paidOn, periodDueDate |

### 5.2 Data Dictionary

| Element Name | Data Type | Length | Format | Allowed Values | Description |
|--------------|-----------|--------|--------|----------------|-------------|
| user.id | string | 36 | UUID | UUID v4 | Khóa tài khoản |
| user.email | string | 254 | email lowercase | unique | Đăng nhập |
| user.role | enum | — | — | `PENDING`, `ACCOUNT_OWNER`, `VIEWER` | Vai |
| user.status | enum | — | — | `ACTIVE`, `DISABLED` | Khóa tài khoản |
| bill.name | string | 80 | trim | 1–80 | Ví dụ `Tiền nhà`, `Internet VNPT`, `Netflix` |
| bill.category | enum | — | — | `NHA_O`, `TIEN_ICH`, `GIAI_TRI`, `KHAC` | Nhóm chi |
| bill.amount | decimal | 12,0 | VND nguyên | 1–999999999 | Số tiền mỗi kỳ |
| bill.cycle | enum | — | — | `WEEKLY`, `MONTHLY`, `YEARLY` | Chu kỳ |
| bill.dueDay | int | 2 | 1–28 với MONTHLY/YEARLY; 1–7 với WEEKLY (1=Thứ Hai) | xem cycle | Ngày đến hạn trong kỳ |
| bill.dueMonth | int | 2 | 1–12 | bắt buộc với YEARLY; `null` với WEEKLY/MONTHLY | Tháng đến hạn trong năm |
| bill.nextDueDate | date | 10 | lưu `YYYY-MM-DD`; UI `DD/MM/YYYY` | ngày hợp lệ | Kỳ chưa trả tiếp theo |
| bill.status | enum | — | — | `ACTIVE`, `PAUSED`, `CANCELLED` | Trạng thái theo dõi |
| bill.statusChangedAt | datetime | — | UTC | — | Lần đổi status gần nhất |
| bill.statusChangedBy | string | 36 | UUID | user.id | Người đổi status |
| payment.amount | decimal | 12,0 | VND | > 0 | Số tiền đã trả; mặc định = bill.amount |
| payment.paidOn | date | 10 | `YYYY-MM-DD` | ≤ hôm nay | Ngày người dùng xác nhận đã trả |
| payment.periodDueDate | date | 10 | `YYYY-MM-DD` | = nextDueDate lúc trả | Kỳ được tất toán |

### 5.3 Reports

| Report ID | Report Name | Description | Frequency | Audience |
|-----------|-------------|-------------|-----------|----------|
| RPT-01 | Đến hạn 7 ngày | Bill `ACTIVE` có `nextDueDate` từ hôm nay đến hôm nay+7, gồm cả quá hạn chưa trả | Mỗi lần mở dashboard | Chủ tài khoản, Người xem |
| RPT-02 | Đến hạn 30 ngày | Cùng quy tắc, cửa sổ 30 ngày | Khi chọn tab 30 ngày | Chủ tài khoản, Người xem |
| RPT-03 | Chi theo tháng | Tổng `Payment.amount` theo tháng `paidOn`, nhóm theo bill/category; phần còn nợ theo BR-09-02, tách "quá hạn" và "chưa đến hạn" | Khi chọn tháng | Chủ tài khoản, Người xem |

### 5.4 Data Acquisition, Integrity, Retention, and Disposal

**Data Integrity:**
- **Validation:** amount là số nguyên VND > 0; dueDay trong miền theo cycle; không đánh dấu đã trả hai lần cho cùng `periodDueDate` của một bill
- **Unique index:** `Payment(billId, periodDueDate)` để database chặn trả trùng khi hai request đến cùng lúc
- **Tên bill:** unique trong các bill `ACTIVE` và `PAUSED`; bill `CANCELLED` không giữ tên
- **Backups:** v0.1 không backup tự động; copy `data/bills.db` khi cần giữ demo

**Data Retention:**
- Bill `CANCELLED` giữ lại để báo cáo lịch sử
- Payment giữ đến khi người học xóa file DB

**Data Disposal:**
- Dừng app và xóa `data/`
- Không gửi số tiền sang bên thứ ba
