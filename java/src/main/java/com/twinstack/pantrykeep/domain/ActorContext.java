package com.twinstack.pantrykeep.domain;

/**
 * Ai đang ghi tồn / tick đi chợ trên thread hiện tại.
 * Console không set thì dùng {@link StockMovement#CONSOLE_ACTOR} và catalog hộ.
 */
public final class ActorContext {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<Catalog> CATALOG = new ThreadLocal<>();
    private static final ThreadLocal<String> GROUP = new ThreadLocal<>();
    private static volatile String seedHouseholdGroupId;
    private static volatile String seedShopGroupId;

    private ActorContext() {
    }

    public static void set(String actor) {
        CURRENT.set(actor);
    }

    public static void set(String actor, Catalog catalog) {
        CURRENT.set(actor);
        CATALOG.set(catalog);
    }

    public static void set(String actor, Catalog catalog, String groupId) {
        CURRENT.set(actor);
        CATALOG.set(catalog);
        GROUP.set(groupId);
    }

    public static void rememberSeedGroups(String householdGroupId, String shopGroupId) {
        seedHouseholdGroupId = householdGroupId;
        seedShopGroupId = shopGroupId;
    }

    public static void clear() {
        CURRENT.remove();
        CATALOG.remove();
        GROUP.remove();
    }

    public static String current() {
        String value = CURRENT.get();
        if (value == null || value.isBlank()) {
            return StockMovement.CONSOLE_ACTOR;
        }
        return value;
    }

    public static Catalog catalog() {
        Catalog value = CATALOG.get();
        return value == null ? Catalog.HOUSEHOLD : value;
    }

    public static String groupId() {
        String value = GROUP.get();
        if (value != null && !value.isBlank()) {
            return value;
        }
        return catalog() == Catalog.SHOP ? seedShopGroupId : seedHouseholdGroupId;
    }

    public static String seedHouseholdGroupId() {
        return seedHouseholdGroupId;
    }

    public static String seedShopGroupId() {
        return seedShopGroupId;
    }
}
