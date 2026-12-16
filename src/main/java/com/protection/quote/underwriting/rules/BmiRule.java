package com.protection.quote.underwriting.rules;

import com.protection.quote.underwriting.RuleOutcome;
import com.protection.quote.underwriting.UnderwritingContext;
import com.protection.quote.underwriting.UnderwritingRule;

import java.math.BigDecimal;
import java.util.Optional;

/** R3: one BMI outcome at most; the decline band is checked first. */
public final class BmiRule implements UnderwritingRule {

    static final BigDecimal DECLINE_ABOVE = new BigDecimal("40.0");
    static final BigDecimal STANDARD_FROM = new BigDecimal("18.5");
    static final BigDecimal STANDARD_TO = new BigDecimal("35.0");

    @Override
    public Optional<RuleOutcome> evaluate(UnderwritingContext context) {
        BigDecimal bmi = context.bmi();
        if (bmi.compareTo(DECLINE_ABOVE) > 0) {
            return Optional.of(RuleOutcome.decline("BMI_TOO_HIGH"));
        }
        if (bmi.compareTo(STANDARD_FROM) < 0 || bmi.compareTo(STANDARD_TO) > 0) {
            return Optional.of(RuleOutcome.refer("BMI_OUTSIDE_STANDARD"));
        }
        return Optional.empty();
    }
}
