package org.openapitools.service;

import java.math.BigDecimal;
import org.openapitools.exception.InvalidDataException;
import org.springframework.stereotype.Component;

/**
 * Como máximo 2 decimales (se rechaza, no se redondea)
 * y no superan 9 999 999 999,99.
 */
@Component
public class AmountValidator {

    static final BigDecimal MAX = new BigDecimal("9999999999.99");

    public BigDecimal requireNonNegative(BigDecimal amount, String field) {
        BigDecimal value = requireValid(amount, field);
        if (value.signum() < 0) {
            throw new InvalidDataException(field + " cannot be negative.");
        }
        return value;
    }

    public BigDecimal requirePositive(BigDecimal amount, String field) {
        BigDecimal value = requireValid(amount, field);
        if (value.signum() <= 0) {
            throw new InvalidDataException(field + " must be greater than zero.");
        }
        return value;
    }

    private BigDecimal requireValid(BigDecimal amount, String field) {
        if (amount == null) {
            throw new InvalidDataException(field + " is required.");
        }
        if (amount.signum() != 0 && amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidDataException(field + " cannot have more than 2 decimals.");
        }
        if (amount.compareTo(MAX) > 0) {
            throw new InvalidDataException(field + " exceeds the maximum allowed value.");
        }
        return amount.setScale(2);
    }
}
