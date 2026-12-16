package com.protection.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable: a record gives value-based equals and hashCode, so it is safe as a cache key, and an
 * adviser's edit produces a new applicant instead of changing one already underwritten.
 * Validation needs the quote date (date of birth not in the future), so it lives in
 * {@link ApplicantValidator} rather than in the constructor.
 */
public record Applicant(
        String name,
        LocalDate dateOfBirth,
        int heightCm,
        double weightKg,
        SmokerStatus smokerStatus,
        String occupation,
        BigDecimal sumAssured,
        int termYears,
        boolean pendingInvestigation,
        CoverType coverType) {

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .name(name)
                .dateOfBirth(dateOfBirth)
                .heightCm(heightCm)
                .weightKg(weightKg)
                .smokerStatus(smokerStatus)
                .occupation(occupation)
                .sumAssured(sumAssured)
                .termYears(termYears)
                .pendingInvestigation(pendingInvestigation)
                .coverType(coverType);
    }

    /** No personal data in logs (SPEC 10). */
    @Override
    public String toString() {
        return "Applicant[redacted]";
    }

    public static final class Builder {
        private String name;
        private LocalDate dateOfBirth;
        private int heightCm;
        private double weightKg;
        private SmokerStatus smokerStatus = SmokerStatus.NOT_STATED;
        private String occupation;
        private BigDecimal sumAssured;
        private int termYears;
        private boolean pendingInvestigation;
        private CoverType coverType = CoverType.LEVEL;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public Builder heightCm(int heightCm) {
            this.heightCm = heightCm;
            return this;
        }

        public Builder weightKg(double weightKg) {
            this.weightKg = weightKg;
            return this;
        }

        public Builder smokerStatus(SmokerStatus smokerStatus) {
            this.smokerStatus = smokerStatus;
            return this;
        }

        public Builder occupation(String occupation) {
            this.occupation = occupation;
            return this;
        }

        public Builder sumAssured(BigDecimal sumAssured) {
            this.sumAssured = sumAssured;
            return this;
        }

        public Builder sumAssured(long pounds) {
            return sumAssured(BigDecimal.valueOf(pounds));
        }

        public Builder termYears(int termYears) {
            this.termYears = termYears;
            return this;
        }

        public Builder pendingInvestigation(boolean pendingInvestigation) {
            this.pendingInvestigation = pendingInvestigation;
            return this;
        }

        public Builder coverType(CoverType coverType) {
            this.coverType = coverType;
            return this;
        }

        public Applicant build() {
            return new Applicant(name, dateOfBirth, heightCm, weightKg, smokerStatus, occupation,
                    sumAssured, termYears, pendingInvestigation, coverType);
        }
    }
}
