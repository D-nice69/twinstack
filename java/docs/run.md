# Lệnh chạy PantryKeep (Java)

React SPA (`java/web`, cổng **5173**) gọi JSON API (`/api/v1`, cổng **8080**). Web bắt đăng nhập. Console Phase 4 vẫn chạy được. Tất cả dùng chung file `data/pantry.db`. Tài khoản seed: Super admin `super@local` / `Super@local1`; chủ hộ `admin@local` / `Admin@local1`; admin shop `shop.admin@local` / `Shop@local1`. Không còn trang đăng ký: Super admin tạo chủ hộ / admin shop; chủ hộ và admin shop tự thêm thành viên trong nhóm của mình.

Mọi lệnh Java chạy từ thư mục project:

```bash
cd ~/Documents/twinstack-lab/java
```

---

## 1. Kiểm tra máy trước khi bật

Mở terminal mới (PATH JDK/Maven đã nằm trong `~/.zshrc`):

```bash
java -version
javac -version
mvn -version
```

Kỳ vọng: **Java 25** (Temurin 25.0.5.1), Maven 3.10.x, dòng `Java version: 25...`.  
Nếu thấy Java 21: terminal cũ chưa nhận `~/.zshrc` mới → `source ~/.zshrc` hoặc mở tab mới. Cài JDK: [`phase-0.md`](phase-0.md).

---

## 2. Bật web (React + API)

Cần **hai** terminal.

**Terminal 1 — API Spring:**

```bash
cd ~/Documents/twinstack-lab/java
mvn spring-boot:run
```

Chờ dòng `Started PantryKeepApplication in ... seconds`. Lần bật đầu tạo tài khoản `admin@local` nếu chưa có. Kiểm tra dashboard **không** cookie phải `401`:

```bash
curl -i http://localhost:8080/api/v1/dashboard
```

**Terminal 2 — React:**

```bash
cd ~/Documents/twinstack-lab/java/web
pnpm install          # lần đầu, cần mạng
pnpm dev
```

