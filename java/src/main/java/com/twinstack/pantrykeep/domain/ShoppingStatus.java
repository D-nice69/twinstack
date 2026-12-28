package com.twinstack.pantrykeep.domain;

public enum ShoppingStatus {
    OPEN("Cần mua"),
    PURCHASED("Đã mua");

    private final String label;

    ShoppingStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
