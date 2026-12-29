package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum UserStatus {
    ACTIVE,
    DISABLED;

    public String label() {
        return Messages.get("userStatus." + name());
    }
}
