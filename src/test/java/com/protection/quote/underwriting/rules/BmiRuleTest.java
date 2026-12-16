package com.protection.quote.underwriting.rules;

import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.RuleOutcome;
import org.junit.jupiter.api.Test;

import static com.protection.quote.underwriting.rules.RuleTestSupport.context;
import static org.assertj.core.api.Assertions.assertThat;

class BmiRuleTest {

    private final BmiRule rule = new BmiRule();

    @Test
    void standardBandIsInclusive() {
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(200).weightKg(74.0)))).isEmpty();  // 18.5
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(175).weightKg(107.3)))).isEmpty(); // 35.0
    }

    @Test
    void bmiIsRoundedBeforeItIsCompared() {
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(200).weightKg(73.8)))).isEmpty(); // 18.45 -> 18.5
    }

    @Test
    void justOutsideTheStandardBandIsReferred() {
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(200).weightKg(73.6))))   // 18.4
                .contains(RuleOutcome.refer("BMI_OUTSIDE_STANDARD"));
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(175).weightKg(107.5))))  // 35.1
                .contains(RuleOutcome.refer("BMI_OUTSIDE_STANDARD"));
    }

    @Test
    void fortyIsReferredAndJustOverFortyIsDeclined() {
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(200).weightKg(160.0))))  // 40.0
                .contains(RuleOutcome.refer("BMI_OUTSIDE_STANDARD"));
        assertThat(rule.evaluate(context(TestApplicants.standard().heightCm(200).weightKg(160.4))))  // 40.1
                .contains(RuleOutcome.decline("BMI_TOO_HIGH"));
    }
}
