package com.protection.quote.underwriting.rules;

import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.RuleOutcome;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.protection.quote.underwriting.rules.RuleTestSupport.context;
import static org.assertj.core.api.Assertions.assertThat;

class SumAssuredRuleTest {

    private final SumAssuredRule rule = new SumAssuredRule();

    @Test
    void exactlyOneMillionPasses() {
        assertThat(rule.evaluate(context(TestApplicants.standard().sumAssured(1_000_000)))).isEmpty();
    }

    @Test
    void anythingOverOneMillionIsReferred() {
        assertThat(rule.evaluate(context(TestApplicants.standard().sumAssured(new BigDecimal("1000000.01")))))
                .contains(RuleOutcome.refer("FINANCIAL_UNDERWRITING"));
    }
}
