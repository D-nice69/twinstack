package com.twinstack.pantrykeep.domain;

import java.time.LocalDate;

/**
 * Tính trạng thái hạn lúc đọc. Cửa sổ sắp hết hạn: hôm nay đến hôm nay + 3 ngày.
 */
public final class ExpiryCalculator {
    public static final int SOON_DAYS = 3;

    private ExpiryCalculator() {
    }

    public static ExpiryStatus status(Item item, LocalDate today) {
        if (item.getExpiryDate() == null) {
            return ExpiryStatus.NONE;
        }
        LocalDate expiry = item.getExpiryDate();
        if (expiry.isBefore(today)) {
            return ExpiryStatus.EXPIRED;
        }
        if (!expiry.isAfter(today.plusDays(SOON_DAYS))) {
            return ExpiryStatus.SOON;
        }
        return ExpiryStatus.FRESH;
    }

    public static boolean isAlert(Item item, LocalDate today) {
        if (item.getQuantity().signum() <= 0) {
            return false;
        }
        ExpiryStatus status = status(item, today);
        return status == ExpiryStatus.SOON || status == ExpiryStatus.EXPIRED;
    }
}
