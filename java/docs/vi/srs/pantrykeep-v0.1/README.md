# SRS — PantryKeep v0.1

**Sản phẩm:** PantryKeep  
**Phiên bản tài liệu:** v0.1-draft  
**Ngôn ngữ triển khai:** Java  
**Ngày:** 19/12/2026  
**Trạng thái:** Draft — dùng để học và trình bày khi phỏng vấn

PantryKeep là ứng dụng web local giúp **một hộ gia đình** quản lý kho thực phẩm và đồ dùng: ghi món, theo dõi tồn, cảnh báo hạn dùng, lập danh sách đi chợ.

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
| UC-04 | Gán vai trò thành viên | [use-cases/uc-04-gan-vai-tro.md](use-cases/uc-04-gan-vai-tro.md) |
| UC-05 | Quản lý món trong kho | [use-cases/uc-05-quan-ly-mon.md](use-cases/uc-05-quan-ly-mon.md) |
| UC-06 | Tiêu dùng và điều chỉnh tồn | [use-cases/uc-06-dieu-chinh-ton.md](use-cases/uc-06-dieu-chinh-ton.md) |
| UC-07 | Xem cảnh báo hạn dùng | [use-cases/uc-07-canh-bao-han-dung.md](use-cases/uc-07-canh-bao-han-dung.md) |
| UC-08 | Quản lý danh sách đi chợ | [use-cases/uc-08-danh-sach-di-cho.md](use-cases/uc-08-danh-sach-di-cho.md) |
| UC-09 | Xem báo cáo hao hụt | [use-cases/uc-09-bao-cao-hao-hut.md](use-cases/uc-09-bao-cao-hao-hut.md) |

## Features

| ID | Tên | File |
|----|-----|------|
| F-01 | Xác thực và phân quyền | [features/f-01-xac-thuc-phan-quyen.md](features/f-01-xac-thuc-phan-quyen.md) |
| F-02 | Quản lý món | [features/f-02-quan-ly-mon.md](features/f-02-quan-ly-mon.md) |
| F-03 | Tiêu dùng và điều chỉnh tồn | [features/f-03-dieu-chinh-ton.md](features/f-03-dieu-chinh-ton.md) |
| F-04 | Cảnh báo hạn dùng | [features/f-04-canh-bao-han-dung.md](features/f-04-canh-bao-han-dung.md) |
| F-05 | Danh sách đi chợ | [features/f-05-danh-sach-di-cho.md](features/f-05-danh-sach-di-cho.md) |
| F-06 | Báo cáo hao hụt | [features/f-06-bao-cao-hao-hut.md](features/f-06-bao-cao-hao-hut.md) |
| F-07 | Quản lý thành viên hộ | [features/f-07-quan-ly-thanh-vien.md](features/f-07-quan-ly-thanh-vien.md) |

## Mockup màn hình

HTML mockup để review: [`docs/vi/mockups/index.html`](../../mockups/index.html)

## Sản phẩm song song

BillCycle nằm ở project C# riêng: [`../../../../../csharp/docs/vi/srs/billcycle-v0.1/README.md`](../../../../../csharp/docs/vi/srs/billcycle-v0.1/README.md)
