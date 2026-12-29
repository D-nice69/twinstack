package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum ItemLocation {
    TU_LANH,
    TU_DONG,
    KE_BEP,
    KHO;

    public String label() {
        return Messages.get("location." + name());
    }
}
