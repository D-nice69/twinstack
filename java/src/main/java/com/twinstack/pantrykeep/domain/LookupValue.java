package com.twinstack.pantrykeep.domain;

public record LookupValue(
        String id,
        String groupId,
        LookupKind kind,
        String code,
        String label,
        int sortOrder,
        boolean fractional) {
}
