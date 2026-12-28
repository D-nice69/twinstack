# Lệnh chạy PantryKeep (Java)

App Phase 4 chạy trên **terminal**, chưa có web thật. Dữ liệu lưu file `data/pantry.db`. Phase 4 thêm unit test (mục 8).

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

Kỳ vọng: Java 21 (Temurin), Maven chạy được.  
Nếu `command not found`: xem [`phase-0.md`](phase-0.md) bước PATH, rồi `source ~/.zshrc`.

---

## 2. Bật project

```bash
cd ~/Documents/twinstack-lab/java
mvn -q compile exec:java
```

Việc xảy ra:

1. Maven biên dịch `src/main/java/...`
2. Mở (hoặc tạo) `data/pantry.db` và các bảng `items`, `stock_movements`, `shopping_items`
3. Hiện menu PantryKeep, chờ bạn gõ số

Lần đầu có thể tải thư viện `sqlite-jdbc` (cần mạng).

Chỉ biên dịch, chưa chạy:

```bash
mvn -q compile
```

---

## 3. Tắt project

Cách đúng: trên menu gõ

```text
0
```

App in `Tạm biệt.`, đóng kết nối SQLite, trả lại dấu nhắc terminal.

Cách khác:

| Cách | Khi nào dùng |
|------|----------------|
| Gõ `0` | Tắt bình thường |
| `Ctrl+C` | App treo hoặc muốn dừng ngay |
| Đóng cửa sổ terminal | Dừng process; dữ liệu đã lưu vẫn còn trong `data/pantry.db` |

Tắt app **không** xóa món. Lần bật sau chọn `2` vẫn thấy kho.

---

## 4. Flow chạy app

Sau khi menu hiện:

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

### 4.1 Thêm món — chọn `1`

Gõ lần lượt, mỗi ô Enter một lần:

| Hỏi | Ví dụ Sữa tươi | Ví dụ Trứng gà | Ví dụ Gạo |
|-----|----------------|----------------|-----------|
| Tên | `Sữa tươi` | `Trứng gà` | `Gạo` |
| Nhóm | `2` Đồ uống | `1` Thực phẩm | `1` Thực phẩm |
| Vị trí | `1` Tủ lạnh | `3` Kệ bếp | `4` Kho |
| Đơn vị | `2` hộp | `1` cái | `4` g |
| Số lượng | `2` | `10` | `5000` |
| Ngưỡng đi chợ | `1` | `4` | `1000` |
| Hạn dùng | `22/12/2026` | `28/12/2026` | Enter (bỏ trống) |
| Ghi chú | `Ít đường` hoặc Enter | Enter | Enter |

Thành công: `Đã thêm. id=...`  
Nếu số lượng > 0, máy ghi thêm một dòng lịch sử `IN`.

Lỗi thường gặp (app **không** tắt, menu hiện lại):

| Bạn nhập | Máy báo |
|----------|---------|
| Tên để trống | `Tên món không được để trống.` |
| Số lượng `-1` | `Số lượng phải lớn hơn hoặc bằng 0.` |
| Hạn `31/02/2026` | `Hạn dùng phải là ngày hợp lệ (DD/MM/YYYY).` |
| Trùng tên + cùng vị trí | `Tên món đã tồn tại ở vị trí này.` |

Nhóm / vị trí / đơn vị gõ **số** trên menu, không gõ chữ.

### 4.2 Xem kho — chọn `2`

In từng món, mới thêm trước. Kho trống: `Kho đang trống.`

Mỗi dòng dạng:

```text
Tên | Vị trí | tồn | ngưỡng | hạn | trạng thái hạn
```

Trạng thái hạn tính theo **ngày hôm nay** (`Asia/Ho_Chi_Minh`):

| Điều kiện | Hiện |
|-----------|------|
| Không nhập hạn | Không theo dõi hạn |
| Hạn trước hôm nay | Đã hết hạn |
| Hạn từ hôm nay đến hôm nay + 3 | Sắp hết hạn |
| Hạn sau hôm nay + 3 | Còn hạn |

### 4.3 Xem hạn dùng — chọn `3`

Hai nhóm: **Sắp hết hạn (3 ngày)** và **Đã hết hạn**.  
Món không hạn hoặc tồn `0` không vào đây. Không có món: `(không có)`.

### 4.4 Điều chỉnh tồn — chọn `4`

1. Máy in danh sách món có số. Gõ số món, ví dụ `3` nếu Sữa tươi là dòng thứ 3.
2. Chọn loại:
   - `1` Tiêu dùng — nhập số dùng, tồn giảm
   - `2` Nhập thêm — nhập số nhận, tồn tăng
   - `3` Kiểm kê — nhập tồn thực tế
   - `4` Bỏ hết hạn — chỉ món **Đã hết hạn**, xác nhận `có`
3. Lý do: Enter để bỏ trống.

Ví dụ tiêu dùng sữa còn 2 hộp: chọn món → `1` → lý do `Pha cafe` → số `1`. Tồn mới `1 hộp`. Vì 1 ≤ ngưỡng 1, sữa vào danh sách đi chợ.

| Bạn nhập | Máy báo |
|----------|---------|
| Tiêu dùng `3` khi còn `1` | `Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).` |
| Số `0` hoặc âm | `Số lượng phải lớn hơn 0.` |
| Bỏ món chưa hết hạn | `Chỉ bỏ món đã hết hạn.` |
| Xác nhận bỏ khác `có` | `Đã hủy bỏ hết hạn.` |

