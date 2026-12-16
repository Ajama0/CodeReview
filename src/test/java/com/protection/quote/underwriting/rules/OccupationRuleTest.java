package com.protection.quote.underwriting.rules;

import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.RuleOutcome;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.protection.quote.underwriting.rules.RuleTestSupport.context;
import static org.assertj.core.api.Assertions.assertThat;

class OccupationRuleTest {

    private final OccupationRule rule = OccupationRule.standard();

    @Test
    void everyHazardousOccupationIsReferredWhateverTheCase() {
        for (String occupation : new String[] {"PILOT", "diver", " Miner ", "offshore_worker"}) {
            assertThat(rule.evaluate(context(TestApplicants.standard().occupation(occupation))))
                    .contains(RuleOutcome.refer("HAZARDOUS_OCCUPATION"));
        }
    }

    @Test
    void otherOccupationsPass() {
        assertThat(rule.evaluate(context(TestApplicants.standard().occupation("ACCOUNTANT")))).isEmpty();
        assertThat(rule.evaluate(context(TestApplicants.standard().occupation("CO-PILOT")))).isEmpty();
    }

    @Test
    void theListIsData() {
        OccupationRule custom = new OccupationRule(Set.of("Jockey"));

        assertThat(custom.evaluate(context(TestApplicants.standard().occupation("JOCKEY"))))
                .contains(RuleOutcome.refer("HAZARDOUS_OCCUPATION"));
        assertThat(custom.evaluate(context(TestApplicants.standard().occupation("PILOT")))).isEmpty();
    }
}
