package com.protection.quote.pricing;

import com.protection.quote.Applicant;
import com.protection.quote.SmokerStatus;

import java.math.BigDecimal;

/**
 * SPEC 6, for insurers that price from a rate per £1,000. What differs between those insurers
 * (rate, non-smoker discount, policy fee) is data passed in, not a branch on the insurer's name.
 */
public final class StandardPricing implements PricingModel {

    static final BigDecimal SMOKER_LOADING = new BigDecimal("1.5");
    static final BigDecimal LONG_TERM_LOADING = new BigDecimal("1.1");
    static final int LONG_TERM_FROM_YEARS = 25;
    static final BigDecimal MINIMUM_MONTHLY = new BigDecimal("5.00");

    private final BigDecimal ratePerThousand;
    private final BigDecimal nonSmokerDiscount;
    private final BigDecimal monthlyPolicyFee;

    private StandardPricing(BigDecimal ratePerThousand, BigDecimal nonSmokerDiscount, BigDecimal monthlyPolicyFee) {
        this.ratePerThousand = ratePerThousand;
        this.nonSmokerDiscount = nonSmokerDiscount;
        this.monthlyPolicyFee = monthlyPolicyFee;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public BigDecimal monthlyPremium(PricingRequest request) {
        Applicant applicant = request.applicant();
        BigDecimal annual = applicant.sumAssured().divide(Money.THOUSAND).multiply(ratePerThousand);
        annual = annual.multiply(ageFactor(request.age()));
        if (applicant.smokerStatus().pricedAsSmoker()) {
            annual = annual.multiply(SMOKER_LOADING);
        }
        if (applicant.termYears() >= LONG_TERM_FROM_YEARS) {
            annual = annual.multiply(LONG_TERM_LOADING);
        }
        if (applicant.smokerStatus() == SmokerStatus.NON_SMOKER) {
            annual = annual.multiply(BigDecimal.ONE.subtract(nonSmokerDiscount));
        }
        annual = CoverAdjustment.apply(annual, applicant.coverType());
        BigDecimal monthly = Money.atLeast(Money.monthly(annual), MINIMUM_MONTHLY);
        return Money.toPence(monthly.add(monthlyPolicyFee));
    }

    /** SPEC 6.2. Bands are closed on both ends and cover 18 to 65 without gaps. */
    static BigDecimal ageFactor(int age) {
        if (age < 18 || age > 65) {
            throw new IllegalArgumentException("no age factor for age " + age);
        }
        if (age <= 29) {
            return new BigDecimal("1.0");
        }
        if (age <= 39) {
            return new BigDecimal("1.3");
        }
        if (age <= 49) {
            return new BigDecimal("1.9");
        }
        return new BigDecimal("2.8");
    }

    public static final class Builder {
        private BigDecimal ratePerThousand;
        private BigDecimal nonSmokerDiscount = BigDecimal.ZERO;
        private BigDecimal monthlyPolicyFee = BigDecimal.ZERO;

        private Builder() {
        }

        public Builder ratePerThousand(String rate) {
            this.ratePerThousand = new BigDecimal(rate);
            return this;
        }

        public Builder nonSmokerDiscount(String fraction) {
            this.nonSmokerDiscount = new BigDecimal(fraction);
            return this;
        }

        public Builder monthlyPolicyFee(String pounds) {
            this.monthlyPolicyFee = new BigDecimal(pounds);
            return this;
        }

        public StandardPricing build() {
            if (ratePerThousand == null || ratePerThousand.signum() <= 0) {
                throw new IllegalStateException("ratePerThousand must be positive");
            }
            return new StandardPricing(ratePerThousand, nonSmokerDiscount, monthlyPolicyFee);
        }
    }
}
