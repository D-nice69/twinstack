package com.twinstack.pantrykeep.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ItemWriteRequest(
        String name,
        String category,
        String location,
        String unit,
        BigDecimal quantity,
        BigDecimal reorderThreshold,
        LocalDate expiryDate,
        String note,
        Integer costPrice,
        Integer sellPrice) {
}
