package com.twinstack.pantrykeep.domain;

public enum ItemCategory {
    THUC_PHAM("Thực phẩm"),
    DO_UONG("Đồ uống"),
    GIA_VI("Gia vị"),
    VE_SINH("Vệ sinh"),
    KHAC("Khác");

    private final String label;

    ItemCategory(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
