package com.protection.quote;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PremiumCalculatorTest {

    private static final Insurer NORTHSTAR = new Insurer("Northstar Life", 5, 1.20, 2_000_000, 60);
    private static final Insurer HARBOUR = new Insurer("Harbour Mutual", 4, 1.10, 1_000_000, 65);
    private static final Insurer OAKRIDGE = new Insurer("Oakridge Assurance", 3, 1.00, 500_000, 55);

    private final PremiumCalculator calculator = new PremiumCalculator();

    @Test
    void thirtyYearOldNonSmokerWithNorthstar() {
        // 250 x 1.20 = 300.00, x 1.3 age = 390.00 a year
        double premium = calculator.monthlyPremium(TestApplicants.standard(), NORTHSTAR, 30);

        assertThat(premium).isEqualTo(32.50);
    }

    @Test
    void smokerPaysFiftyPercentMore() {
        Applicant applicant = TestApplicants.standard();
        applicant.setSmoker(true);

        double premium = calculator.monthlyPremium(applicant, NORTHSTAR, 30);

        assertThat(premium).isEqualTo(48.75);
    }

    @Test
    void longTermsCarryATenPercentLoading() {
        Applicant applicant = TestApplicants.standard();
        applicant.setTermYears(30);

        double premium = calculator.monthlyPremium(applicant, NORTHSTAR, 30);

        assertThat(premium).isEqualTo(35.75);
    }

    @Test
    void fortyFiveYearOldIsInTheFortiesBand() {
        double premium = calculator.monthlyPremium(TestApplicants.aged(45), NORTHSTAR, 45);

        assertThat(premium).isEqualTo(47.50);
    }

    @Test
    void harbourMutualGivesNonSmokersTenPercentOff() {
        double premium = calculator.monthlyPremium(TestApplicants.standard(), HARBOUR, 30);

        assertThat(premium).isEqualTo(26.81);
    }

    @Test
    void smallPoliciesPayTheMinimumPremium() {
        Applicant applicant = TestApplicants.aged(25);
        applicant.setSumAssured(10_000);
        applicant.setTermYears(10);

        double premium = calculator.monthlyPremium(applicant, NORTHSTAR, 25);

        assertThat(premium).isEqualTo(5.00);
    }

    @Test
    void oakridgeAddsItsPolicyFeeOnTopOfTheMinimum() {
        Applicant applicant = TestApplicants.aged(25);
        applicant.setSumAssured(10_000);
        applicant.setTermYears(10);

        double premium = calculator.monthlyPremium(applicant, OAKRIDGE, 25);

        assertThat(premium).isEqualTo(6.50);
    }
}
