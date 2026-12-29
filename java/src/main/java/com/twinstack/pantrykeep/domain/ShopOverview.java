package com.twinstack.pantrykeep.domain;

public record ShopOverview(
        long invested,
        long revenue,
        long cogs,
        long wasteCost,
        long consumeCost,
        long profit,
        long salesProfit) {
}
