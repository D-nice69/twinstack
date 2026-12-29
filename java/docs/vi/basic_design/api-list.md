# API List: PantryKeep

**Source Requirements:** SRS Section 4, Section 6.2, Section 7.3 (v0.3-draft)

---

## 1. API Overview

**Base URL:** `http://localhost:8080/api/v1`

**API Version:** `v1`

**Protocol:** `HTTP` (local)

**Authentication:** Session cookie HttpOnly (Phase 6). Đợt implement hiện tại: không bắt session, chỉ local.

**Content Type:** `application/json; charset=UTF-8`

**Source Requirements:**
- SRS Section 4: F-01…F-07
- SRS Section 6.2: hợp đồng JSON
- SRS Section 7.3: CORS, CSRF khi có auth

---

## 2. Authentication

**Method:** Session cookie + CSRF (Phase 6). CORS origin `http://localhost:5173`, `credentials: include`.

**How to Authenticate (Phase 6):**
1. `GET /api/v1/auth/csrf`
2. `POST /api/v1/auth/login` với JSON email/password
3. Các request sau gửi cookie + header CSRF

**Đợt này:** bỏ bước 1–2; React gọi thẳng API kho.

**Example (Phase 6):**
```http
Cookie: JSESSIONID=...
X-XSRF-TOKEN: ...
```

**Token Expiration:** session 8 giờ không thao tác (SRS BR-01-04)

---

## 3. Endpoint Summary

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| `GET` | `/api/v1/auth/csrf` | Lấy CSRF | Không — Phase 6 |
| `POST` | `/api/v1/auth/login` | Đăng nhập email | Không — Phase 6 |
| `POST` | `/api/v1/auth/logout` | Đăng xuất | Có — Phase 6 |
| `GET` | `/api/v1/auth/me` | User hiện tại | Có — Phase 6 |
| `PUT` | `/api/v1/auth/password` | Đổi mật khẩu của chính mình | Có — cần mật khẩu hiện tại |
| `POST` | `/api/v1/auth/register` | Đăng ký | Không — Phase 6 |
| `GET` | `/api/v1/dashboard` | Thẻ + cảnh báo | Có (sau Phase 6) |
| `GET` | `/api/v1/items` | Danh sách kho theo catalog của vai | Có |
| `POST` | `/api/v1/items` | Tạo món; shop gửi giá | Chủ hộ, Admin shop |
| `GET` | `/api/v1/items/{id}` | Chi tiết món | Có, cùng catalog |
| `PUT` | `/api/v1/items/{id}` | Sửa món | Chủ hộ, Admin shop |
| `DELETE` | `/api/v1/items/{id}` | Xóa món | Chủ hộ, Admin shop |
| `POST` | `/api/v1/items/{id}/stock` | Điều chỉnh tồn; shop DISCARD nhận `amount` | Chủ hộ, Admin shop |
| `POST` | `/api/v1/items/{id}/sell` | Bán, snapshot giá | Admin shop |
| `GET` | `/api/v1/expiry` | Sắp hết / đã hết | Có, theo catalog |
| `GET` | `/api/v1/shopping` | Danh sách đi chợ | Có, theo catalog |
| `POST` | `/api/v1/shopping/{id}/purchased` | Tick / bỏ tick | Có |
| `POST` | `/api/v1/shopping/{id}/receive` | Nhập kho; gửi `expiryDate` khi hàng mới | Chủ hộ, Admin shop |
| `POST` | `/api/v1/shopping` | Thêm tay | Chủ hộ, Admin shop |
| `GET` | `/api/v1/reports/waste` | Hao hụt tháng hộ | Chủ hộ |
| `GET` | `/api/v1/reports/shop-month` | Báo cáo tháng shop | Admin shop, Thành viên shop |
| `GET` | `/api/v1/members` | Thành viên | Chủ hộ, Admin shop |
| `POST` | `/api/v1/members` | Thêm thành viên | Chủ hộ, Admin shop |
| `PUT` | `/api/v1/members/{id}` | Sửa tên, email, mật khẩu thành viên | Chủ hộ; không đổi email `admin@local` |
| `PUT` | `/api/v1/members/{id}/role` | Gán vai trong nhóm | Chủ hộ hoặc Admin shop; không đổi vai seed |
| `PATCH` | `/api/v1/members/{id}/status` | Khóa / mở | Chủ hộ, Admin shop |

---

## 4. Pagination

**Query Parameters:**
- `page`: trang, mặc định 1
- `size`: mặc định 50, tối đa 50 (SRS NFR-02)

**Response Format:**
```json
{
  "data": [],
  "pagination": { "page": 1, "size": 50, "total": 0, "totalPages": 0 }
}
```

Đợt implement: `GET /items` nhận `page`/`size`; các list khác trả mảng đủ dùng cho một hộ.

---

## 5. Filtering and Sorting

**Query Parameters (`GET /items`):**
- `location`: `TU_LANH` \| `TU_DONG` \| `KE_BEP` \| `KHO`
- `expiry`: `NONE` \| `FRESH` \| `SOON` \| `EXPIRED`

**Sort:** mới tạo trước (giống `allNewestFirst`).

**Reports:** `month=MM/YYYY`

---

## 6. OpenAPI / Specification Reference

**Location:** TBD — chưa generate OpenAPI

**Note:** Chi tiết endpoint đợt này: [`api-detail.md`](api-detail.md)

---

## 7. Notes

**API Versioning Strategy:** prefix `/api/v1`

**Deprecation Policy:** TBD khi có v2

**Testing:** MockMvc trong `src/test/java/.../api/`
