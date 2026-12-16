package com.protection.quote.underwriting.rules;

import com.protection.quote.underwriting.RuleOutcome;
import com.protection.quote.underwriting.UnderwritingContext;
import com.protection.quote.underwriting.UnderwritingRule;

import java.util.Optional;

/** R6 (Feature 2). */
public final class PendingInvestigationRule implements UnderwritingRule {

    @Override
    public Optional<RuleOutcome> evaluate(UnderwritingContext context) {
        return context.applicant().pendingInvestigation()
                ? Optional.of(RuleOutcome.refer("PENDING_INVESTIGATION"))
                : Optional.empty();
    }
}
