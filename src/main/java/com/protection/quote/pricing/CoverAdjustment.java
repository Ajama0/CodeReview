package com.protection.quote.pricing;

import com.protection.quote.CoverType;

import java.math.BigDecimal;

/** Feature 5: decreasing cover costs 60% of level cover, applied to the annual premium. */
final class CoverAdjustment {

    static final BigDecimal DECREASING_FACTOR = new BigDecimal("0.6");

    private CoverAdjustment() {
    }

    static BigDecimal apply(BigDecimal annual, CoverType coverType) {
        return coverType == CoverType.DECREASING ? annual.multiply(DECREASING_FACTOR) : annual;
    }
}
