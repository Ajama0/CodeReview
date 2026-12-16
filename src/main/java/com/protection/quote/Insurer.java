package com.protection.quote;

import com.protection.quote.pricing.PricingModel;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

/** Panel entry: who the insurer is, what it will cover, and how it prices. */
public record Insurer(
        String name,
        int rating,
        BigDecimal maxSumAssured,
        int maxAge,
        Set<CoverType> coverTypes,
        PricingModel pricing) {

    public Insurer {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(maxSumAssured, "maxSumAssured");
        Objects.requireNonNull(pricing, "pricing");
        coverTypes = Set.copyOf(coverTypes);
    }

    /** SPEC 5: "at most" on both limits. */
    public boolean isEligible(Applicant applicant, int age) {
        return applicant.sumAssured().compareTo(maxSumAssured) <= 0
                && age <= maxAge
                && coverTypes.contains(applicant.coverType());
    }
}
