package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum ExpiryStatus {
    NONE,
    FRESH,
    SOON,
    EXPIRED;

    public String label() {
        return Messages.get("expiryStatus." + name());
    }
}
