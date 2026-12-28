package com.twinstack.pantrykeep.domain;

public enum ItemUnit {
    CAI("cái"),
    HOP("hộp"),
    GOI("gói"),
    G("g"),
    ML("ml"),
    LIT("lít");

    private final String label;

    ItemUnit(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
