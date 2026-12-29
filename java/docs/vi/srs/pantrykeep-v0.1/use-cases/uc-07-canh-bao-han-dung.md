# Use Case: Xem cảnh báo hạn dùng

**Use Case ID:** UC-07  
**Version:** 1.1  
**Status:** Draft

---

## 1. Use Case Overview

**Use Case Name:** Xem cảnh báo hạn dùng

**Brief Description:**
Người dùng kho mở Dashboard hoặc màn Hạn dùng trên React. API liệt kê món cùng catalog có hạn trong 3 ngày tới và món đã quá hạn, theo ngày `Asia/Ho_Chi_Minh`. React không tự tính trạng thái hạn.

**Actor(s):**
- **Primary Actor:** Chủ hộ, Admin shop
- **Secondary Actor(s):** Thành viên hộ, Thành viên shop

**Priority:** High

**Preconditions:**
- Actor đã đăng nhập với vai dùng được kho hộ hoặc shop

**Postconditions:**
- Danh sách cảnh báo khớp hạn dùng hiện tại
- Không đổi dữ liệu kho

**Trigger:**
Actor mở `/dashboard` hoặc `/expiry`.

---

## 2. Main Success Scenario (Basic Flow)

1. Actor mở Dashboard
2. React `GET /api/v1/dashboard`
3. API lấy ngày hôm nay theo `Asia/Ho_Chi_Minh` và trả số món Sắp hết hạn, Đã hết hạn, Cần đi chợ, kèm danh sách cảnh báo
4. React hiện ba thẻ và bảng; món `expiryDate = null` và quantity = 0 không vào cảnh báo
5. Actor mở một dòng để xem vị trí và tồn
6. Use case kết thúc thành công

---

## 3. Alternative Flows

### 3.1 Alternative Flow A: Không có món cảnh báo
**Condition:** Không món nào SOON hoặc EXPIRED

**Steps:**
1. React hiện `Không có món sắp hết hạn hoặc đã hết hạn.`
2. Use case kết thúc

### 3.2 Alternative Flow B: Chủ hộ bỏ món hết hạn
**Condition:** Chủ hộ nhấn **Bỏ hết hạn** từ dòng EXPIRED

**Steps:**
1. React chuyển sang UC-06 Alternative C
2. Sau khi lưu, dòng biến mất khỏi danh sách vì quantity = 0

---

## 4. Exception Flows (Error Handling)

### 4.1 Exception A: PENDING mở dashboard
**Condition:** `role = PENDING`

**Steps:**
1. API trả 403 cho `/api/v1/dashboard`
2. React chuyển `/pending`
3. Không trả dữ liệu kho

---

## 5. Business Rules

| Rule ID | Description |
|---------|-------------|
| BR-07-01 | `SOON` khi `expiryDate` ≥ hôm nay và ≤ hôm nay + 3 ngày |
| BR-07-02 | `EXPIRED` khi `expiryDate` < hôm nay |
| BR-07-03 | Món quantity = 0 không vào cảnh báo |
| BR-07-04 | Thành viên xem cảnh báo; chỉ Chủ hộ bỏ món hết hạn |

---

## 6. Functional Requirements

| Req ID | Requirement Description |
|--------|--------------------------|
| FR-04-01 | Khi Chủ hộ hoặc Thành viên mở dashboard, hệ thống hiện đúng món SOON và EXPIRED theo ngày Việt Nam |
| FR-04-02 | Khi không có món cảnh báo, UI hiện empty state tiếng Việt |

---

## 7. Data Requirements

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| today | date | Yes | server lấy theo `Asia/Ho_Chi_Minh` |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| soonItems | list | Món sắp hết hạn |
| expiredItems | list | Món đã hết hạn |

---

## 8. User Interface Requirements

**Screen/Page:** Dashboard (`/dashboard`), Hạn dùng (`/expiry`)

**Key UI Elements:**
- Thẻ số lượng sắp hết hạn / đã hết hạn / cần đi chợ
- Bảng món kèm badge chữ
- Nút Bỏ hết hạn (Chủ hộ)

**UI Reference:** `docs/vi/mockups/dashboard.html`, `docs/vi/mockups/expiry.html`

---

## 9. Related Use Cases

| Use Case ID | Relationship | Description |
|-------------|--------------|-------------|
| UC-05 | includes | Cảnh báo đọc từ danh sách món |
| UC-06 | extends | Chủ hộ bỏ món hết hạn |

---

## 10. Notes

Ví dụ ngày 19/12/2026: sữa hạn 22/12/2026 là SOON; sữa hạn 18/12/2026 là EXPIRED.
