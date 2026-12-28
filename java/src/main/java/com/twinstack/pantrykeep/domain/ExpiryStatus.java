package com.twinstack.pantrykeep.domain;

public enum ExpiryStatus {
    NONE("Không theo dõi hạn"),
    FRESH("Còn hạn"),
    SOON("Sắp hết hạn"),
    EXPIRED("Đã hết hạn");

    private final String label;

    ExpiryStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
