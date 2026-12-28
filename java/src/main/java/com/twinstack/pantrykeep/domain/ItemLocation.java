package com.twinstack.pantrykeep.domain;

public enum ItemLocation {
    TU_LANH("Tủ lạnh"),
    TU_DONG("Tủ đông"),
    KE_BEP("Kệ bếp"),
    KHO("Kho");

    private final String label;

    ItemLocation(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