Bỏ hết hạn đưa tồn về `0`. Món vẫn còn trong kho.

### 4.5 Đi chợ — chọn `5`

Menu con:

```text
1. Xem danh sách
2. Tick / bỏ tick đã mua
3. Nhập kho dòng đã mua
0. Quay lại menu chính
```

- Tồn ≤ ngưỡng thì món tự hiện **Cần mua**.
- Tick Đã mua **không** đổi tồn.
- Nhập kho chỉ làm được với dòng **Đã mua**, số lượng > 0. Tồn tăng, máy ghi `IN`.
- Nếu sau nhập tồn > ngưỡng, dòng đi chợ đóng.

Nhập `0`: `Số lượng nhập phải lớn hơn 0.`

### 4.6 Báo cáo hao hụt — chọn `6`

Enter để xem tháng hiện tại, hoặc gõ `12/2026`.

Chỉ tính lần **bỏ hết hạn** (`DISCARD`). Tiêu dùng không vào báo cáo.

Không có hao hụt: `Tháng MM/YYYY không có món bỏ vì hết hạn.`  
Tháng sai định dạng: `Tháng không hợp lệ. Đang xem tháng hiện tại.`

### 4.7 Flow demo Phase 3

1. Thêm 3 món mẫu ở mục 4.1.
2. Chọn `4`, tiêu dùng sữa `1` hộp. Xem kho: sữa còn `1`.
3. Chọn `5` → `1`: sữa nằm **Cần mua**, đề xuất 1 hộp.
4. `2` tick Đã mua. `3` nhập `2` hộp. Xem kho: sữa còn `3`.
5. Chọn `4`, bỏ sữa hết hạn, xác nhận `có`. Tồn sữa `0`.
6. Chọn `6`, Enter: `Sữa tươi — 1 lần — 3 hộp`.
7. Chọn `0`, bật lại app: kho, báo cáo, danh sách đi chợ vẫn còn.

### 4.8 Kiểm tra dữ liệu còn sau khi tắt

1. Thêm hoặc điều chỉnh ít nhất 1 món, chọn `2` để thấy.
2. Chọn `0` để tắt.
3. Bật lại: `mvn -q compile exec:java`
4. Chọn `2` — món vẫn còn.

---

## 5. Xóa kho để chạy lại từ đầu

Tắt app trước (`0`), rồi:

```bash
cd ~/Documents/twinstack-lab/java
rm -rf data
```

Lần bật sau tạo lại `data/pantry.db` trống.

---

## 6. Mock UI (không phải app Java)

File HTML mô phỏng flow Phase 2, dữ liệu nằm trên trình duyệt. Mock **chưa** có menu điều chỉnh tồn / đi chợ / báo cáo của app thật Phase 3.

Mở trực tiếp:

```bash
open ~/Documents/twinstack-lab/java/docs/vi/mockups/phase-2-flow.html
```

Hoặc serve rồi mở trình duyệt:

```bash
cd ~/Documents/twinstack-lab/java/docs/vi/mockups
python3 -m http.server 8765
```

Mở: [http://127.0.0.1:8765/phase-2-flow.html](http://127.0.0.1:8765/phase-2-flow.html)

Tắt server mock: trong terminal đang chạy `http.server`, nhấn `Ctrl+C`.

Mock **không** đọc `data/pantry.db`. App thật vẫn là `mvn -q compile exec:java`.

---

## 7. Lệnh tắt — một trang

```bash
# kiểm tra
java -version && mvn -version

# bật app Java
cd ~/Documents/twinstack-lab/java
mvn -q compile exec:java

# trong app: 1 thêm | 2 kho | 3 hạn | 4 tồn | 5 đi chợ | 6 báo cáo | 0 tắt

# chạy unit test
mvn test

# xóa dữ liệu (app đã tắt)
rm -rf ~/Documents/twinstack-lab/java/data
```

---

## 8. Unit test (Phase 4)

```bash
cd ~/Documents/twinstack-lab/java
mvn test
```

Kỳ vọng cuối output:

```text
Tests run: 44, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Lần đầu Maven tải JUnit 5 (cần mạng).

| File test | Kiểm tra gì |
|-----------|-------------|
| `ItemTest` | tên trống / quá 80, số âm, quá 3 số lẻ, ngưỡng, số đề xuất đi chợ |
| `ExpiryCalculatorTest` | hết hạn, sắp hết hạn (hôm nay đến +3), còn hạn, tồn 0 không cảnh báo |
| `StockMovementTest` | biến động 0 bị chặn, lý do quá 200 |
| `ShoppingItemTest` | dòng mới OPEN, tick rồi bỏ tick |
| `ItemStoreTest` | tiêu dùng, vượt tồn, nhập, kiểm kê, bỏ hết hạn, đi chợ, báo cáo, mở lại DB |

`ItemStoreTest` tạo file SQLite tạm cho từng test (`@TempDir`), tự xóa khi xong. **Không** đụng `data/pantry.db` của bạn.

Chạy một file:

```bash
mvn test -Dtest=ItemStoreTest
```

Chạy một test:

```bash
mvn test -Dtest=ItemStoreTest#consumeOverStockIsRejectedAndNothingChanges
```

Test fail: Maven in `FAILURE`, tên test, dòng `expected: <...> but was: <...>`. Báo cáo chi tiết nằm trong `target/surefire-reports/`.
