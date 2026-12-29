# Use Case: Mở mã VietQR để trả

**Use Case ID:** UC-12  
**Version:** 1.0  
**Status:** Draft

## 1. Overview

**Actor:** Chủ tài khoản  
**Priority:** Medium  
**Feature:** [F-14](../features/f-14-ma-vietqr.md)

**Preconditions:** Kỳ `UNPAID`, có số tiền chính xác; bill đã gắn người nhận.

**Postconditions:** Không đổi dữ liệu.

**Trigger:** Nhấn **Mã QR** trên dòng đến hạn.

## 2. Main Success Scenario

1. Chủ tài khoản nhấn **Mã QR** ở Internet VNPT kỳ 15/12/2026
2. Hệ thống hiện QR, tên người nhận, 250.000 ₫ và nội dung `INTERNET VNPT 122026`
3. Chủ tài khoản quét bằng app ngân hàng và tự chuyển tiền
4. Quay lại BillCycle, nhấn **Đã trả**; UC-07 tiếp tục

## 3. Alternative Flows

### 3.1 Bill chưa có người nhận
1. Không có nút **Mã QR**; trang bill hiện liên kết **Thêm người nhận**

### 3.2 Hóa đơn biến động chưa có số thật
1. Hệ thống hiện `Hãy nhập số tiền thật của kỳ này trước khi tạo mã QR.`
2. Chuyển sang UC-11

## 4. Exception Flows

| Tình huống | Phản hồi |
|-----------|----------|
| Kỳ vừa được trả ở tab khác | 409, tải lại lịch |
| Người xem gọi API | 403, không trả số tài khoản |

## 5. Functional Requirements

FR-14-01, FR-14-02, FR-14-03
