package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum ShoppingStatus {
    OPEN,
    PURCHASED;

    public String label() {
        return Messages.get("shoppingStatus." + name());
    }
}
