package com.twinstack.pantrykeep.domain;

import java.math.BigDecimal;

public final class WasteLine {
    private final String itemName;
    private final ItemUnit unit;
    private final int discardCount;
    private final BigDecimal discardedQty;

    public WasteLine(String itemName, ItemUnit unit, int discardCount, BigDecimal discardedQty) {
        this.itemName = itemName;
        this.unit = unit;
        this.discardCount = discardCount;
        this.discardedQty = discardedQty;
    }

    public String getItemName() {
        return itemName;
    }

    public ItemUnit getUnit() {
        return unit;
    }

    public int getDiscardCount() {
        return discardCount;
    }

    public BigDecimal getDiscardedQty() {
        return discardedQty;
    }
}
