package com.protection.quote;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UnderwritingEngineTest {

    private final UnderwritingEngine engine = new UnderwritingEngine();

    @Test
    void healthyThirtyYearOldIsAccepted() {
        UnderwritingResult result = engine.evaluate(TestApplicants.standard());

        assertThat(result.getDecision()).isEqualTo(Decision.ACCEPT);
        assertThat(result.getReasons()).isEmpty();
    }

    @Test
    void seventeenYearOldIsDeclined() {
        UnderwritingResult result = engine.evaluate(TestApplicants.aged(17));

        assertThat(result.getDecision()).isEqualTo(Decision.DECLINE);
        assertThat(result.getReasons()).containsExactly("AGE_OUT_OF_RANGE");
    }

    @Test
    void sixtyFiveYearOldOnATenYearTermIsAccepted() {
        Applicant applicant = TestApplicants.aged(65);
        applicant.setTermYears(10);

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.ACCEPT);
        assertThat(result.getReasons()).isEmpty();
    }

    @Test
    void sixtySixYearOldIsDeclined() {
        Applicant applicant = TestApplicants.aged(66);
        applicant.setTermYears(5);

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.DECLINE);
        assertThat(result.getReasons()).containsExactly("AGE_OUT_OF_RANGE");
    }

    @Test
    void coverEndingAfterSeventyFiveIsDeclined() {
        Applicant applicant = TestApplicants.aged(50);
        applicant.setTermYears(30);

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.DECLINE);
        assertThat(result.getReasons()).containsExactly("TERM_ENDS_AFTER_75");
    }

    @Test
    void bmiOverFortyIsDeclined() {
        Applicant applicant = TestApplicants.standard();
        applicant.setHeightCm(175);
        applicant.setWeightKg(130.0); // BMI 42.4

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.DECLINE);
        assertThat(result.getReasons()).containsExactly("BMI_TOO_HIGH");
    }

    @Test
    void lowBmiIsReferred() {
        Applicant applicant = TestApplicants.standard();
        applicant.setWeightKg(55.0); // BMI 17.0

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.REFER);
        assertThat(result.getReasons()).containsExactly("BMI_OUTSIDE_STANDARD");
    }

    @Test
    void pilotIsReferred() {
        Applicant applicant = TestApplicants.standard();
        applicant.setOccupation("PILOT");

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.REFER);
        assertThat(result.getReasons()).containsExactly("HAZARDOUS_OCCUPATION");
    }

    @Test
    void sumAssuredOverOneMillionIsReferred() {
        Applicant applicant = TestApplicants.standard();
        applicant.setSumAssured(1_500_000);

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.REFER);
        assertThat(result.getReasons()).containsExactly("FINANCIAL_UNDERWRITING");
    }

    @Test
    void declinedApplicantInAHazardousJobStaysDeclined() {
        Applicant applicant = TestApplicants.aged(70);
        applicant.setTermYears(5);
        applicant.setOccupation("PILOT");

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.DECLINE);
        assertThat(result.getReasons()).containsExactly("AGE_OUT_OF_RANGE", "HAZARDOUS_OCCUPATION");
    }

    @Test
    void smokerIsAcceptedOnStandardTerms() {
        Applicant applicant = TestApplicants.standard();
        applicant.setSmoker(true);

        UnderwritingResult result = engine.evaluate(applicant);

        assertThat(result.getDecision()).isEqualTo(Decision.ACCEPT);
    }
}
