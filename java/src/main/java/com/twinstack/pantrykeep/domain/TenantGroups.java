package com.twinstack.pantrykeep.domain;

/**
 * So khớp nhóm khi tài khoản cũ chưa có {@code group_id}: hộ về nhóm seed hộ, shop về nhóm seed shop.
 */
public final class TenantGroups {
    private TenantGroups() {
    }

    public static String effectiveGroupId(User user) {
        if (user == null) {
            return null;
        }
        if (user.getGroupId() != null && !user.getGroupId().isBlank()) {
            return user.getGroupId();
        }
        if (user.getRole().isShop()) {
            return ActorContext.seedShopGroupId();
        }
        if (user.getRole().isHousehold()) {
            return ActorContext.seedHouseholdGroupId();
        }
        return null;
    }

    public static boolean sameGroup(User actor, User target) {
        String actorGroup = effectiveGroupId(actor);
        String targetGroup = effectiveGroupId(target);
        return actorGroup != null && actorGroup.equals(targetGroup);
    }

    public static boolean itemInCurrentGroup(String itemGroupId, Catalog catalog) {
        String wanted = ActorContext.groupId();
        if (itemGroupId == null || itemGroupId.isBlank()) {
            String seed = catalog == Catalog.SHOP
                    ? ActorContext.seedShopGroupId()
                    : ActorContext.seedHouseholdGroupId();
            return wanted == null || wanted.equals(seed);
        }
        return wanted != null && wanted.equals(itemGroupId);
    }
}
