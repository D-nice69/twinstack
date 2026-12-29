package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum ItemUnit {
    CAI,
    HOP,
    GOI,
    G,
    ML,
    LIT;

    public String label() {
        return Messages.get("unit." + name());
    }
}
