package com.protection.quote.pricing;

import com.protection.quote.Applicant;

import java.math.BigDecimal;

/** Feature 1: Beacon Life prices from its own age table. */
public final class BeaconTablePricing implements PricingModel {

    static final BigDecimal SMOKER_LOADING = new BigDecimal("1.6");
    static final BigDecimal MINIMUM_MONTHLY = new BigDecimal("6.00");

    @Override
    public BigDecimal monthlyPremium(PricingRequest request) {
        Applicant applicant = request.applicant();
        BigDecimal annual = applicant.sumAssured().divide(Money.THOUSAND).multiply(rateFor(request.age()));
        if (applicant.smokerStatus().pricedAsSmoker()) {
            annual = annual.multiply(SMOKER_LOADING);
        }
        annual = CoverAdjustment.apply(annual, applicant.coverType());
        return Money.toPence(Money.atLeast(Money.monthly(annual), MINIMUM_MONTHLY));
    }

    static BigDecimal rateFor(int age) {
        if (age < 18 || age > 60) {
            throw new IllegalArgumentException("Beacon Life has no rate for age " + age);
        }
        if (age <= 29) {
            return new BigDecimal("0.95");
        }
        if (age <= 39) {
            return new BigDecimal("1.40");
        }
        if (age <= 49) {
            return new BigDecimal("2.30");
        }
        return new BigDecimal("3.60");
    }
}
