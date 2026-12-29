package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class ShoppingItem {
    private final String id;
    private final String itemId;
    private final BigDecimal suggestedQty;
    private final ShoppingStatus status;
    private final Instant purchasedAt;
    private final String purchasedBy;

    public ShoppingItem(String itemId, BigDecimal suggestedQty) {
        this(
                UUID.randomUUID().toString(),
                itemId,
                suggestedQty,
                ShoppingStatus.OPEN,
                null,
                null);
    }

    public static ShoppingItem restore(
            String id,
            String itemId,
            BigDecimal suggestedQty,
            ShoppingStatus status,
            Instant purchasedAt,
            String purchasedBy) {
        return new ShoppingItem(id, itemId, suggestedQty, status, purchasedAt, purchasedBy);
    }

    private ShoppingItem(
            String id,
            String itemId,
            BigDecimal suggestedQty,
            ShoppingStatus status,
            Instant purchasedAt,
            String purchasedBy) {
        this.id = Objects.requireNonNull(id, "id");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
        if (suggestedQty == null || suggestedQty.signum() <= 0) {
            throw new IllegalArgumentException(Messages.get("error.shopping.suggested.positive"));
        }
        this.suggestedQty = suggestedQty.stripTrailingZeros();
        this.status = Objects.requireNonNull(status, "status");
        this.purchasedAt = purchasedAt;
        this.purchasedBy = purchasedBy;
    }

    public ShoppingItem markPurchased(Instant at, String by) {
        return new ShoppingItem(id, itemId, suggestedQty, ShoppingStatus.PURCHASED, at, by);
    }

    public ShoppingItem reopen() {
        return new ShoppingItem(id, itemId, suggestedQty, ShoppingStatus.OPEN, null, null);
    }

    public String getId() {
        return id;
    }

    public String getItemId() {
        return itemId;
    }

    public BigDecimal getSuggestedQty() {
        return suggestedQty;
    }

    public ShoppingStatus getStatus() {
        return status;
    }

    public Instant getPurchasedAt() {
        return purchasedAt;
    }

    public String getPurchasedBy() {
        return purchasedBy;
    }
}
