package com.protection.quote.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Shared money steps (SPEC 6.6 to 6.9). */
final class Money {

    static final BigDecimal MONTHS = BigDecimal.valueOf(12);
    static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    /** Keeps enough precision that the only rounding a customer can see is the final one. */
    private static final int WORKING_SCALE = 10;

    private Money() {
    }

    static BigDecimal monthly(BigDecimal annual) {
        return annual.divide(MONTHS, WORKING_SCALE, RoundingMode.HALF_UP);
    }

    static BigDecimal atLeast(BigDecimal amount, BigDecimal minimum) {
        return amount.max(minimum);
    }

    static BigDecimal toPence(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
