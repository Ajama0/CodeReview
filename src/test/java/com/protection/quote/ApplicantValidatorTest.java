package com.protection.quote;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.protection.quote.TestApplicants.QUOTE_DATE;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicantValidatorTest {

    private static void valid(Applicant.Builder builder) {
        ApplicantValidator.validate(builder.build(), QUOTE_DATE);
    }

    private static void invalid(Applicant.Builder builder, String field) {
        assertThatThrownBy(() -> ApplicantValidator.validate(builder.build(), QUOTE_DATE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(field);
    }

    @Test
    void missingApplicantIsInvalid() {
        assertThatThrownBy(() -> ApplicantValidator.validate(null, QUOTE_DATE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("applicant");
    }

    @Test
    void blankNameAndOccupationAreInvalid() {
        invalid(TestApplicants.standard().name("  "), "name");
        invalid(TestApplicants.standard().occupation(""), "occupation");
        invalid(TestApplicants.standard().occupation(null), "occupation");
    }

    @Test
    void dateOfBirthMayBeTodayButNotTomorrow() {
        valid(TestApplicants.standard().dateOfBirth(QUOTE_DATE));
        invalid(TestApplicants.standard().dateOfBirth(QUOTE_DATE.plusDays(1)), "dateOfBirth");
        invalid(TestApplicants.standard().dateOfBirth(null), "dateOfBirth");
    }

    @Test
    void heightAndWeightLimitsAreInclusive() {
        valid(TestApplicants.standard().heightCm(100));
        valid(TestApplicants.standard().heightCm(250));
        invalid(TestApplicants.standard().heightCm(99), "heightCm");
        invalid(TestApplicants.standard().heightCm(251), "heightCm");
        valid(TestApplicants.standard().weightKg(30));
        valid(TestApplicants.standard().weightKg(300));
        invalid(TestApplicants.standard().weightKg(29.9), "weightKg");
        invalid(TestApplicants.standard().weightKg(300.1), "weightKg");
    }

    @Test
    void sumAssuredLimitsAreInclusive() {
        valid(TestApplicants.standard().sumAssured(10_000));
        valid(TestApplicants.standard().sumAssured(5_000_000));
        invalid(TestApplicants.standard().sumAssured(new BigDecimal("9999.99")), "sumAssured");
        invalid(TestApplicants.standard().sumAssured(5_000_001), "sumAssured");
        invalid(TestApplicants.standard().sumAssured(null), "sumAssured");
    }

    @Test
    void termLimitsAreInclusive() {
        valid(TestApplicants.aged(20).termYears(5));
        valid(TestApplicants.aged(20).termYears(40));
        invalid(TestApplicants.standard().termYears(4), "termYears");
        invalid(TestApplicants.standard().termYears(41), "termYears");
    }

    @Test
    void notStatedSmokerStatusIsValidButNullIsNot() {
        valid(TestApplicants.standard().smokerStatus(SmokerStatus.NOT_STATED));
        invalid(TestApplicants.standard().smokerStatus(null), "smokerStatus");
    }
}
