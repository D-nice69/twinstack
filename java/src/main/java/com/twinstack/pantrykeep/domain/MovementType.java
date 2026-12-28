package com.twinstack.pantrykeep.domain;

public enum MovementType {
    IN("Nhập thêm"),
    CONSUME("Tiêu dùng"),
    ADJUST("Kiểm kê"),
    DISCARD("Bỏ hết hạn");

    private final String label;

    MovementType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
