package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum MovementType {
    IN,
    CONSUME,
    SELL,
    ADJUST,
    DISCARD;

    public String label() {
        return Messages.get("movement." + name());
    }
}
