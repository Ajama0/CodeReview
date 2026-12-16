package com.protection.quote.underwriting;

import java.util.Optional;

public interface UnderwritingRule {

    /** Empty when the applicant passes this rule. */
    Optional<RuleOutcome> evaluate(UnderwritingContext context);
}
