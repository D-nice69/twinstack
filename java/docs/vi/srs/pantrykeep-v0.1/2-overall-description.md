## 2. Overall Description

### 2.1 Product Perspective

**Product Context:**
PantryKeep là ứng dụng web local trong thư mục `java/`. v0.3 giữ kho hộ và thêm kho shop. Hộ không bán hàng. Shop bán được mọi món.

**System Relationships:**
- Trình duyệt mở UI React tại `http://localhost:5173`
- React gọi JSON `http://localhost:8080/api/v1/**` với `credentials: "include"`
- Spring Boot đọc/ghi file SQLite `data/pantry.db`
- Google Identity nhận yêu cầu OAuth khi người dùng chọn **Đăng nhập bằng Google**; callback về Spring rồi redirect về React
- Sau đăng nhập, React chọn bộ màn theo `user.role`: nhóm hộ hoặc nhóm shop

**Context Diagram:**

```mermaid
graph TB
    ChuHo((ChuHo))
    ThanhVienHo((ThanhVienHo))
    AdminShop((AdminShop))
    ThanhVienShop((ThanhVienShop))
    Google[GoogleIdentity]
    Browser[TrinhDuyet]
    subgraph PantryKeepSystem[PantryKeep]
        Ui[ReactSpa_5173]
        Api[SpringApi_8080]
        Db[(SQLite pantry.db)]
    end
    ChuHo --> Browser
    ThanhVienHo --> Browser
    AdminShop --> Browser
    ThanhVienShop --> Browser
    Browser --> Ui
    Ui -->|"JSON cookie CSRF"| Api
    Api --> Db
    Api --> Google
    Google -->|"callback"| Api
    Api -->|"redirect sau OAuth"| Ui
```

**Tách tầng (bắt buộc khi code):**

| Tầng | Thư mục | Được làm | Không được làm |
|------|---------|----------|----------------|
| Frontend | `java/web/` | Route, form, gọi `fetch`, hiện lỗi, i18n UI | Trừ tồn, tính hạn, tính tiền bán, ghi SQLite |
| API controller | `.../api/` | Nhận JSON, kiểm tra quyền, gọi service, trả DTO | Quy tắc CONSUME / SELL / DISCARD / shopping |
| Application service | `.../application/` | Điều phối use case, transaction | Biết HTTP hay React |
| Domain | `.../domain/` | Quy tắc món, tồn, hạn, đi chợ, bán, giá | Import Spring MVC hay React |
| Persistence | `.../persistence/` | SQLite | Quyết định nghiệp vụ |

UI sản phẩm là React. API `/api/v1` là nguồn sự thật cho UI.

### 2.2 User Classes and Characteristics

| User Class | Description | Characteristics | Priority |
|------------|-------------|-----------------|----------|
| Chủ hộ (`HOUSEHOLD_OWNER`) | Quản lý kho nhà. Seed `admin@local` | Thêm món, hạn, ngưỡng, điều chỉnh tồn, báo cáo hao hụt hộ. UI và luồng như v0.2. Không bán | Primary |
| Thành viên hộ (`HOUSEHOLD_MEMBER`) | Người trong hộ | Xem kho nhà, tick đi chợ. Không sửa tồn. UI như v0.2 | Primary |
| Admin shop (`SHOP_ADMIN`) | Người bán / quản lý shop. Seed đề xuất `shop.admin@local` — `[Cần xác nhận]` mật khẩu | CRUD món shop kèm giá, bán, tiêu dùng, hao hụt, báo cáo tháng shop, gán vai shop | Primary |
| Thành viên shop (`SHOP_MEMBER`) | Người trong shop chỉ xem | Xem kho shop, giá vốn, giá bán, hạn, báo cáo tháng. Không bán, không sửa tồn | Primary |
| Tài khoản chờ vai (`PENDING`) | Vừa đăng ký, chưa gán vai | Chỉ thấy màn hình chờ | Secondary |
| Người học / người phỏng vấn | Chạy app local để demo | Đăng nhập seed hộ hoặc seed shop | Secondary |

### 2.3 Operating Environment

**Hardware Platform:**
- Máy tính cá nhân, RAM tối thiểu 8 GB
- Ổ đĩa còn trống tối thiểu 1 GB (JDK, Maven, Node, SQLite)

**Operating Systems:**
- macOS (máy học hiện tại, Darwin)
- Windows 11 và Ubuntu 24.04 được hỗ trợ cùng lệnh Maven và npm nếu reviewer dùng máy khác — `[Cần xác nhận]` khi demo ngoài máy học

**Software Components:**
- JDK 25 LTS
- Apache Maven 3.10+
- Node.js LTS (bản đang được Vite hỗ trợ lúc scaffold) và npm
- Trình duyệt: Chrome, Safari, Edge bản hiện hành
- SQLite (file local, không cần server DB riêng)

### 2.4 Design and Implementation Constraints

**Technology Constraints:**
- **Programming Languages:** Java 25 (API); TypeScript (UI)
- **Databases:** SQLite, file `data/pantry.db`
- **Frameworks backend:** Spring Boot 4.2.1, Spring Security, JDBC hiện có; schema mới bằng `CREATE TABLE IF NOT EXISTS` hoặc cột thêm tương thích file cũ
- **Frameworks frontend:** React 19.x, TypeScript, Vite, React Router; thư mục `java/web/`
- **Auth:** session cookie `HttpOnly` + CSRF; React không lưu mật khẩu hay token phiên
- **Password:** hash bằng BCrypt; không lưu mật khẩu thô
- **UI:** SPA tiếng Việt; mockup hộ giữ; mockup shop tại `docs/vi/mockups/shop/`
- **Hai cổng:** UI `5173`, API `8080`; CORS chỉ cho origin `http://localhost:5173`
- **Tiền:** VND, số nguyên đồng; giá trống lưu `0`

**Corporate/Regulatory Policies:**
- Dữ liệu hộ và shop ở lại máy local
- Không gửi tồn kho sang bên thứ ba
- Google chỉ nhận luồng đăng nhập OAuth (email, họ tên, subject id)
- v0.3 chưa xuất hóa đơn; giá lưu để báo cáo nội bộ

### 2.5 Assumptions and Dependencies

**Assumptions:**
- Một bản cài = một hộ + một shop
- Món hộ và món shop không dùng chung dòng `Item`; `item.catalog` tách hai kho
- Múi giờ nghiệp vụ là `Asia/Ho_Chi_Minh`
- Người dùng có mạng khi đăng nhập Google; đăng nhập email/mật khẩu chạy offline sau khi cả hai process đã start
- Số món mỗi kho ≤ 2.000
- Chủ hộ / Admin shop tự nhập hạn dùng; hệ thống không đọc hạn từ bao bì
- `localhost:5173` và `localhost:8080` cùng site nên cookie `SameSite=Lax` gửi được khi `fetch` có `credentials: "include"`
- Vai hộ không mở được API/màn shop; vai shop không mở được kho hộ

**Dependencies:**
- Google Cloud OAuth Client ID / Secret — TBD khi implement F-01; thiếu credential thì nút Google hiện lỗi cấu hình rõ ràng, form email vẫn dùng được
- CORS và CSRF cấu hình khớp origin React; sai origin thì API từ chối, UI hiện lỗi kết nối
