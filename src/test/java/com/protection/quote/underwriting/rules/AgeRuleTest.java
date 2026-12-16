package com.protection.quote.underwriting.rules;

import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.RuleOutcome;
import org.junit.jupiter.api.Test;

import static com.protection.quote.underwriting.rules.RuleTestSupport.context;
import static org.assertj.core.api.Assertions.assertThat;

class AgeRuleTest {

    private final AgeRule rule = new AgeRule();

    @Test
    void eighteenToSixtyFiveInclusivePass() {
        assertThat(rule.evaluate(context(TestApplicants.aged(18)))).isEmpty();
        assertThat(rule.evaluate(context(TestApplicants.aged(65)))).isEmpty();
    }

    @Test
    void seventeenAndSixtySixAreDeclined() {
        assertThat(rule.evaluate(context(TestApplicants.aged(17)))).contains(RuleOutcome.decline("AGE_OUT_OF_RANGE"));
        assertThat(rule.evaluate(context(TestApplicants.aged(66)))).contains(RuleOutcome.decline("AGE_OUT_OF_RANGE"));
    }
}
