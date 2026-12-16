package com.protection.quote.underwriting.rules;

import com.protection.quote.underwriting.RuleOutcome;
import com.protection.quote.underwriting.UnderwritingContext;
import com.protection.quote.underwriting.UnderwritingRule;

import java.math.BigDecimal;
import java.util.Optional;

/** R5: over £1,000,000 needs financial underwriting. */
public final class SumAssuredRule implements UnderwritingRule {

    static final BigDecimal REFER_ABOVE = new BigDecimal("1000000");

    @Override
    public Optional<RuleOutcome> evaluate(UnderwritingContext context) {
        return context.applicant().sumAssured().compareTo(REFER_ABOVE) > 0
                ? Optional.of(RuleOutcome.refer("FINANCIAL_UNDERWRITING"))
                : Optional.empty();
    }
}
