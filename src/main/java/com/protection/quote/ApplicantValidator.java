package com.protection.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

/** SPEC 1. Invalid input is the caller's mistake, so it fails fast and names the field. */
public final class ApplicantValidator {

    private static final BigDecimal MIN_SUM_ASSURED = new BigDecimal("10000");
    private static final BigDecimal MAX_SUM_ASSURED = new BigDecimal("5000000");

    private ApplicantValidator() {
    }

    public static void validate(Applicant applicant, LocalDate quoteDate) {
        require(applicant != null, "applicant is required");
        require(applicant.name() != null && !applicant.name().isBlank(), "name is required");
        require(applicant.dateOfBirth() != null, "dateOfBirth is required");
        require(!applicant.dateOfBirth().isAfter(quoteDate), "dateOfBirth must not be in the future");
        require(applicant.heightCm() >= 100 && applicant.heightCm() <= 250, "heightCm must be 100 to 250");
        require(applicant.weightKg() >= 30 && applicant.weightKg() <= 300, "weightKg must be 30 to 300");
        require(applicant.smokerStatus() != null, "smokerStatus is required (use NOT_STATED)");
        require(applicant.occupation() != null && !applicant.occupation().isBlank(), "occupation is required");
        require(applicant.sumAssured() != null, "sumAssured is required");
        require(applicant.sumAssured().compareTo(MIN_SUM_ASSURED) >= 0
                && applicant.sumAssured().compareTo(MAX_SUM_ASSURED) <= 0,
                "sumAssured must be 10,000 to 5,000,000");
        require(applicant.termYears() >= 5 && applicant.termYears() <= 40, "termYears must be 5 to 40");
        require(applicant.coverType() != null, "coverType is required");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
