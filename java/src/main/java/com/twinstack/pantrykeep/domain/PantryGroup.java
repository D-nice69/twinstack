package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

import java.util.Objects;
import java.util.UUID;

public final class PantryGroup {
    public static final int NAME_MAX = 80;

    private final String id;
    private final Catalog kind;
    private final String name;
    private final String ownerUserId;

    public static PantryGroup create(Catalog kind, String name, String ownerUserId) {
        return new PantryGroup(UUID.randomUUID().toString(), kind, name, ownerUserId);
    }

    public static PantryGroup restore(String id, Catalog kind, String name, String ownerUserId) {
        return new PantryGroup(id, kind, name, ownerUserId);
    }

    private PantryGroup(String id, Catalog kind, String name, String ownerUserId) {
        this.id = Objects.requireNonNull(id, "id");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.name = normalizeName(name);
        this.ownerUserId = Objects.requireNonNull(ownerUserId, "ownerUserId");
    }

    public String getId() {
        return id;
    }

    public Catalog getKind() {
        return kind;
    }

    public String getName() {
        return name;
    }

    public String getOwnerUserId() {
        return ownerUserId;
    }

    public PantryGroup withOwner(String nextOwnerUserId) {
        return restore(id, kind, name, nextOwnerUserId);
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.group.name.blank"));
        }
        String trimmed = name.trim();
        if (trimmed.length() > NAME_MAX) {
            throw new IllegalArgumentException(Messages.get("error.group.name.tooLong"));
        }
        return trimmed;
    }
}
