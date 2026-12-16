package com.protection.quote;

import com.protection.quote.pricing.BeaconTablePricing;
import com.protection.quote.pricing.StandardPricing;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** The panel as data. A new insurer is a new entry here plus, if it prices differently, a new PricingModel. */
public final class InsurerPanel {

    private static final Set<CoverType> ALL_COVER = EnumSet.allOf(CoverType.class);

    private InsurerPanel() {
    }

    public static List<Insurer> standard() {
        return List.of(
                new Insurer("Northstar Life", 5, new BigDecimal("2000000"), 60, ALL_COVER,
                        StandardPricing.builder().ratePerThousand("1.20").build()),
                new Insurer("Harbour Mutual", 4, new BigDecimal("1000000"), 65, ALL_COVER,
                        StandardPricing.builder().ratePerThousand("1.10").nonSmokerDiscount("0.10").build()),
                new Insurer("Oakridge Assurance", 3, new BigDecimal("500000"), 55, Set.of(CoverType.LEVEL),
                        StandardPricing.builder().ratePerThousand("1.00").monthlyPolicyFee("1.50").build()),
                new Insurer("Beacon Life", 4, new BigDecimal("750000"), 60, ALL_COVER,
                        new BeaconTablePricing()));
    }
}
