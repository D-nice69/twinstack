package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.domain.ExpiryCalculator;
import com.twinstack.pantrykeep.domain.Item;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ItemResponse(
        String id,
        String name,
        String category,
        String location,
        String unit,
        BigDecimal quantity,
        BigDecimal reorderThreshold,
        LocalDate expiryDate,
        String note,
        String expiryStatus,
        String catalog,
        int costPrice,
        int sellPrice) {

    public static ItemResponse from(Item item, LocalDate today) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getCategory().name(),
                item.getLocation().name(),
                item.getUnit().name(),
                item.getQuantity(),
                item.getReorderThreshold(),
                item.getExpiryDate(),
                item.getNote(),
                ExpiryCalculator.status(item, today).name(),
                item.getCatalog().name(),
                item.getCostPrice(),
                item.getSellPrice());
    }
}
