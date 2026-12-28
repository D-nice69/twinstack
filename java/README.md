# PantryKeep — Java

Project Java độc lập: quản lý kho nhà (tồn, hạn dùng, danh sách đi chợ).

Tài liệu nằm trong project này:

- SRS: [`docs/vi/srs/pantrykeep-v0.1/README.md`](docs/vi/srs/pantrykeep-v0.1/README.md)
- Mockup: mở [`docs/vi/mockups/index.html`](docs/vi/mockups/index.html)
- Mục lục tài liệu: [`docs/vi/README.md`](docs/vi/README.md)

## Trạng thái code

Phase 5: web **Spring Boot 4.2.1 + Thymeleaf** trên **Java 25 LTS**, dựng theo mockup. Dashboard, Kho (lọc vị trí / hạn), Thêm món, Điều chỉnh tồn, Hạn dùng, Đi chợ, Báo cáo hao hụt. Dữ liệu vẫn ở SQLite (`data/pantry.db`) qua lớp JDBC của Phase 2–4. Console Phase 4 vẫn chạy được. Chưa có đăng nhập (Phase 6), nên app chỉ nghe trên `127.0.0.1`.

| Thành phần | Phiên bản |
|------------|-----------|
| JDK | Temurin 25.0.5.1 LTS |
| Spring Boot | 4.2.1 (Spring Framework 7.1, Tomcat 11) |
| Thymeleaf | 3.1.7 |
| SQLite JDBC | 3.55.0.0 |
| JUnit | 6.1 (qua Spring Boot) |

## Chạy web

```bash
cd ~/Documents/twinstack-lab/java
java -version          # phải là 25
mvn spring-boot:run
```

Mở [http://localhost:8080](http://localhost:8080). Tắt: `Ctrl+C`.

Console cũ: `mvn -q compile exec:java`.

## Test

```bash
mvn test
```

Kỳ vọng: `Tests run: 58, Failures: 0` và `BUILD SUCCESS` (44 test domain + 14 test web MockMvc). Test dùng file SQLite tạm, không đụng `data/pantry.db`.

GitHub Actions chạy `mvn verify` (test + build jar) trên Java 25 mỗi lần push — xem [`../docs/ci-cd.md`](../docs/ci-cd.md). Kế hoạch deploy AWS: [`../docs/aws-infra.md`](../docs/aws-infra.md).

## Code nằm đâu

```text
src/main/java/com/twinstack/pantrykeep/
├── PantryKeepApplication.java   # main của web (Spring Boot)
├── App.java, ConsoleApp.java    # main của console Phase 4
├── domain/                      # Item, ItemStore, quy tắc tồn / hạn / đi chợ
├── persistence/PantryDatabase   # JDBC + SQLite
└── web/                         # controller, form, ViewFormat, cấu hình bean
src/main/resources/
├── application.properties
├── templates/*.html             # Thymeleaf, theo mockup
└── static/css/styles.css        # copy từ docs/vi/mockups/styles.css
```

Lệnh bật/tắt, màn hình, flow demo: [`docs/run.md`](docs/run.md)  
Cài JDK/Maven: [`docs/phase-0.md`](docs/phase-0.md)
