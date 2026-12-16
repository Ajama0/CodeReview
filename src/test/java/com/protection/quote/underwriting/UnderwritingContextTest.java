package com.protection.quote.underwriting;

import com.protection.quote.TestApplicants;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class UnderwritingContextTest {

    private static BigDecimal bmi(int heightCm, double weightKg) {
        return UnderwritingContext.bmi(TestApplicants.standard().heightCm(heightCm).weightKg(weightKg).build());
    }

    @Test
    void bmiIsRoundedHalfUpToOneDecimalPlace() {
        assertThat(bmi(180, 75.0)).isEqualByComparingTo("23.1");   // 23.148
        assertThat(bmi(175, 107.3)).isEqualByComparingTo("35.0");  // 35.036
        assertThat(bmi(175, 108.5)).isEqualByComparingTo("35.4");  // 35.428, not 35
        assertThat(bmi(200, 74.0)).isEqualByComparingTo("18.5");   // exactly 18.5
    }

    @Test
    void ageIsWorkedOutOnTheQuoteDate() {
        UnderwritingContext context = UnderwritingContext.of(
                TestApplicants.standard().dateOfBirth(TestApplicants.QUOTE_DATE.minusYears(30).plusDays(1)).build(),
                TestApplicants.QUOTE_DATE);

        assertThat(context.age()).isEqualTo(29);
    }
}
