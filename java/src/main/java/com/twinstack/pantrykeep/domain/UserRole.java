package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

public enum UserRole {
    PENDING,
    SUPER_ADMIN,
    HOUSEHOLD_OWNER,
    HOUSEHOLD_MEMBER,
    SHOP_ADMIN,
    SHOP_MEMBER;

    public String label() {
        return Messages.get("role." + name());
    }

    public boolean canUsePantry() {
        return isHousehold() || isShop();
    }

    public boolean isSuperAdmin() {
        return this == SUPER_ADMIN;
    }

    public boolean isHousehold() {
        return this == HOUSEHOLD_OWNER || this == HOUSEHOLD_MEMBER;
    }

    public boolean isShop() {
        return this == SHOP_ADMIN || this == SHOP_MEMBER;
    }

    public boolean isManager() {
        return this == HOUSEHOLD_OWNER || this == SHOP_ADMIN;
    }

    public Catalog catalog() {
        return isShop() ? Catalog.SHOP : Catalog.HOUSEHOLD;
    }

    public boolean canSeeMember(UserRole other) {
        if (this == HOUSEHOLD_OWNER) {
            return other == HOUSEHOLD_OWNER || other == HOUSEHOLD_MEMBER;
        }
        if (this == SHOP_ADMIN) {
            return other == SHOP_ADMIN || other == SHOP_MEMBER;
        }
        return false;
    }

    public boolean canAssign(UserRole target) {
        if (this == HOUSEHOLD_OWNER) {
            return target == HOUSEHOLD_MEMBER;
        }
        if (this == SHOP_ADMIN) {
            return target == SHOP_MEMBER;
        }
        return false;
    }

    public boolean canCreate(UserRole target) {
        if (this == HOUSEHOLD_OWNER) {
            return target == HOUSEHOLD_MEMBER;
        }
        if (this == SHOP_ADMIN) {
            return target == SHOP_MEMBER;
        }
        return false;
    }
}
