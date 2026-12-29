package com.twinstack.pantrykeep.domain;

public final class TenantBootstrap {
    private TenantBootstrap() {
    }

    public static void ensure(UserStore users, ItemStore items) {
        users.ensureSeedGroups();
        items.backfillMissingGroups(ActorContext.seedHouseholdGroupId(), ActorContext.seedShopGroupId());
        for (PantryGroup group : users.allGroups()) {
            items.ensureDefaultLookups(group.getId());
        }
    }
}
