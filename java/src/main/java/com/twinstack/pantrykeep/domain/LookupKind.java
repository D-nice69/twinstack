package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum LookupKind {
    CATEGORY,
    LOCATION,
    UNIT;

    public static LookupKind parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.lookup.kind.invalid"));
        }
        try {
            return LookupKind.valueOf(raw.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(Messages.get("error.lookup.kind.invalid"));
        }
    }
}
