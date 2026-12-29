package com.twinstack.pantrykeep.api;

import java.math.BigDecimal;
import java.time.Instant;

public record ShoppingLineResponse(
        String id,
        String itemId,
        String itemName,
        String unit,
        BigDecimal suggestedQty,
        BigDecimal quantity,
        BigDecimal reorderThreshold,
        String status,
        Instant purchasedAt,
        java.time.LocalDate expiryDate,
        String expiryStatus) {
}
