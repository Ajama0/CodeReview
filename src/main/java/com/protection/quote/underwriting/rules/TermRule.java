package com.protection.quote.underwriting.rules;

import com.protection.quote.underwriting.RuleOutcome;
import com.protection.quote.underwriting.UnderwritingContext;
import com.protection.quote.underwriting.UnderwritingRule;

import java.util.Optional;

/** R2: cover must end by age 75 (ending at exactly 75 is fine). */
public final class TermRule implements UnderwritingRule {

    static final int MAX_AGE_AT_END = 75;

    @Override
    public Optional<RuleOutcome> evaluate(UnderwritingContext context) {
        return context.age() + context.applicant().termYears() > MAX_AGE_AT_END
                ? Optional.of(RuleOutcome.decline("TERM_ENDS_AFTER_75"))
                : Optional.empty();
    }
}
