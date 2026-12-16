package com.protection.quote;

import java.math.BigDecimal;
import java.util.Comparator;

public record Quote(String insurerName, BigDecimal monthlyPremium, int rating) {

    /** SPEC 7: cheapest, then higher rating, then name A to Z. */
    public static final Comparator<Quote> BEST_FIRST = Comparator
            .comparing(Quote::monthlyPremium)
            .thenComparing(Comparator.comparingInt(Quote::rating).reversed())
            .thenComparing(Quote::insurerName);
}
