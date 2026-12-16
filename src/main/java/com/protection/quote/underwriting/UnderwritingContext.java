package com.protection.quote.underwriting;

import com.protection.quote.Ages;
import com.protection.quote.Applicant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** The applicant plus everything worked out once from it, so no rule recalculates age or BMI. */
public record UnderwritingContext(Applicant applicant, int age, BigDecimal bmi) {

    private static final BigDecimal CM2_PER_M2 = BigDecimal.valueOf(10_000);

    public static UnderwritingContext of(Applicant applicant, LocalDate quoteDate) {
        return new UnderwritingContext(applicant, Ages.ageOn(applicant.dateOfBirth(), quoteDate), bmi(applicant));
    }

    /** SPEC 3: kg / m², rounded half up to one decimal place, exactly once. */
    static BigDecimal bmi(Applicant applicant) {
        BigDecimal heightCmSquared = BigDecimal.valueOf((long) applicant.heightCm() * applicant.heightCm());
        return BigDecimal.valueOf(applicant.weightKg())
                .multiply(CM2_PER_M2)
                .divide(heightCmSquared, 1, RoundingMode.HALF_UP);
    }
}
