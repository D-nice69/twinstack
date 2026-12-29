package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

import java.util.ArrayList;
import java.util.List;

public final class DefaultLookups {
    private DefaultLookups() {
    }

    public static List<Seed> all() {
        List<Seed> rows = new ArrayList<>();
        int order = 1;
        for (ItemCategory category : ItemCategory.values()) {
            rows.add(new Seed(LookupKind.CATEGORY, category.name(), Messages.get("category." + category.name()), order++, false));
        }
        order = 1;
        for (ItemLocation location : ItemLocation.values()) {
            rows.add(new Seed(LookupKind.LOCATION, location.name(), Messages.get("location." + location.name()), order++, false));
        }
        order = 1;
        for (ItemUnit unit : ItemUnit.values()) {
            boolean fractional = unit == ItemUnit.G || unit == ItemUnit.ML;
            rows.add(new Seed(LookupKind.UNIT, unit.name(), Messages.get("unit." + unit.name()), order++, fractional));
        }
        return rows;
    }

    public record Seed(LookupKind kind, String code, String label, int sortOrder, boolean fractional) {
    }
}
