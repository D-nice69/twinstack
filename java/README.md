# PantryKeep — Java

Project Java độc lập: quản lý kho nhà (tồn, hạn dùng, danh sách đi chợ).

Tài liệu nằm trong project này:

- SRS: [`docs/vi/srs/pantrykeep-v0.1/README.md`](docs/vi/srs/pantrykeep-v0.1/README.md)
- Mockup: mở [`docs/vi/mockups/index.html`](docs/vi/mockups/index.html)
- Mục lục tài liệu: [`docs/vi/README.md`](docs/vi/README.md)

## Trạng thái code

Phase 4: console + SQLite + unit test JUnit 5. Điều chỉnh tồn (tiêu dùng / nhập thêm / kiểm kê / bỏ hết hạn), danh sách đi chợ, báo cáo hao hụt theo tháng. Restart app vẫn còn dữ liệu. Chưa web, chưa đăng nhập.

## Test

```bash
cd ~/Documents/twinstack-lab/java
mvn test
```

Kỳ vọng: `Tests run: 44, Failures: 0` và `BUILD SUCCESS`. Test dùng file SQLite tạm, không đụng `data/pantry.db`.

GitHub Actions chạy cùng lệnh test mỗi lần push — xem [`../docs/ci-cd.md`](../docs/ci-cd.md). Kế hoạch deploy AWS: [`../docs/aws-infra.md`](../docs/aws-infra.md).

## Chạy

```bash
cd ~/Documents/twinstack-lab/java
java -version
mvn -version
mvn -q compile exec:java
```

Menu:

1. Thêm món
2. Xem kho
3. Xem hạn dùng (3 ngày)
4. Điều chỉnh tồn
5. Đi chợ
6. Báo cáo hao hụt
0. Thoát

Món mẫu (gõ tay):

| Tên | Nhóm | Vị trí | Đơn vị | SL | Ngưỡng | Hạn |
|-----|------|--------|--------|----|--------|-----|
| Sữa tươi | Đồ uống | Tủ lạnh | hộp | 2 | 1 | 22/12/2026 |
| Trứng gà | Thực phẩm | Kệ bếp | cái | 10 | 4 | 28/12/2026 |
| Gạo | Thực phẩm | Kho | g | 5000 | 1000 | (trống) |

Flow demo Phase 3: tiêu dùng sữa còn 1 hộp → mở đi chợ → tick Đã mua → nhập 2 hộp → bỏ sữa hết hạn → xem báo cáo tháng.

Lệnh bật/tắt và flow menu: [`docs/run.md`](docs/run.md)  
Cài JDK/Maven: [`docs/phase-0.md`](docs/phase-0.md)
