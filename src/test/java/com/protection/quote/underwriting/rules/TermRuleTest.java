package com.protection.quote.underwriting.rules;

import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.RuleOutcome;
import org.junit.jupiter.api.Test;

import static com.protection.quote.underwriting.rules.RuleTestSupport.context;
import static org.assertj.core.api.Assertions.assertThat;

class TermRuleTest {

    private final TermRule rule = new TermRule();

    @Test
    void endingAtSeventyFivePasses() {
        assertThat(rule.evaluate(context(TestApplicants.aged(65).termYears(10)))).isEmpty();
    }

    @Test
    void endingAtSeventySixIsDeclined() {
        assertThat(rule.evaluate(context(TestApplicants.aged(65).termYears(11))))
                .contains(RuleOutcome.decline("TERM_ENDS_AFTER_75"));
    }
}
