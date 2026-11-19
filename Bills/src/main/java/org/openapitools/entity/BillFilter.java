package org.openapitools.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BillFilter (
    UUID ownerId,
    UUID categoryId,
    BillStatus status,
    PaymentMethod paymentMethod,
    Instant from,
    Instant to,
    BigDecimal minQuantity,
    BigDecimal maxQuantity,
    String text,
    UUID partakerId,
    boolean active) {

    public BillFilter {
        if (ownerId == null) {
            throw new IllegalArgumentException("ownerId is required");
        }
    }
}
