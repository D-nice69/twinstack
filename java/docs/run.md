# Lệnh chạy PantryKeep (Java)

Phase 5: app chạy trên **trình duyệt** (Spring Boot + Thymeleaf), chưa có đăng nhập. Console Phase 4 vẫn chạy được. Cả hai dùng chung file `data/pantry.db`.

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

## 2. Bật web (Phase 5)

```bash
cd ~/Documents/twinstack-lab/java
mvn spring-boot:run
```

Chờ dòng `Started PantryKeepApplication in ... seconds`, rồi mở: [http://localhost:8080](http://localhost:8080)

Việc xảy ra:

1. Maven biên dịch code, chạy JVM mới với class `PantryKeepApplication`
2. Spring tạo bean `ItemStore` → mở (hoặc tạo) `data/pantry.db` và các bảng
3. Tomcat nhúng nghe ở `127.0.0.1:8080` — chỉ máy mình vào được (chưa có đăng nhập)

Lần đầu Maven tải Spring Boot, Tomcat, Thymeleaf (~35 MB, cần mạng).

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
| `server.address` | `127.0.0.1` | chỉ nghe trên máy mình |
| `server.port` | `8080` | cổng web |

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

Menu trái: Dashboard · Kho · Hạn dùng · Đi chợ · Báo cáo (giống mockup `docs/vi/mockups/`).

| Màn hình | URL | Làm gì |
|----------|-----|--------|
| Dashboard | `/dashboard` (`/` tự chuyển tới) | 3 thẻ: Sắp hết hạn / Đã hết hạn / Cần đi chợ, bảng cảnh báo hạn |
| Kho | `/items` | danh sách món, lọc theo vị trí và trạng thái hạn |
| Thêm món | `/items/new` | form tên, nhóm, vị trí, đơn vị, số lượng, ngưỡng, hạn, ghi chú |
| Điều chỉnh tồn | `/items/{id}/stock` | Tiêu dùng / Nhập thêm / Kiểm kê / Bỏ hết hạn |
| Hạn dùng | `/expiry` | 2 bảng: sắp hết hạn (3 ngày), đã hết hạn + nút Bỏ hết hạn |
| Đi chợ | `/shopping` | Cần mua → bấm Đã mua → nhập số thực nhận → Nhập kho |
| Báo cáo | `/reports?month=12/2026` | hao hụt (bỏ hết hạn) theo tháng |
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
| Nhập thêm | số nhận | tồn tăng, ghi `IN` |
| Kiểm kê | **tồn thực tế** | tồn = số nhập, ghi `ADJUST` chênh lệch |
| Bỏ hết hạn | để trống | chỉ món Đã hết hạn, **phải tích ô xác nhận**, tồn về 0, ghi `DISCARD` |

Lưu xong về Kho, banner `Đã lưu Sữa tươi. Tồn mới: 1 hộp.` Tồn ≤ ngưỡng thì món tự vào Đi chợ.

| Bạn làm | Banner đỏ |
|---------|-----------|
| Tiêu dùng `3` khi còn `1` | `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).` |
| Số `0` | `Số lượng phải lớn hơn 0.` |
| Kiểm kê bằng đúng tồn | `Tồn kiểm kê trùng tồn hiện tại.` |
| Bỏ hết hạn, chưa tích xác nhận | `Hãy tích ô xác nhận trước khi bỏ món hết hạn.` |
| Bỏ món chưa hết hạn | `Chỉ bỏ món đã hết hạn.` |

Trang **Hạn dùng** có nút đỏ **Bỏ hết hạn** cạnh món đã hết hạn: mở sẵn trang điều chỉnh với loại Bỏ hết hạn.

### 3.3 Đi chợ

- **Cần mua**: món tồn ≤ ngưỡng, kèm số đề xuất. Bấm **Đã mua** — tồn **chưa** đổi.
- **Đã mua, chờ nhập kho**: ô số lượng điền sẵn số đề xuất, sửa thành số thực nhận → **Nhập kho**. Tồn tăng, ghi `IN`, dòng đóng.
- **Bỏ tick**: dòng quay lại Cần mua.
- Nhập kho để trống: `Số lượng thực nhận không được để trống.`

### 3.4 Báo cáo

Mặc định tháng hiện tại. Gõ `11/2026` → **Xem**. Chỉ tính lần **Bỏ hết hạn**.

- Không có: `Tháng MM/YYYY không có món bỏ vì hết hạn.`
- Gõ sai (`13/2026`): banner vàng `Tháng không hợp lệ. Đang xem tháng hiện tại.`

### 3.5 Flow demo Phase 5

1. Thêm 3 món mẫu ở 3.1, nhưng cho Sữa tươi hạn **hôm qua**.
2. Dashboard: thẻ Đã hết hạn = 1, bảng cảnh báo có Sữa tươi.
3. Kho → Sữa tươi → Điều chỉnh → Tiêu dùng `1`. Tồn `1 hộp`.
4. Đi chợ: Sữa tươi ở Cần mua → Đã mua → nhập `2` → Nhập kho. Tồn `3 hộp`.
5. Hạn dùng → **Bỏ hết hạn** → tích xác nhận → Lưu. Tồn `0`.
6. Báo cáo: `Sữa tươi · 1 · 3 hộp`.
7. `Ctrl+C`, `mvn spring-boot:run` lại: mọi thứ vẫn còn.

### 3.6 Trang lỗi

- URL sai, món không tồn tại → trang **Không tìm thấy** (404).
- Lỗi đọc/ghi SQLite → trang **Có lỗi xảy ra** với câu tiếng Việt; stack trace chỉ nằm trong log terminal, không hiện ra trình duyệt.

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

Lần bật sau tạo lại `data/pantry.db` trống.

---

## 6. Mock UI (HTML tĩnh)

`docs/vi/mockups/*.html` là bản vẽ giao diện, **không** đọc `data/pantry.db`. Web Phase 5 dựng theo các mockup này.

```bash
open ~/Documents/twinstack-lab/java/docs/vi/mockups/index.html
```

---

## 7. Lệnh — một trang

```bash
# kiểm tra
java -version && mvn -version          # phải là 25

# web
cd ~/Documents/twinstack-lab/java
mvn spring-boot:run                    # http://localhost:8080 , tắt: Ctrl+C

# console
mvn -q compile exec:java               # 0 để tắt

# test
mvn test

# jar
mvn -q package -DskipTests && java -jar target/pantry-keep-0.5.0-SNAPSHOT.jar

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
Tests run: 58, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| File test | Kiểm tra gì |
|-----------|-------------|
| `ItemTest` (12) | tên trống / quá 80, số âm, quá 3 số lẻ, ngưỡng, số đề xuất đi chợ |
| `ExpiryCalculatorTest` (7) | hết hạn, sắp hết hạn (hôm nay đến +3), còn hạn, tồn 0 không cảnh báo |
| `StockMovementTest` (4) | biến động 0 bị chặn, lý do quá 200 |
| `ShoppingItemTest` (3) | dòng mới OPEN, tick rồi bỏ tick |
| `ItemStoreTest` (18) | tiêu dùng, vượt tồn, nhập, kiểm kê, bỏ hết hạn, đi chợ, báo cáo, mở lại DB |
| `WebFlowTest` (14) | **Phase 5**: bật cả app Spring, gửi request giả (MockMvc) vào từng màn hình |

`WebFlowTest` dùng `@SpringBootTest` + `@AutoConfigureMockMvc`: Spring khởi động thật (controller, Thymeleaf, `ItemStore`) nhưng **không mở cổng 8080**; MockMvc gọi thẳng vào DispatcherServlet. File DB trỏ sang thư mục tạm qua `@DynamicPropertySource`, **không** đụng `data/pantry.db`.

Chạy một file / một test:

```bash
mvn test -Dtest=WebFlowTest
mvn test -Dtest=ItemStoreTest#consumeOverStockIsRejectedAndNothingChanges
```

Test fail: Maven in `FAILURE`, tên test, dòng `expected: <...> but was: <...>`. Báo cáo chi tiết trong `target/surefire-reports/`.
