package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class StockMovement {
    public static final String CONSOLE_ACTOR = "chu-ho";

    private final String id;
    private final String itemId;
    private final String itemName;
    private final String unit;
    private final MovementType type;
    private final BigDecimal quantityDelta;
    private final String reason;
    private final Instant createdAt;
    private final String createdBy;
    private final Catalog catalog;
    private final Integer unitCostPrice;
    private final Integer unitSellPrice;
    private final String groupId;

    public StockMovement(
            Item item,
            MovementType type,
            BigDecimal quantityDelta,
            String reason) {
        this(
                UUID.randomUUID().toString(),
                item.getId(),
                item.getName(),
                item.getUnit(),
                type,
                quantityDelta,
                reason,
                Instant.now(),
                ActorContext.current(),
                item.getCatalog(),
                snapshotsCost(type) ? item.getCostPrice() : null,
                type == MovementType.SELL ? item.getSellPrice() : null,
                item.getGroupId());
    }

    public static StockMovement restore(
            String id,
            String itemId,
            String itemName,
            String unit,
            MovementType type,
            BigDecimal quantityDelta,
            String reason,
            Instant createdAt,
            String createdBy) {
        return restore(
                id, itemId, itemName, unit, type, quantityDelta, reason, createdAt, createdBy,
                Catalog.HOUSEHOLD, null, null, null);
    }

    public static StockMovement restore(
            String id,
            String itemId,
            String itemName,
            String unit,
            MovementType type,
            BigDecimal quantityDelta,
            String reason,
            Instant createdAt,
            String createdBy,
            Catalog catalog,
            Integer unitCostPrice,
            Integer unitSellPrice) {
        return restore(
                id, itemId, itemName, unit, type, quantityDelta, reason, createdAt, createdBy,
                catalog, unitCostPrice, unitSellPrice, null);
    }

    public static StockMovement restore(
            String id,
            String itemId,
            String itemName,
            String unit,
            MovementType type,
            BigDecimal quantityDelta,
            String reason,
            Instant createdAt,
            String createdBy,
            Catalog catalog,
            Integer unitCostPrice,
            Integer unitSellPrice,
            String groupId) {
        return new StockMovement(
                id, itemId, itemName, unit, type, quantityDelta, reason, createdAt, createdBy,
                catalog, unitCostPrice, unitSellPrice, groupId);
    }

    private StockMovement(
            String id,
            String itemId,
            String itemName,
            String unit,
            MovementType type,
            BigDecimal quantityDelta,
            String reason,
            Instant createdAt,
            String createdBy,
            Catalog catalog,
            Integer unitCostPrice,
            Integer unitSellPrice,
            String groupId) {
        this.id = Objects.requireNonNull(id, "id");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
        this.itemName = Objects.requireNonNull(itemName, "itemName");
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.item.unit.blank"));
        }
        this.unit = unit.trim();
        this.type = Objects.requireNonNull(type, "type");
        if (quantityDelta == null || quantityDelta.signum() == 0) {
            throw new IllegalArgumentException(Messages.get("error.stock.delta.zero"));
        }
        this.quantityDelta = quantityDelta.stripTrailingZeros();
        if (reason != null && reason.trim().length() > Item.NOTE_MAX) {
            throw new IllegalArgumentException(Messages.get("error.stock.reason.tooLong"));
        }
        this.reason = reason == null || reason.isBlank() ? null : reason.trim();
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy");
        this.catalog = catalog == null ? Catalog.HOUSEHOLD : catalog;
        this.unitCostPrice = unitCostPrice;
        this.unitSellPrice = unitSellPrice;
        this.groupId = groupId == null || groupId.isBlank() ? null : groupId;
    }

    private static boolean snapshotsCost(MovementType type) {
        return type == MovementType.SELL
                || type == MovementType.IN
                || type == MovementType.CONSUME
                || type == MovementType.DISCARD;
    }

    public String getId() {
        return id;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getUnit() {
        return unit;
    }

    public MovementType getType() {
        return type;
    }

    public BigDecimal getQuantityDelta() {
        return quantityDelta;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Catalog getCatalog() {
        return catalog;
    }

    public Integer getUnitCostPrice() {
        return unitCostPrice;
    }

    public Integer getUnitSellPrice() {
        return unitSellPrice;
    }

    public String getGroupId() {
        return groupId;
    }
}
