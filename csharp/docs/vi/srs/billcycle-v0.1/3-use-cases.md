## 3. Use Cases

### 3.1 Use Case Diagrams

**System Context Diagram:**

```mermaid
graph TB
    subgraph BillCycle[BillCycle]
        UC01[UC-01 DangNhapEmail]
        UC02[UC-02 DangKy]
        UC03[UC-03 DangNhapGoogle]
        UC04[UC-04 GanVaiTro]
        UC05[UC-05 QuanLyHoaDon]
        UC06[UC-06 LichDenHan]
        UC07[UC-07 DanhDauDaTra]
        UC08[UC-08 TamDungHuy]
        UC09[UC-09 BaoCaoThang]
    end
    ChuTk((ChuTaiKhoan))
    NguoiXem((NguoiXem))
    Khach((NguoiChuaDangNhap))
    Google((Google))
    Khach --> UC01
    Khach --> UC02
    Khach --> UC03
    Google --> UC03
    ChuTk --> UC04
    ChuTk --> UC05
    ChuTk --> UC06
    ChuTk --> UC07
    ChuTk --> UC08
    ChuTk --> UC09
    NguoiXem --> UC06
    NguoiXem --> UC09
    UC07 -.-> UC06
    UC05 -.-> UC06
```

---

### 3.2 List Use Case

| Use Case ID | Use Case Name | Actor(s) | Priority | Status | Link to Detail |
|-------------|---------------|----------|----------|--------|----------------|
| UC-01 | Đăng nhập bằng email | Người chưa đăng nhập | High | Draft | [UC-01 Detail](use-cases/uc-01-dang-nhap-email.md) |
| UC-02 | Đăng ký tài khoản | Người chưa đăng nhập | High | Draft | [UC-02 Detail](use-cases/uc-02-dang-ky-tai-khoan.md) |
| UC-03 | Đăng nhập Google | Người chưa đăng nhập, Google | High | Draft | [UC-03 Detail](use-cases/uc-03-dang-nhap-google.md) |
| UC-04 | Gán vai trò | Chủ tài khoản | High | Draft | [UC-04 Detail](use-cases/uc-04-gan-vai-tro.md) |
| UC-05 | Quản lý hóa đơn định kỳ | Chủ tài khoản | High | Draft | [UC-05 Detail](use-cases/uc-05-quan-ly-hoa-don.md) |
| UC-06 | Xem lịch đến hạn | Chủ tài khoản, Người xem | High | Draft | [UC-06 Detail](use-cases/uc-06-lich-den-han.md) |
| UC-07 | Đánh dấu đã trả | Chủ tài khoản | High | Draft | [UC-07 Detail](use-cases/uc-07-danh-dau-da-tra.md) |
| UC-08 | Tạm dừng hoặc hủy hóa đơn | Chủ tài khoản | High | Draft | [UC-08 Detail](use-cases/uc-08-tam-dung-huy.md) |
| UC-09 | Xem báo cáo chi tháng | Chủ tài khoản, Người xem | High | Draft | [UC-09 Detail](use-cases/uc-09-bao-cao-chi-thang.md) |

**Use Case Relationships:**

| Use Case | Relationship Type | Related Use Case | Description |
|----------|-------------------|-----------------|-------------|
| UC-05 | includes | UC-01 | Phải đăng nhập Chủ tài khoản trước khi tạo hóa đơn |
| UC-07 | includes | UC-05 | Chỉ đánh dấu đã trả trên hóa đơn đang theo dõi |
| UC-06 | includes | UC-05 | Lịch đến hạn đọc `nextDueDate` của hóa đơn ACTIVE |
| UC-09 | includes | UC-07 | Báo cáo tháng cộng các Payment đã ghi |
| UC-04 | includes | UC-02 | Gán vai trên tài khoản đã đăng ký |
