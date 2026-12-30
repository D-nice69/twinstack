## 3. Use Cases

### 3.1 Use Case Diagrams

**System Context Diagram:**

```mermaid
graph TB
    subgraph PantryKeep[PantryKeep]
        UC01[UC-01 DangNhapEmail]
        UC02[UC-02 DangKy]
        UC03[UC-03 DangNhapGoogle]
        UC04[UC-04 GanVaiTro]
        UC05[UC-05 QuanLyMon]
        UC06[UC-06 DieuChinhTon]
        UC07[UC-07 CanhBaoHan]
        UC08[UC-08 DanhSachDiCho]
        UC09[UC-09 BaoCaoHaoHutHo]
        UC10[UC-10 BanHangShop]
        UC11[UC-11 BaoCaoThangShop]
        UC12[UC-12 HaoHutShop]
    end
    ChuHo((ChuHo))
    ThanhVienHo((ThanhVienHo))
    AdminShop((AdminShop))
    ThanhVienShop((ThanhVienShop))
    Khach((NguoiChuaDangNhap))
    Google((Google))
    Khach --> UC01
    Khach --> UC02
    Khach --> UC03
    Google --> UC03
    ChuHo --> UC04
    ChuHo --> UC05
    ChuHo --> UC06
    ChuHo --> UC07
    ChuHo --> UC08
    ChuHo --> UC09
    ThanhVienHo --> UC07
    ThanhVienHo --> UC08
    AdminShop --> UC04
    AdminShop --> UC05
    AdminShop --> UC06
    AdminShop --> UC07
    AdminShop --> UC08
    AdminShop --> UC10
    AdminShop --> UC11
    AdminShop --> UC12
    ThanhVienShop --> UC07
    ThanhVienShop --> UC08
    ThanhVienShop --> UC11
    UC05 -.-> UC08
    UC06 -.-> UC08
    UC10 -.-> UC11
    UC12 -.-> UC11
```

---

### 3.2 List Use Case

| Use Case ID | Use Case Name | Actor(s) | Priority | Status | Link to Detail |
|-------------|---------------|----------|----------|--------|----------------|
| UC-01 | Đăng nhập bằng email | Người chưa đăng nhập | High | Draft | [UC-01 Detail](use-cases/uc-01-dang-nhap-email.md) |
| UC-02 | Đăng ký tài khoản | Người chưa đăng nhập | High | Draft | [UC-02 Detail](use-cases/uc-02-dang-ky-tai-khoan.md) |
| UC-03 | Đăng nhập Google | Người chưa đăng nhập, Google | High | Draft | [UC-03 Detail](use-cases/uc-03-dang-nhap-google.md) |
| UC-04 | Gán vai trò thành viên | Chủ hộ, Admin shop | High | Draft | [UC-04 Detail](use-cases/uc-04-gan-vai-tro.md) |
| UC-05 | Quản lý món trong kho | Chủ hộ, Admin shop | High | Draft | [UC-05 Detail](use-cases/uc-05-quan-ly-mon.md) |
| UC-06 | Tiêu dùng và điều chỉnh tồn | Chủ hộ, Admin shop | High | Draft | [UC-06 Detail](use-cases/uc-06-dieu-chinh-ton.md) |
| UC-07 | Xem cảnh báo hạn dùng | Chủ hộ, Thành viên hộ, Admin shop, Thành viên shop | High | Draft | [UC-07 Detail](use-cases/uc-07-canh-bao-han-dung.md) |
| UC-08 | Quản lý danh sách đi chợ | Chủ hộ, Thành viên hộ, Admin shop, Thành viên shop | High | Draft | [UC-08 Detail](use-cases/uc-08-danh-sach-di-cho.md) |
| UC-09 | Xem báo cáo hao hụt hộ | Chủ hộ | Medium | Draft | [UC-09 Detail](use-cases/uc-09-bao-cao-hao-hut.md) |
| UC-10 | Bán hàng tại shop | Admin shop | High | Draft | [UC-10 Detail](use-cases/uc-10-ban-hang.md) |
| UC-11 | Xem báo cáo tháng shop | Admin shop, Thành viên shop | High | Draft | [UC-11 Detail](use-cases/uc-11-bao-cao-thang-shop.md) |
| UC-12 | Ghi hao hụt shop | Admin shop | High | Draft | [UC-12 Detail](use-cases/uc-12-hao-hut-shop.md) |

**Use Case Relationships:**

| Use Case | Relationship Type | Related Use Case | Description |
|----------|-------------------|-----------------|-------------|
| UC-05 | includes | UC-01 | Phải đăng nhập trước khi thêm/sửa/xóa món |
| UC-06 | includes | UC-05 | Điều chỉnh tồn chỉ áp dụng trên món đã có trong kho cùng catalog |
| UC-08 | extends | UC-06 | Khi tồn thấp hơn ngưỡng sau điều chỉnh, hệ thống đưa món vào danh sách đi chợ |
| UC-04 | includes | UC-02 | Gán vai chỉ thực hiện trên tài khoản đã đăng ký |
| UC-07 | includes | UC-01 | Cảnh báo hạn chỉ hiện sau khi đăng nhập với vai dùng được kho |
| UC-10 | includes | UC-05 | Chỉ bán món shop còn tồn |
| UC-11 | includes | UC-10 | Báo cáo tháng cộng `SELL` trong tháng |
| UC-12 | includes | UC-06 | Hao hụt shop là biến động tồn loại `DISCARD` |
