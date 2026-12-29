# Use Case: Nhập số tiền thật của kỳ

**Use Case ID:** UC-11  
**Version:** 1.0  
**Status:** Draft

## 1. Overview

**Actor:** Chủ tài khoản  
**Priority:** High  
**Feature:** [F-09](../features/f-09-hoa-don-bien-dong.md)

**Preconditions:** Bill `VARIABLE`, kỳ đang `UNPAID`.

**Postconditions:** Kỳ có `actualAmount`; tổng phải trả dùng số thật.

**Trigger:** Nhận giấy báo tiền điện, nhấn **Nhập số tiền** trên dòng Điện EVN.

## 2. Main Success Scenario

1. Dashboard hiện Điện EVN kỳ 25/12/2026 `~470.000 ₫ (ước tính)`
2. Chủ tài khoản nhấn **Nhập số tiền**, gõ `533.000`
3. Hệ thống lưu `actualAmount` = 533000
4. Dòng hiện `533.000 ₫`, không còn chữ `ước tính`; tổng được tính lại

## 3. Alternative Flows

### 3.1 Trả luôn khi chưa nhập số thật
1. Chủ tài khoản nhấn **Đã trả**; ô số tiền điền sẵn 470.000 kèm nhắc "đây là số ước tính"
2. Sửa thành `533.000` và xác nhận
3. Hệ thống ghi Payment 533.000 ₫ và đặt `actualAmount` = 533000

### 3.2 Nhập sai rồi sửa
1. Khi kỳ còn `UNPAID`, nhập lại số mới; hệ thống ghi đè

## 4. Exception Flows

| Tình huống | Phản hồi |
|-----------|----------|
| Số tiền ≤ 0 hoặc có phần lẻ | 400, `Số tiền phải là số nguyên VND lớn hơn 0.` |
| Kỳ đã trả | 409, yêu cầu hoàn tác trước |
| Người xem gọi API | 403 |

## 5. Functional Requirements

FR-09-02, FR-09-03, FR-09-04
