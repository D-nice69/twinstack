package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.ExpiryCalculator;
import com.twinstack.pantrykeep.domain.ExpiryStatus;
import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemUnit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Helper cho template, gọi bằng {@code ${@fmt.xxx(...)}}. Thymeleaf 3.1 chặn gọi method
 * trên class java.* (BigDecimal, LocalDate...) trong template, nên mọi định dạng nằm ở đây.
 */
@Component("fmt")
public class ViewFormat {
    private static final DateTimeFormatter DATE_TIME_UI = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private final Clock clock;

    public ViewFormat(Clock clock) {
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public String todayText() {
        return date(today());
    }

    public String date(LocalDate date) {
        return date == null ? "—" : date.format(FormInput.DATE_UI);
    }

    public String dateTime(Instant instant) {
        return instant == null ? "—" : instant.atZone(clock.getZone()).format(DATE_TIME_UI);
    }

    public String number(BigDecimal value) {
        return value == null ? "" : value.toPlainString();
    }

    public String qty(BigDecimal value, ItemUnit unit) {
        return number(value) + " " + unit.label();
    }

    public ExpiryStatus status(Item item) {
        return ExpiryCalculator.status(item, today());
    }

    public String badge(ExpiryStatus status) {
        return switch (status) {
            case SOON -> "badge-soon";
            case EXPIRED -> "badge-expired";
            case FRESH, NONE -> "badge-ok";
        };
    }
}
