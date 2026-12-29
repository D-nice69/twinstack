package com.twinstack.pantrykeep.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiveRequest(BigDecimal receivedQty, LocalDate expiryDate) {
}
