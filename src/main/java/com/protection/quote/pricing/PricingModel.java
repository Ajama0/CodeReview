package com.protection.quote.pricing;

import java.math.BigDecimal;

/**
 * How one insurer prices. A new insurer with a new model is a new implementation; nothing else
 * changes. Implementations may be remote and slow (Feature 3), so callers apply a timeout.
 */
@FunctionalInterface
public interface PricingModel {

    /** Monthly premium in pounds, already rounded to the penny. */
    BigDecimal monthlyPremium(PricingRequest request);
}