Mở: [http://localhost:5173](http://localhost:5173) → trang **Đăng nhập**. Gõ `admin@local` / `Admin@local1`.

Việc xảy ra:

1. Maven biên dịch code, chạy JVM với class `PantryKeepApplication`
2. Spring tạo bean `ItemStore` và `UserStore` → mở (hoặc tạo) `data/pantry.db`, bảng kho và bảng `users`
3. Tomcat nghe `127.0.0.1:8080` — chỉ máy mình vào được
4. Vite phục vụ React ở `localhost:5173`; trình duyệt gọi API với cookie phiên + header CSRF, CORS origin `http://localhost:5173`

Lần đầu Maven tải Spring Boot và Tomcat. Lần đầu `pnpm install` tải React/Vite.

Mở [http://localhost:8080](http://localhost:8080) sẽ chuyển sang [http://localhost:5173](http://localhost:5173).

Kiểm tra app sống (không cần trình duyệt):

```bash
curl http://localhost:8080/actuator/health
# {"groups":["liveness","readiness"],"status":"UP"}
```

### 2.1 Tắt web

Trong terminal đang chạy `mvn spring-boot:run`, nhấn `Ctrl+C`. Spring tắt êm (`Graceful shutdown complete`), đóng kết nối SQLite. Dữ liệu vẫn còn.

### 2.2 Chạy bằng file jar (giống cách deploy lên server)

```bash
mvn -q package -DskipTests        # tạo target/pantry-keep-0.5.0-SNAPSHOT.jar
java -jar target/pantry-keep-0.5.0-SNAPSHOT.jar
```

Đổi cấu hình lúc chạy, không sửa code:

```bash
java -jar target/pantry-keep-0.5.0-SNAPSHOT.jar --server.port=9090 --pantrykeep.db-path=/tmp/thu.db
```

| Cấu hình | Mặc định | Ý nghĩa |
|----------|----------|---------|
| `pantrykeep.db-path` | `data/pantry.db` | file SQLite, tương đối với thư mục chạy |
| `pantrykeep.zone` | `Asia/Ho_Chi_Minh` | tính "hôm nay" cho hạn dùng |
| `pantrykeep.cors.allowed-origin` | `http://localhost:5173` | origin React được gọi API |
| `pantrykeep.seed.password` | `Admin@local1` | mật khẩu seed `admin@local` (chỉ tạo khi chưa có tài khoản) |
| `pantrykeep.google.client-id` | trống (`GOOGLE_CLIENT_ID`) | bật đăng nhập Google khi có giá trị |
| `pantrykeep.google.client-secret` | trống (`GOOGLE_CLIENT_SECRET`) | secret Google |
| `server.address` | `127.0.0.1` | chỉ nghe trên máy mình |
| `server.port` | `8080` | cổng API |

Tất cả nằm trong `src/main/resources/application.properties`.

### 2.3 Lỗi thường gặp khi bật

| Thấy | Nguyên nhân | Sửa |
|------|-------------|-----|
| `Port 8080 was already in use` | còn app khác (hoặc bản cũ) chạy | tắt nó, hoặc `--server.port=9090` |
| `release version 25 not supported` | Maven đang dùng JDK 21 | `source ~/.zshrc`, kiểm tra `mvn -version` |
| `Không mở được file kho data/pantry.db.` | không có quyền ghi thư mục | chạy từ `java/`, kiểm tra quyền |

**Đừng bật web và console cùng lúc trên cùng file DB.** SQLite chịu được, nhưng màn hình web không tự cập nhật khi console sửa, dễ nhầm.

---

## 3. Màn hình web

Chưa đăng nhập: `/login`. Super admin vào `/groups` để tạo chủ hộ / admin shop và khóa chủ. Mỗi hộ / shop chỉ thấy kho và thành viên của nhóm mình. Chủ hộ thấy menu: Dashboard · Kho · Hạn dùng · Đi chợ · Báo cáo · Thành viên · Danh mục · Tài khoản · Hướng dẫn. Thành viên không thấy Báo cáo / Thành viên / Danh mục, không Thêm/Sửa/Xóa món. UI: [http://localhost:5173](http://localhost:5173).

| Màn hình | URL React | Làm gì |
|----------|-----------|--------|
| Đăng nhập | `/login` | email + mật khẩu; nút Google báo chưa cấu hình nếu thiếu env |
| Nhóm | `/groups` | Super admin tạo chủ hộ / admin shop, xem nhóm, khóa / mở khóa chủ |
| Chờ gán vai | `/pending` | tài khoản cũ PENDING nếu còn trong DB |
| Dashboard | `/dashboard` (`/` tự chuyển tới) | 3 thẻ: Sắp hết hạn / Đã hết hạn / Cần đi chợ, bảng cảnh báo hạn |
| Kho | `/items` | danh sách món, lọc theo tên (LIKE), vị trí và hạn; phân trang; Chủ hộ / Admin shop Sửa / Xóa / Điều chỉnh |
| Thêm món | `/items/new` | form tên, nhóm, vị trí, đơn vị, số lượng, ngưỡng, hạn, ghi chú (Chủ hộ) |
| Sửa món | `/items/{id}/edit` | sửa thông tin món, không đổi tồn (Chủ hộ) |
| Điều chỉnh tồn | `/items/{id}/stock` | Hộ: Tiêu dùng / Nhập thêm / Kiểm kê / Bỏ hết hạn. Shop: thêm loại Bán (Admin shop). `/items/{id}/sell` chuyển tới đây với loại Bán |
| Hạn dùng | `/expiry` | 2 bảng: sắp hết hạn (3 ngày), đã hết hạn + nút Bỏ hết hạn (Chủ hộ); lọc tên LIKE và phân trang |
| Đi chợ | `/shopping` | Thành viên tick Đã mua; Chủ hộ thêm tay + Nhập kho; lọc tên LIKE và phân trang |
| Báo cáo | `/reports?month=12/2026` | Hộ: hao hụt theo tháng. Shop: doanh thu, giá vốn hàng bán, tổng vốn đầu tư (nhập hàng × giá vốn lúc nhập). Lọc tên LIKE và phân trang |
| Báo cáo tổng | `/reports/overview` | Shop: từ đầu đến hiện tại — vốn, doanh thu, giá vốn hàng bán, hao hụt, tự tiêu dùng, lãi (trừ hao hụt), lãi bán hàng (trừ thêm tự tiêu dùng). Admin shop và Thành viên shop |
| Tài khoản | `/account` | đổi mật khẩu của chính mình (cần mật khẩu hiện tại) |
| Thành viên | `/members` | thêm / sửa thành viên, gán vai, khóa / mở khóa (Chủ hộ). Lọc theo tên LIKE và phân trang. Chủ hộ đổi được mật khẩu thành viên. Không đổi vai hay email `admin@local` |
| Danh mục | `/lookups` | Chủ hộ / Admin shop thêm, đổi tên, xóa Nhóm / Vị trí / Đơn vị của nhóm mình. Giá trị mặc định được seed sẵn. Không xóa được giá trị đang gắn với món |
| Hướng dẫn | `/help` | giải thích PantryKeep dùng để làm gì, ví dụ dùng trong nhà, link tới từng màn |
| API dashboard | `http://localhost:8080/api/v1/dashboard` | JSON thẻ + cảnh báo; cần cookie phiên |
| Health | `/actuator/health` | `UP` khi app chạy |

### 3.1 Thêm món

Kho → **Thêm món**. Ví dụ:

| Ô | Sữa tươi | Trứng gà | Gạo |
|---|----------|----------|-----|
| Tên | `Sữa tươi` | `Trứng gà` | `Gạo` |
| Nhóm | Đồ uống | Thực phẩm | Thực phẩm |
| Vị trí | Tủ lạnh | Kệ bếp | Kho |
| Đơn vị | hộp | cái | g |
| Số lượng | `2` | `10` | `5000` |
| Ngưỡng đi chợ | `1` | `4` | `1000` |
| Hạn dùng | `30/12/2026` | `05/01/2027` | (trống) |

Bấm **Lưu món** → về Kho, banner xanh `Đã thêm Sữa tươi.`

Sai dữ liệu: form hiện lại **giữ nguyên chữ đã gõ**, banner đỏ phía trên:

| Bạn nhập | Banner đỏ |
|----------|-----------|
| Tên để trống | `Tên món không được để trống.` |
| Số lượng `-1` | `Số lượng phải lớn hơn hoặc bằng 0.` |
| Số lượng `abc` | `Số lượng phải là số.` |
| Hạn `31/02/2026` | `Hạn dùng phải là ngày hợp lệ (DD/MM/YYYY).` |
| Trùng tên + cùng vị trí | `Tên món đã tồn tại ở vị trí này.` |

Hạn nhận cả `DD/MM/YYYY` lẫn `YYYY-MM-DD`. Số nhận dấu `,` hoặc `.` (`1,5` = `1.5`).

### 3.2 Điều chỉnh tồn

Kho → **Điều chỉnh** ở dòng món → chọn loại:

| Loại | Ô Số lượng | Kết quả |
|------|------------|---------|
| Tiêu dùng | số dùng | tồn giảm, ghi `CONSUME` |
| Nhập thêm | số nhận + hạn mới nếu món đang hết hạn | tồn tăng, ghi `IN`, cập nhật hạn nếu nhập |
| Kiểm kê | **tồn thực tế** | tồn = số nhập, ghi `ADJUST` chênh lệch |
| Bỏ hết hạn | để trống | chỉ món Đã hết hạn, **phải tích ô xác nhận**, tồn về 0, ghi `DISCARD` |

Lưu xong về Kho, banner `Đã lưu Sữa tươi. Tồn mới: 1 hộp.` Tồn thấp hơn ngưỡng thì món tự vào Đi chợ.

| Bạn làm | Banner đỏ |
|---------|-----------|
| Tiêu dùng `3` khi còn `1` | `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).` |
| Số `0` | `Số lượng phải lớn hơn 0.` |
| Kiểm kê bằng đúng tồn | `Tồn kiểm kê trùng tồn hiện tại.` |
| Bỏ hết hạn, chưa tích xác nhận | `Hãy tích ô xác nhận trước khi bỏ món hết hạn.` |
| Bỏ món chưa hết hạn | `Chỉ bỏ món đã hết hạn.` |

Trang **Hạn dùng** có nút đỏ **Bỏ hết hạn** cạnh món đã hết hạn: mở sẵn trang điều chỉnh với loại Bỏ hết hạn.

### 3.3 Đi chợ

- **Cần mua**: món tồn thấp hơn ngưỡng, kèm số đề xuất. Bấm **Đã mua** — tồn **chưa** đổi. Chủ hộ và Thành viên đều tick được.
- **Thêm tay** (Chủ hộ): tên + số đề xuất + đơn vị → tạo món tồn 0, ngưỡng = số đề xuất, nhóm `KHAC`, vị trí `KHO`.
- **Đã mua, chờ nhập kho**: Chủ hộ nhập số thực nhận và hạn dùng mới (bắt buộc nếu món đang hết hạn) → **Nhập kho**. Tồn tăng, hạn đổi theo hàng mới, ghi `IN`, dòng đóng. Thành viên thấy `Chờ Chủ hộ nhập kho`.
- **Bỏ tick**: dòng quay lại Cần mua.
- Nhập kho để trống: `Số lượng thực nhận không được để trống.`

### 3.4 Báo cáo

Mặc định tháng hiện tại. Gõ `11/2026` → **Xem**. Chỉ tính lần **Bỏ hết hạn**.

- Không có: `Tháng MM/YYYY không có món bỏ vì hết hạn.`
- Gõ sai (`13/2026`): banner vàng `Tháng không hợp lệ. Đang xem tháng hiện tại.`

### 3.5 Flow demo Phase 6

1. Mở `/login`, đăng nhập `admin@local` / `Admin@local1`.
2. Thêm 3 món mẫu ở 3.1, nhưng cho Sữa tươi hạn **hôm qua**.
3. Dashboard: thẻ Đã hết hạn = 1, bảng cảnh báo có Sữa tươi.
4. Kho → Sữa tươi → Điều chỉnh → Tiêu dùng `1`. Tồn `1 hộp`.
5. Hạn dùng → **Bỏ hết hạn** → tích xác nhận → Lưu. Tồn `0`.
6. Đi chợ: Sữa tươi ở Cần mua → Đã mua → nhập `2` và hạn mới (ví dụ 10 ngày tới) → Nhập kho. Tồn `2 hộp`, hạn mới, badge Còn hạn.
7. Báo cáo: `Sữa tươi · 1 · 1 hộp`.
8. Kho → Sửa tên/ghi chú một món; xóa món thử.
9. Đăng ký tài khoản mới → login → trang chờ gán vai. Chủ hộ vào Thành viên, gán **Thành viên hộ**. Người đó vào lại kho, tick đi chợ được, không thêm món được.
10. `Ctrl+C`, `mvn spring-boot:run` lại: kho và tài khoản vẫn còn. Đăng nhập lại qua form.

### 3.6 Lỗi

- Chưa đăng nhập gọi API kho: `401` `{ "code": "UNAUTHENTICATED", ... }`.
- Sai mật khẩu: `401` `AUTH_FAILED`, câu `Email hoặc mật khẩu không đúng.`
- PENDING / Thành viên gọi API Chủ hộ: `403` `FORBIDDEN`.
- POST/PUT/PATCH/DELETE thiếu CSRF: `403` `CSRF`.
- Món không tồn tại: API trả `404` JSON `{ "code": "NOT_FOUND", ... }`; React hiện banner đỏ.
- Mất kết nối API: React hiện `Không kết nối được máy chủ. Kiểm tra API cổng 8080.`
- Lỗi đọc/ghi SQLite: API `500` `STORAGE`; stack trace chỉ nằm trong log terminal.

---

## 4. Console (Phase 4)

Vẫn dùng được, chung `data/pantry.db`:

```bash
cd ~/Documents/twinstack-lab/java
mvn -q compile exec:java
```

```text
PantryKeep
1. Thêm món
2. Xem kho
3. Xem hạn dùng (3 ngày)
4. Điều chỉnh tồn
5. Đi chợ
6. Báo cáo hao hụt
0. Thoát
Chọn:
```

- Thêm món: gõ lần lượt từng ô, nhóm / vị trí / đơn vị chọn bằng **số**.
- Điều chỉnh tồn: chọn số món → `1` Tiêu dùng, `2` Nhập thêm, `3` Kiểm kê, `4` Bỏ hết hạn (xác nhận gõ `có`).
- Đi chợ: menu con `1` xem, `2` tick / bỏ tick, `3` nhập kho, `0` quay lại.
- Báo cáo: Enter = tháng hiện tại, hoặc gõ `12/2026`.
- Tắt: gõ `0` (hoặc `Ctrl+C`).

Quy tắc nghiệp vụ và câu báo lỗi giống hệt web — cùng gọi `ItemStore`.

---

## 5. Xóa kho để chạy lại từ đầu

Tắt web / console trước, rồi:

```bash
cd ~/Documents/twinstack-lab/java
rm -rf data
```

Lần bật sau tạo lại `data/pantry.db` trống và seed lại `admin@local`.

---

## 6. Mock UI (HTML tĩnh)

`docs/vi/mockups/*.html` và `docs/vi/mockups/shop/*.html` là bản vẽ giao diện, **không** đọc `data/pantry.db`. Web Phase 5 dựng theo mockup hộ; UI shop theo mockup shop.

```bash
open ~/Documents/twinstack-lab/java/docs/vi/mockups/index.html
```

---

## 7. Lệnh — một trang

```bash
# kiểm tra
java -version && mvn -version          # phải là 25

# API
cd ~/Documents/twinstack-lab/java
mvn spring-boot:run                    # http://localhost:8080 , tắt: Ctrl+C

# React (terminal khác)
cd ~/Documents/twinstack-lab/java/web
pnpm install && pnpm dev               # http://localhost:5173 , tắt: Ctrl+C

# console
cd ~/Documents/twinstack-lab/java
mvn -q compile exec:java               # 0 để tắt

# Super admin: xem nhóm / tạo chủ
mvn -q compile exec:java -Dexec.mainClass=com.twinstack.pantrykeep.SuperAdminApp \
  -Dexec.args="list --super-email super@local --super-password Super@local1"
mvn -q compile exec:java -Dexec.mainClass=com.twinstack.pantrykeep.SuperAdminApp \
  -Dexec.args="create-household --super-password Super@local1 --group-name 'Hộ Lan' --owner-name Lan --email lan@local --password MatKhau12"
mvn -q compile exec:java -Dexec.mainClass=com.twinstack.pantrykeep.SuperAdminApp \
  -Dexec.args="create-shop --super-password Super@local1 --group-name 'Shop Minh' --owner-name Minh --email minh.shop@local --password MatKhau12"
# không truyền lệnh thì vào menu tương tác

# Seed dữ liệu demo cho từng menu Chủ hộ / Admin shop (idempotent, không xóa kho cũ)
# Thành viên demo: member@local / Member@local1 ; shop.member@local / ShopMember@local1
mvn -q compile exec:java -Dexec.mainClass=com.twinstack.pantrykeep.DemoSeedApp

# test
mvn test
cd web && pnpm build

# jar
mvn -q package -DskipTests && java -jar target/pantry-keep-0.5.0-SNAPSHOT.jar

# deploy prod: xem docs/prod-deploy.md

# xóa dữ liệu (app đã tắt)
rm -rf ~/Documents/twinstack-lab/java/data
```

---

## 8. Test

```bash
cd ~/Documents/twinstack-lab/java
mvn test
```

Kỳ vọng cuối output:

```text
Tests run: 69, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| File test | Kiểm tra gì |
|-----------|-------------|
| `ItemTest` (12) | tên trống / quá 80, số âm, quá 3 số lẻ, ngưỡng, số đề xuất đi chợ |
| `ExpiryCalculatorTest` (7) | hết hạn, sắp hết hạn (hôm nay đến +3), còn hạn, tồn 0 không cảnh báo |
| `StockMovementTest` (4) | biến động 0 bị chặn, lý do quá 200 |
| `ShoppingItemTest` (3) | dòng mới OPEN, tick rồi bỏ tick |
| `ItemStoreTest` (19) | tiêu dùng, vượt tồn, nhập, kiểm kê, bỏ hết hạn, đi chợ (hạn mới sau bỏ), báo cáo, mở lại DB |
| `UserTest` (3) | email thường, mật khẩu ngắn, đăng ký bắt đầu PENDING |
| `ApiFlowTest` (17) | JSON `/api/v1` với mock Chủ hộ + CSRF: tạo/sửa/xóa món, lọc, tồn, bỏ hết hạn, đi chợ (hạn mới), báo cáo, 404 HTML cũ, CORS |
| `ApiAuthTest` (6) | 401 khi chưa login, login seed, sai mật khẩu, PENDING 403, Thành viên không tạo món, POST thiếu CSRF |

`ApiFlowTest` / `ApiAuthTest` dùng `@SpringBootTest` + `@AutoConfigureMockMvc`: Spring khởi động thật nhưng **không mở cổng 8080**; MockMvc gọi thẳng vào DispatcherServlet. File DB trỏ sang thư mục tạm qua `@DynamicPropertySource`, **không** đụng `data/pantry.db`.

Chạy một file / một test:

```bash
mvn test -Dtest=ApiFlowTest
mvn test -Dtest=ItemStoreTest#consumeOverStockIsRejectedAndNothingChanges
```

Test fail: Maven in `FAILURE`, tên test, dòng `expected: <...> but was: <...>`. Báo cáo chi tiết trong `target/surefire-reports/`.
