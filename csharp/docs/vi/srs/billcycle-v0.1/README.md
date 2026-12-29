# SRS — BillCycle v0.1

**Sản phẩm:** BillCycle  
**Phiên bản tài liệu:** v0.1-draft  
**Ngôn ngữ triển khai:** C#  
**Ngày:** 19/12/2026  
**Trạng thái:** Draft — dùng để học và trình bày khi phỏng vấn

BillCycle là ứng dụng web local giúp **một hộ** theo dõi hóa đơn và subscription định kỳ: tiền nhà, tiền internet, Netflix. Hệ thống tính ngày đến hạn, cho đánh dấu đã trả, tạm dừng/hủy, và báo cáo chi theo tháng.

Bản kế tiếp: [BillCycle v0.2](../billcycle-v0.2/README.md) (sổ kỳ hạn, hóa đơn biến động, VietQR).

## Thay đổi ngày 29/12/2026

| Nội dung | Vị trí |
|----------|--------|
| .NET 11 → .NET 10; Razor Pages → ASP.NET Core Web API + React | mục 1, 2, 6, 7, 9 |
| Thêm `dueMonth` cho chu kỳ YEARLY | mục 5, UC-05, F-02 |
| Đánh dấu đã trả phải gửi `periodDueDate`; thêm unique index | mục 5, UC-07, F-04 |
| Tên của bill CANCELLED được dùng lại | mục 5, UC-05, F-02 |
| Thống nhất định nghĩa "còn nợ" | mục 5, UC-09, F-06 |

## Mục lục

| Mục | File |
|-----|------|
| 1. Introduction | [1-introduction.md](1-introduction.md) |
| 2. Overall Description | [2-overall-description.md](2-overall-description.md) |
| 3. Use Cases | [3-use-cases.md](3-use-cases.md) |
| 4. System Features | [4-system-features-list.md](4-system-features-list.md) |
| 5. Data Requirements | [5-data-requirements.md](5-data-requirements.md) |
| 6. External Interfaces | [6-external-interfaces.md](6-external-interfaces.md) |
| 7. Quality Attributes | [7-quality-attributes.md](7-quality-attributes.md) |
| 8. Internationalization | [8-internationalization.md](8-internationalization.md) |
| 9. Other Requirements | [9-other-requirements.md](9-other-requirements.md) |

## Use Cases

| ID | Tên | File |
|----|-----|------|
| UC-01 | Đăng nhập bằng email | [use-cases/uc-01-dang-nhap-email.md](use-cases/uc-01-dang-nhap-email.md) |
| UC-02 | Đăng ký tài khoản | [use-cases/uc-02-dang-ky-tai-khoan.md](use-cases/uc-02-dang-ky-tai-khoan.md) |
| UC-03 | Đăng nhập Google | [use-cases/uc-03-dang-nhap-google.md](use-cases/uc-03-dang-nhap-google.md) |
| UC-04 | Gán vai trò | [use-cases/uc-04-gan-vai-tro.md](use-cases/uc-04-gan-vai-tro.md) |
| UC-05 | Quản lý hóa đơn định kỳ | [use-cases/uc-05-quan-ly-hoa-don.md](use-cases/uc-05-quan-ly-hoa-don.md) |
| UC-06 | Xem lịch đến hạn | [use-cases/uc-06-lich-den-han.md](use-cases/uc-06-lich-den-han.md) |
| UC-07 | Đánh dấu đã trả | [use-cases/uc-07-danh-dau-da-tra.md](use-cases/uc-07-danh-dau-da-tra.md) |
| UC-08 | Tạm dừng hoặc hủy hóa đơn | [use-cases/uc-08-tam-dung-huy.md](use-cases/uc-08-tam-dung-huy.md) |
| UC-09 | Xem báo cáo chi tháng | [use-cases/uc-09-bao-cao-chi-thang.md](use-cases/uc-09-bao-cao-chi-thang.md) |

## Features

| ID | Tên | File |
|----|-----|------|
| F-01 | Xác thực và phân quyền | [features/f-01-xac-thuc-phan-quyen.md](features/f-01-xac-thuc-phan-quyen.md) |
| F-02 | Quản lý hóa đơn định kỳ | [features/f-02-quan-ly-hoa-don.md](features/f-02-quan-ly-hoa-don.md) |
| F-03 | Lịch đến hạn | [features/f-03-lich-den-han.md](features/f-03-lich-den-han.md) |
| F-04 | Đánh dấu đã trả | [features/f-04-danh-dau-da-tra.md](features/f-04-danh-dau-da-tra.md) |
| F-05 | Tạm dừng và hủy | [features/f-05-tam-dung-huy.md](features/f-05-tam-dung-huy.md) |
| F-06 | Báo cáo chi tháng | [features/f-06-bao-cao-chi-thang.md](features/f-06-bao-cao-chi-thang.md) |
| F-07 | Quản lý thành viên | [features/f-07-quan-ly-thanh-vien.md](features/f-07-quan-ly-thanh-vien.md) |

## Mockup màn hình

HTML mockup để review: [`docs/vi/mockups/index.html`](../../mockups/index.html)

## Sản phẩm song song

PantryKeep nằm ở project Java riêng: [`../../../../../java/docs/vi/srs/pantrykeep-v0.1/README.md`](../../../../../java/docs/vi/srs/pantrykeep-v0.1/README.md)
