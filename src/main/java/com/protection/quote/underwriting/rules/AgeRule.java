package com.protection.quote.underwriting.rules;

import com.protection.quote.underwriting.RuleOutcome;
import com.protection.quote.underwriting.UnderwritingContext;
import com.protection.quote.underwriting.UnderwritingRule;

import java.util.Optional;

/** R1: 18 to 65 inclusive. */
public final class AgeRule implements UnderwritingRule {

    static final int MIN_AGE = 18;
    static final int MAX_AGE = 65;

    @Override
    public Optional<RuleOutcome> evaluate(UnderwritingContext context) {
        int age = context.age();
        return age < MIN_AGE || age > MAX_AGE
                ? Optional.of(RuleOutcome.decline("AGE_OUT_OF_RANGE"))
                : Optional.empty();
    }
}
