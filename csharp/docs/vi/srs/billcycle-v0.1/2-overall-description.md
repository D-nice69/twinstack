## 2. Overall Description

### 2.1 Product Perspective

**Product Context:**
BillCycle là ứng dụng web độc lập trong thư mục `csharp/`, chạy local, một hộ.

**System Relationships:**
- Trình duyệt gọi BillCycle trên `localhost`
- BillCycle đọc/ghi `data/bills.db`
- Google Identity xử lý OAuth khi chọn đăng nhập Google

**Context Diagram:**

```mermaid
graph TB
    ChuTk((ChuTaiKhoan))
    NguoiXem((NguoiXem))
    Google[GoogleIdentity]
    Browser[TrinhDuyet]
    subgraph BillCycleSystem[BillCycle]
        App[BillCycleWeb]
        Db[(SQLite bills.db)]
    end
    ChuTk --> Browser
    NguoiXem --> Browser
    Browser --> App
    App --> Db
    App --> Google
```

### 2.2 User Classes and Characteristics

| User Class | Description | Characteristics | Priority |
|------------|-------------|-----------------|----------|
| Chủ tài khoản (`ACCOUNT_OWNER`) | Người ghi hóa đơn và đánh dấu đã trả. Seed `admin@local` thuộc lớp này | Biết số tiền, ngày đến hạn, chu kỳ | Primary |
| Người xem (`VIEWER`) | Người trong hộ chỉ theo dõi | Xem lịch đến hạn và báo cáo tháng | Primary |
| Tài khoản chờ vai (`PENDING`) | Vừa đăng ký, chưa được gán vai | Chỉ thấy màn chờ | Secondary |
| Người học / người phỏng vấn | Demo local bằng `admin@local` | Cần chạy được trên máy học | Secondary |

### 2.3 Operating Environment

**Hardware Platform:**
- Máy tính cá nhân, RAM tối thiểu 8 GB
- Ổ đĩa trống tối thiểu 500 MB cho .NET SDK

**Operating Systems:**
- macOS máy học hiện tại
- Windows 11 / Ubuntu 24.04 nếu reviewer chạy `dotnet run` — `[Cần xác nhận]` khi demo ngoài máy học

**Software Components:**
- .NET 10 SDK (LTS, đã cài trên máy học). .NET 10 và .NET 11 cùng hết hỗ trợ ngày 14/11/2028 nên không cần nâng
- ASP.NET Core 10 Web API (Controllers)
- React + TypeScript (Vite) cho giao diện
- Trình duyệt Chrome, Safari, Edge bản hiện hành
- SQLite file local

### 2.4 Design and Implementation Constraints

**Technology Constraints:**
- **Programming Languages:** C# 14 trên .NET 10; TypeScript cho giao diện
- **Databases:** SQLite, file `data/bills.db`, EF Core Sqlite 10.0.16
- **Frameworks:** ASP.NET Core 10 Web API (Controllers), ASP.NET Core Identity, Google authentication handler, React
- **Tiền:** `decimal`, đơn vị VND, không dùng `double`
- **UI:** React SPA tiếng Việt, gọi JSON `/api/v1`; mockup HTML để review trước khi code

**Corporate/Regulatory Policies:**
- BillCycle không thực hiện chuyển tiền
- Dữ liệu hóa đơn ở lại máy local
- Google chỉ dùng cho đăng nhập

### 2.5 Assumptions and Dependencies

**Assumptions:**
- Một bản cài = một hộ
- Múi giờ `Asia/Ho_Chi_Minh`
- Số hóa đơn active ≤ 200
- Ngày đến hạn tháng dùng ngày 1–28 để tránh tháng thiếu ngày — hoặc nếu người dùng chọn 29–31 thì kỳ tháng ngắn hạn rơi vào ngày cuối tháng; v0.1 **chốt ngày 1–28**
- Số tiền là số nguyên VND

**Dependencies:**
- Google OAuth Client ID/Secret — TBD lúc implement; thiếu cấu hình thì form email vẫn dùng được
- Node.js và pnpm để chạy giao diện React
