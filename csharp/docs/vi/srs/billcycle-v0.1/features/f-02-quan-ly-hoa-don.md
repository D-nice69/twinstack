## F-02 Quản lý hóa đơn định kỳ

### F-02.1 Description

**Feature Name:** Quản lý hóa đơn định kỳ

**Priority:** High

**Brief Description:**
Chủ tài khoản tạo/sửa hóa đơn tiền nhà, internet, Netflix. Hệ thống tính `nextDueDate` từ cycle và dueDay. Tiền lưu `decimal` VND.

**User Story:**
**As a** Chủ tài khoản, **I want to** ghi Internet 250.000 ₫ hạn ngày 15 **so that** tôi không quên kỳ thanh toán.

**Feature Scope:**
**In Scope:**
- Tạo, sửa, danh sách
- Tính nextDueDate

**Out of Scope:**
- Thanh toán thật
- Người xem sửa hóa đơn

**Related Use Cases:**
- UC-05

---

### F-02.2 Stimulus/Response Sequences

**Sequence 1: Tạo Internet VNPT**

| Step | Actor/Action | System Response |
|------|--------------|-----------------|
| 1 | Mở `/bills/new` | Form trống |
| 2 | Lưu Internet VNPT 250000 MONTHLY 15 | Tính nextDueDate, lưu ACTIVE |
| 3 | Mở `/bills` | Dòng Internet hiện 250.000 ₫ |

**Error Handling:**

| Step | Actor/Action | System Response | Error Condition |
|------|--------------|-----------------|------------------|
| 1 | amount = 0 | `Số tiền phải là số nguyên VND lớn hơn 0.` | amount ≤ 0 |
| 2 | dueDay = 31 | `Ngày đến hạn tháng phải từ 1 đến 28.` | ngoài miền |

---

### F-02.3 Functional Requirements

| Req ID | Requirement Description | Priority | Status |
|--------|------------------------|----------|--------|
| FR-02-01 | Tạo bill và tính nextDueDate | High | Draft |
| FR-02-02 | Sửa bill ACTIVE/PAUSED | High | Draft |
| FR-02-03 | VIEWER không tạo/sửa | High | Draft |

**FR-02-01: Tạo bill**

**Description:**
Khi OWNER lưu form hợp lệ, hệ thống lưu bill ACTIVE và tính nextDueDate là kỳ gần nhất chưa qua theo `Asia/Ho_Chi_Minh`.

**Acceptance Criteria:**
- Hôm nay 19/12/2026, dueDay 15 MONTHLY → nextDueDate 15/01/2027
- Hôm nay 19/12/2026, dueDay 20 MONTHLY → nextDueDate 20/12/2026
- Hôm nay 19/12/2026, YEARLY dueDay 10 dueMonth 3 → nextDueDate 10/03/2027
- Tên trùng với bill ACTIVE hoặc PAUSED bị từ chối; trùng với bill CANCELLED thì được

**Error Handling:**
- Field sai: không lưu

---

**Data Requirements:**

**Input Data:**

| Data Element | Type | Required | Validation Rules |
|--------------|------|----------|------------------|
| name | string | Yes | 1–80, unique theo BR-05-04 |
| amount | decimal | Yes | VND nguyên > 0 |
| cycle | enum | Yes | WEEKLY/MONTHLY/YEARLY |
| dueDay | int | Yes | theo cycle |
| dueMonth | int | Khi YEARLY | 1–12 |

**Output Data:**

| Data Element | Type | Description |
|--------------|------|-------------|
| nextDueDate | date | kỳ tới |

---

**User Interface Requirements:**

**Screens/Pages:**
- `/bills`, `/bills/new`, `/bills/{id}/edit`

**Key UI Elements:**
- Form tiền VND, chu kỳ, ngày đến hạn

**UI Reference:** `docs/vi/mockups/bill-form.html`

---

**Dependencies:**

**Internal Dependencies:**
- F-01
- F-03 đọc nextDueDate

**External Dependencies:**
- Không

---

**Assumptions:**
- dueDay tháng 1–28
