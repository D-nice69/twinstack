package com.twinstack.pantrykeep.domain;

import java.math.BigDecimal;

public record ShopMonthLine(
        String itemId,
        String itemName,
        ItemUnit unit,
        boolean deleted,
        BigDecimal closingQty,
        BigDecimal soldQty,
        BigDecimal consumedQty,
        BigDecimal wastedQty,
        long revenue,
        long cogs) {
}
