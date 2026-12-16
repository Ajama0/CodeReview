package com.protection.quote.underwriting;

import com.protection.quote.Applicant;
import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.rules.AgeRule;
import com.protection.quote.underwriting.rules.OccupationRule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.protection.quote.TestApplicants.QUOTE_DATE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnderwritingEngineTest {

    private final UnderwritingEngine engine = UnderwritingEngine.standard();

    private UnderwritingResult evaluate(Applicant.Builder applicant) {
        return engine.evaluate(applicant.build(), QUOTE_DATE);
    }

    // The original scenarios, same inputs and expectations

    @Test
    void healthyThirtyYearOldIsAccepted() {
        UnderwritingResult result = evaluate(TestApplicants.standard());

        assertThat(result.decision()).isEqualTo(Decision.ACCEPT);
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void seventeenYearOldIsDeclined() {
        UnderwritingResult result = evaluate(TestApplicants.aged(17));

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("AGE_OUT_OF_RANGE");
    }

    @Test
    void sixtyFiveYearOldOnATenYearTermIsAccepted() {
        UnderwritingResult result = evaluate(TestApplicants.aged(65).termYears(10));

        assertThat(result.decision()).isEqualTo(Decision.ACCEPT);
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void sixtySixYearOldIsDeclined() {
        UnderwritingResult result = evaluate(TestApplicants.aged(66).termYears(5));

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("AGE_OUT_OF_RANGE");
    }

    @Test
    void coverEndingAfterSeventyFiveIsDeclined() {
        UnderwritingResult result = evaluate(TestApplicants.aged(50).termYears(30));

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("TERM_ENDS_AFTER_75");
    }

    @Test
    void bmiOverFortyIsDeclined() {
        UnderwritingResult result = evaluate(TestApplicants.standard().heightCm(175).weightKg(130.0));

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("BMI_TOO_HIGH");
    }

    @Test
    void lowBmiIsReferred() {
        UnderwritingResult result = evaluate(TestApplicants.standard().weightKg(55.0));

        assertThat(result.decision()).isEqualTo(Decision.REFER);
        assertThat(result.reasons()).containsExactly("BMI_OUTSIDE_STANDARD");
    }

    @Test
    void pilotIsReferred() {
        UnderwritingResult result = evaluate(TestApplicants.standard().occupation("PILOT"));

        assertThat(result.decision()).isEqualTo(Decision.REFER);
        assertThat(result.reasons()).containsExactly("HAZARDOUS_OCCUPATION");
    }

    @Test
    void sumAssuredOverOneMillionIsReferred() {
        UnderwritingResult result = evaluate(TestApplicants.standard().sumAssured(1_500_000));

        assertThat(result.decision()).isEqualTo(Decision.REFER);
        assertThat(result.reasons()).containsExactly("FINANCIAL_UNDERWRITING");
    }

    @Test
    void declinedApplicantInAHazardousJobStaysDeclined() {
        UnderwritingResult result = evaluate(TestApplicants.aged(70).termYears(5).occupation("PILOT"));

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("AGE_OUT_OF_RANGE", "HAZARDOUS_OCCUPATION");
    }

    @Test
    void smokerIsAcceptedOnStandardTerms() {
        UnderwritingResult result = evaluate(TestApplicants.standard().smokerStatus(com.protection.quote.SmokerStatus.SMOKER));

        assertThat(result.decision()).isEqualTo(Decision.ACCEPT);
    }

    // Regression tests for the problems found in review

    @Test
    void ageIsAgeLastBirthdayNotTheDifferenceInYears() {
        // Turns 66 tomorrow: 65 today, so not declined for age (a year subtraction says 66)
        UnderwritingResult result = evaluate(TestApplicants.standard()
                .dateOfBirth(QUOTE_DATE.minusYears(66).plusDays(1)).termYears(5));

        assertThat(result.decision()).isEqualTo(Decision.ACCEPT);
    }

    @Test
    void coverEndingAtExactlySeventyFiveIsAllowed() {
        UnderwritingResult result = evaluate(TestApplicants.aged(40).termYears(35));

        assertThat(result.decision()).isEqualTo(Decision.ACCEPT);
    }

    @Test
    void bmiJustOverThirtyFiveIsReferredEvenThoughItRoundsDownToAWholeNumber() {
        UnderwritingResult result = evaluate(TestApplicants.standard().heightCm(175).weightKg(108.5)); // 35.4

        assertThat(result.decision()).isEqualTo(Decision.REFER);
        assertThat(result.reasons()).containsExactly("BMI_OUTSIDE_STANDARD");
    }

    @Test
    void bmiJustOverFortyIsDeclined() {
        UnderwritingResult result = evaluate(TestApplicants.standard().heightCm(175).weightKg(123.5)); // 40.3

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
    }

    @Test
    void occupationIsMatchedByValueIgnoringCaseAndSpaces() {
        String typedByAdviser = new StringBuilder(" pi").append("lot ").toString();

        UnderwritingResult result = evaluate(TestApplicants.standard().occupation(typedByAdviser));

        assertThat(result.decision()).isEqualTo(Decision.REFER);
    }

    @Test
    void offshoreWorkersAreReferred() {
        UnderwritingResult result = evaluate(TestApplicants.standard().occupation("OFFSHORE_WORKER"));

        assertThat(result.reasons()).containsExactly("HAZARDOUS_OCCUPATION");
    }

    @Test
    void declineIsNotDowngradedByALaterRuleAndEveryReasonIsReported() {
        UnderwritingResult result = evaluate(TestApplicants.aged(17).heightCm(175).weightKg(130.0)
                .occupation("DIVER").sumAssured(2_000_000).pendingInvestigation(true));

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("AGE_OUT_OF_RANGE", "BMI_TOO_HIGH",
                "HAZARDOUS_OCCUPATION", "FINANCIAL_UNDERWRITING", "PENDING_INVESTIGATION");
    }

    @Test
    void notStatedSmokerStatusDoesNotBreakUnderwriting() {
        UnderwritingResult result = evaluate(TestApplicants.standard().smokerStatus(com.protection.quote.SmokerStatus.NOT_STATED));

        assertThat(result.decision()).isEqualTo(Decision.ACCEPT);
    }

    @Test
    void resultCannotBeChangedByTheCaller() {
        UnderwritingResult result = evaluate(TestApplicants.standard().occupation("PILOT"));

        assertThatThrownBy(() -> result.reasons().add("SOMETHING_ELSE"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    // Feature 2

    @Test
    void pendingInvestigationIsReferredAfterTheOtherReasons() {
        UnderwritingResult result = evaluate(TestApplicants.standard().occupation("MINER").pendingInvestigation(true));

        assertThat(result.decision()).isEqualTo(Decision.REFER);
        assertThat(result.reasons()).containsExactly("HAZARDOUS_OCCUPATION", "PENDING_INVESTIGATION");
    }

    @Test
    void engineRunsOnlyTheRulesItIsGivenInTheOrderGiven() {
        UnderwritingEngine occupationThenAge = new UnderwritingEngine(List.of(OccupationRule.standard(), new AgeRule()));

        UnderwritingResult result = occupationThenAge.evaluate(
                TestApplicants.aged(17).occupation("PILOT").sumAssured(2_000_000).build(), QUOTE_DATE);

        assertThat(result.decision()).isEqualTo(Decision.DECLINE);
        assertThat(result.reasons()).containsExactly("HAZARDOUS_OCCUPATION", "AGE_OUT_OF_RANGE");
    }

    @Test
    void duplicateReasonsAreReportedOnce() {
        UnderwritingRule alwaysRefers = context -> Optional.of(RuleOutcome.refer("SAME"));
        UnderwritingEngine engine = new UnderwritingEngine(List.of(alwaysRefers, alwaysRefers));

        UnderwritingResult result = engine.evaluate(TestApplicants.standard().build(), QUOTE_DATE);

        assertThat(result.reasons()).containsExactly("SAME");
    }
}
