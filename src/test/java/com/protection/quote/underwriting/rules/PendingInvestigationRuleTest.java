package com.protection.quote.underwriting.rules;

import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.RuleOutcome;
import org.junit.jupiter.api.Test;

import static com.protection.quote.underwriting.rules.RuleTestSupport.context;
import static org.assertj.core.api.Assertions.assertThat;

class PendingInvestigationRuleTest {

    private final PendingInvestigationRule rule = new PendingInvestigationRule();

    @Test
    void pendingInvestigationIsReferred() {
        assertThat(rule.evaluate(context(TestApplicants.standard().pendingInvestigation(true))))
                .contains(RuleOutcome.refer("PENDING_INVESTIGATION"));
    }

    @Test
    void noPendingInvestigationPasses() {
        assertThat(rule.evaluate(context(TestApplicants.standard().pendingInvestigation(false)))).isEmpty();
    }
}
