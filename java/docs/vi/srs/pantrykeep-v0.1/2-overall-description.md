## 2. Overall Description

### 2.1 Product Perspective

**Product Context:**
PantryKeep là ứng dụng web độc lập trong thư mục `java/`, chạy trên máy cá nhân, phục vụ một hộ.

**System Relationships:**
- Trình duyệt người dùng gửi HTTP tới PantryKeep trên `localhost`
- PantryKeep đọc/ghi file SQLite `data/pantry.db`
- Google Identity nhận yêu cầu OAuth khi người dùng chọn **Đăng nhập bằng Google**

**Context Diagram:**

```mermaid
graph TB
    ChuHo((ChuHo))
    ThanhVien((ThanhVien))
    Google[GoogleIdentity]
    Browser[TrinhDuyet]
    subgraph PantryKeepSystem[PantryKeep]
        App[PantryKeepWeb]
        Db[(SQLite pantry.db)]
    end
    ChuHo --> Browser
    ThanhVien --> Browser
    Browser --> App
    App --> Db
    App --> Google
```

### 2.2 User Classes and Characteristics

| User Class | Description | Characteristics | Priority |
|------------|-------------|-----------------|----------|
| Chủ hộ (`HOUSEHOLD_OWNER`) | Người quản lý kho của một hộ. Account seed `admin@local` thuộc lớp này | Biết thêm món, hạn dùng, ngưỡng tồn; dùng hằng ngày | Primary |
| Thành viên hộ (`HOUSEHOLD_MEMBER`) | Người trong cùng hộ, chỉ xem | Cần xem còn gì trong tủ và tick đã mua | Primary |
| Tài khoản chờ vai (`PENDING`) | Người vừa đăng ký email hoặc Google, chưa được gán vai | Chỉ thấy màn hình chờ | Secondary |
| Người học / người phỏng vấn | Chạy app local để demo | Đăng nhập bằng `admin@local` | Secondary |

### 2.3 Operating Environment

**Hardware Platform:**
- Máy tính cá nhân, RAM tối thiểu 8 GB
- Ổ đĩa còn trống tối thiểu 500 MB cho JDK, Maven, SQLite

**Operating Systems:**
- macOS (máy học hiện tại, Darwin)
- Windows 11 và Ubuntu 24.04 được hỗ trợ cùng lệnh Maven nếu reviewer dùng máy khác — `[Cần xác nhận]` khi demo ngoài máy học

**Software Components:**
- JDK 25 LTS
- Apache Maven 3.10+
- Trình duyệt: Chrome, Safari, Edge bản hiện hành
- SQLite (file local, không cần server DB riêng)

### 2.4 Design and Implementation Constraints

**Technology Constraints:**
- **Programming Languages:** Java 25
- **Databases:** SQLite, file `data/pantry.db`
- **Frameworks:** Spring Boot 4.2.1, Spring Security, Spring Data JPA, Thymeleaf 3.1.7.RELEASE (bản Boot quản lý)
- **Auth libraries:** Spring Security form login + OAuth2 Client cho Google
- **Password:** hash bằng BCrypt; không lưu mật khẩu thô
- **UI:** server-side HTML tiếng Việt; mockup HTML dùng để review trước khi code Thymeleaf

**Corporate/Regulatory Policies:**
- Dữ liệu hộ gia đình ở lại máy local
- Không gửi tồn kho sang bên thứ ba
- Google chỉ nhận luồng đăng nhập OAuth (email, họ tên, subject id)

### 2.5 Assumptions and Dependencies

**Assumptions:**
- Một bản cài = một hộ
- Múi giờ nghiệp vụ là `Asia/Ho_Chi_Minh`
- Người dùng có mạng khi đăng nhập Google; đăng nhập email/mật khẩu chạy offline sau khi app đã start
- Số món trong kho ≤ 2.000
- Chủ hộ tự nhập hạn dùng; hệ thống không đọc hạn từ bao bì

**Dependencies:**
- Google Cloud OAuth Client ID / Secret — TBD khi implement F-01; thiếu credential thì nút Google hiện lỗi cấu hình rõ ràng, form email vẫn dùng được
- Cài JDK 25 trên máy học (máy hiện có JDK 21 từ Phase 0) — cần nâng trước khi chạy Spring Boot 4.2.1 với target 25
