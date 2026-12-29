## 5. Data Requirements — thay đổi trong v0.2

`User` giữ nguyên theo [v0.1](../billcycle-v0.1/5-data-requirements.md).

### 5.1 Logical Data Model

```mermaid
erDiagram
    BILL ||--o{ BILL_PERIOD : has
    BILL_PERIOD ||--o{ PAYMENT : settled_by
    PAYEE ||--o{ BILL : receives
    BILL {
        string id
        string name
        string category
        string amountType
        decimal amount
        string cycle
        int dueDay
        int dueMonth
        date firstDueDate
        string payeeId
        string status
    }
    BILL_PERIOD {
        string id
        string billId
        date dueDate
        decimal expectedAmount
        decimal actualAmount
        string status
        int version
    }
    PAYMENT {
        string id
        string periodId
        decimal amount
        date paidOn
        string createdBy
        datetime createdAt
        datetime voidedAt
        string voidedBy
        string voidReason
    }
    PAYEE {
        string id
        string name
        string bankBin
        string accountNumber
    }
```

### 5.2 Data Dictionary

| Element Name | Data Type | Allowed Values | Description |
|--------------|-----------|----------------|-------------|
| bill.amountType | enum | `FIXED`, `VARIABLE` | Mặc định `FIXED` |
| bill.amount | decimal(12,0) | 1–999999999; `null` khi `VARIABLE` | Số tiền mỗi kỳ |
| bill.firstDueDate | date | Khớp `dueDay`/`dueMonth`; lùi tối đa 12 kỳ | Kỳ đầu tiên cần theo dõi. Mặc định: kỳ gần nhất chưa qua |
| bill.payeeId | UUID | `null` hoặc payee.id | Người nhận tiền |
| bill.nextDueDate | — | Không lưu | Suy ra: `dueDate` của kỳ `UNPAID` sớm nhất |
| billPeriod.dueDate | date | Unique theo `billId` | Ngày đến hạn của kỳ |
| billPeriod.expectedAmount | decimal(12,0) | > 0; `null` khi `VARIABLE` | Chép từ `bill.amount` lúc sinh kỳ |
| billPeriod.actualAmount | decimal(12,0) | `null` hoặc > 0 | Số thật trên giấy báo; chỉ dùng cho `VARIABLE` |
| billPeriod.status | enum | `UNPAID`, `PAID`, `SKIPPED` | Trạng thái kỳ |
| billPeriod.version | int | ≥ 1 | Concurrency token, tăng mỗi lần đổi kỳ |
| payment.voidedAt | datetime UTC | `null` hoặc thời điểm | Có giá trị = đã hoàn tác |
| payment.voidedBy | UUID | user.id | Người hoàn tác |
| payment.voidReason | string | ≤ 200, không bắt buộc | Lý do |
| payee.name | string | 1–80 | Tên người nhận |
| payee.bankBin | string | 6 chữ số | Mã ngân hàng, ví dụ `970436` (Vietcombank) |
| payee.accountNumber | string | 6–19 ký tự `[Cần xác nhận]` | Số tài khoản người nhận |

### 5.3 Reports

| Report ID | Thay đổi |
|-----------|----------|
| RPT-01, RPT-02 | Mỗi **kỳ** `UNPAID` là một dòng, không phải mỗi bill |
| RPT-03 | Chỉ cộng Payment có `voidedAt` = `null` |

### 5.4 Integrity

- Mỗi kỳ có tối đa một Payment chưa hoàn tác. Kiểm tra trong transaction, dựa vào `billPeriod.version`
- `status = PAID` khi và chỉ khi kỳ có một Payment chưa hoàn tác
- Không xóa Payment; hoàn tác chỉ ghi `voidedAt`, `voidedBy`, `voidReason`
- Tiền dùng `decimal` trong C#. SQLite không có kiểu decimal gốc nên lưu dạng số nguyên qua value converter
- Log không ghi `payee.accountNumber`
