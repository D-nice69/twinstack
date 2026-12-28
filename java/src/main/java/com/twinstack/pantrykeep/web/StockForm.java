package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.MovementType;

/**
 * Dữ liệu form "Điều chỉnh tồn". {@code amount} là số lượng tiêu dùng/nhập,
 * hoặc tồn thực tế khi Kiểm kê; Bỏ hết hạn không dùng amount.
 */
public class StockForm {
    private String type = MovementType.CONSUME.name();
    private String amount = "";
    private String reason = "";
    private boolean confirm;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isConfirm() {
        return confirm;
    }

    public void setConfirm(boolean confirm) {
        this.confirm = confirm;
    }
}
