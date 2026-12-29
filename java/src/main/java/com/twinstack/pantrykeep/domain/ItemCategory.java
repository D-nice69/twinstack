package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum ItemCategory {
    THUC_PHAM,
    DO_UONG,
    GIA_VI,
    VE_SINH,
    KHAC;

    public String label() {
        return Messages.get("category." + name());
    }
}
