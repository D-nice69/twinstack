# PantryKeep — Java

Project Java độc lập: quản lý kho nhà (tồn, hạn dùng, danh sách đi chợ).

Tài liệu nằm trong project này:

- SRS: [`docs/vi/srs/pantrykeep-v0.1/README.md`](docs/vi/srs/pantrykeep-v0.1/README.md)
- Basic Design: [`docs/vi/basic_design/README.md`](docs/vi/basic_design/README.md)
- Mockup: mở [`docs/vi/mockups/index.html`](docs/vi/mockups/index.html)
- Mục lục tài liệu: [`docs/vi/README.md`](docs/vi/README.md)

## Trạng thái code

Web **React + TypeScript (Vite)** gọi JSON **Spring Boot 4.2.1** trên **Java 25 LTS**. Đăng nhập session + CSRF, vai Chủ hộ / Thành viên / Chờ gán vai, Thành viên hộ, sửa/xóa món, thêm tay vào danh sách đi chợ. Dashboard, Kho (lọc vị trí / hạn), Thêm món, Điều chỉnh tồn, Hạn dùng, Đi chợ, Báo cáo hao hụt. Dữ liệu vẫn ở SQLite (`data/pantry.db`) qua lớp JDBC của Phase 2–4; bảng `users` thêm bằng `CREATE TABLE IF NOT EXISTS`. Console Phase 4 vẫn chạy được (chưa bắt đăng nhập). API nghe trên `127.0.0.1`.

| Thành phần | Phiên bản |
|------------|-----------|
| JDK | Temurin 25.0.5.1 LTS |
| Spring Boot | 4.2.1 (Spring Framework 7.1, Tomcat 11) |
| React / Vite | 19 / 7 |
| SQLite JDBC | 3.55.0.0 |
| JUnit | 6.1 (qua Spring Boot) |

## Chạy web (hai process)

Terminal 1 — API:

```bash
cd ~/Documents/twinstack-lab/java
java -version          # phải là 25
mvn spring-boot:run
```

Terminal 2 — React:

```bash
cd ~/Documents/twinstack-lab/java/web
pnpm install           # lần đầu
pnpm dev
```

Mở [http://localhost:5173](http://localhost:5173) rồi đăng nhập `admin@local` / `Admin@local1` (vẫn phải qua form). Dashboard API cần cookie phiên: [http://localhost:8080/api/v1/dashboard](http://localhost:8080/api/v1/dashboard) khi chưa đăng nhập trả `401`. Mở [http://localhost:8080](http://localhost:8080) sẽ chuyển sang React. Tắt từng process: `Ctrl+C`. Google chỉ bật khi có biến môi trường `GOOGLE_CLIENT_ID` và `GOOGLE_CLIENT_SECRET`.

Console: `mvn -q compile exec:java`.  
Seed demo từng menu Chủ hộ / Admin shop: `mvn -q compile exec:java -Dexec.mainClass=com.twinstack.pantrykeep.DemoSeedApp`.

## Test

```bash
mvn test
cd web && pnpm build
```

Kỳ vọng Maven: `Tests run: 69, Failures: 0` và `BUILD SUCCESS` (47 test domain + 22 test API). Test dùng file SQLite tạm, không đụng `data/pantry.db`.

GitHub Actions chạy `mvn verify` (test + build jar) trên Java 25 mỗi lần push — xem [`../docs/ci-cd.md`](../docs/ci-cd.md). Kế hoạch deploy AWS: [`../docs/aws-infra.md`](../docs/aws-infra.md). Terraform: [`infra/terraform/README.md`](infra/terraform/README.md).

## Code nằm đâu

```text
src/main/java/com/twinstack/pantrykeep/
├── PantryKeepApplication.java   # main của web (Spring Boot)
├── App.java, ConsoleApp.java    # main của console Phase 4
├── domain/                      # Item, User, ItemStore, UserStore, quy tắc tồn / hạn / đi chợ
├── persistence/                 # JDBC + SQLite (kho + users)
├── auth/                        # Security, session, CSRF, seed admin, Google tùy chọn
├── api/                         # JSON /api/v1 (kho, auth, thành viên)
└── web/                         # cấu hình bean + CORS, chuyển `/` sang React
src/main/resources/
└── application.properties
web/                             # React SPA, cổng 5173
└── src/locales/vi.json          # chữ trên màn hình
```

Lệnh bật/tắt, màn hình, flow demo: [`docs/run.md`](docs/run.md)  
Cài JDK/Maven: [`docs/phase-0.md`](docs/phase-0.md)
