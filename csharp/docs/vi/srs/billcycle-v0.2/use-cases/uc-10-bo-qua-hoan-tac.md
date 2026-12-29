# Use Case: Bỏ qua kỳ và hoàn tác thanh toán

**Use Case ID:** UC-10  
**Version:** 1.0  
**Status:** Draft

## 1. Overview

**Actor:** Chủ tài khoản  
**Priority:** High  
**Feature:** [F-08](../features/f-08-so-ky-han.md)

**Preconditions:** Chủ tài khoản đã đăng nhập; bill có ít nhất một kỳ.

**Postconditions:** Trạng thái kỳ thay đổi; lịch và báo cáo tính lại ngay.

**Trigger:** Nhấn **Hoàn tác** hoặc **Bỏ qua kỳ này** trong `/bills/{id}`.

## 2. Main Success Scenario: hoàn tác

1. Chủ tài khoản mở `Internet VNPT`, thấy kỳ 15/12/2026 đã trả 250.000 ₫
2. Nhấn **Hoàn tác**; hệ thống hỏi xác nhận và cho nhập lý do
3. Nhập `Ghi nhầm hóa đơn` và xác nhận
4. Hệ thống ghi `voidedAt`, `voidedBy`, `voidReason` và đưa kỳ về `UNPAID` trong một transaction
5. Kỳ 15/12/2026 hiện lại trong nhóm Quá hạn

## 3. Alternative Flows

### 3.1 Bỏ qua một kỳ
1. Netflix tặng miễn phí kỳ 20/12/2026; Chủ tài khoản nhấn **Bỏ qua kỳ này**
2. Kỳ thành `SKIPPED`, rời khỏi lịch và không tính vào "còn nợ"

### 3.2 Bỏ đánh dấu bỏ qua
1. Nhấn **Theo dõi lại** trên kỳ `SKIPPED`
2. Kỳ về `UNPAID`

### 3.3 Tiếp tục bill đang tạm dừng
1. Nhấn **Tiếp tục** trên Netflix ngày 25/03/2027
2. Hệ thống liệt kê bốn kỳ trong thời gian dừng, tổng 1.040.000 ₫
3. Chủ tài khoản chọn **Bỏ qua** hoặc **Vẫn nợ**, rồi xác nhận
4. Hệ thống đặt bill `ACTIVE` và cập nhật các kỳ theo lựa chọn

## 4. Exception Flows

| Tình huống | Phản hồi |
|-----------|----------|
| Payment đã được hoàn tác ở tab khác | 409, `Thanh toán này đã được hoàn tác.` |
| Bỏ qua kỳ đã trả | 409, yêu cầu hoàn tác trước |
| Người xem gọi API | 403, không đổi dữ liệu |
| Đóng hộp xác nhận | Không đổi dữ liệu |

## 5. Functional Requirements

FR-08-04, FR-08-05, FR-08-06, FR-08-07
