package com.twinstack.pantrykeep.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockAdjustRequest(
        String type,
        BigDecimal amount,
        BigDecimal countedQuantity,
        String reason,
        Boolean confirm,
        LocalDate expiryDate) {
}
