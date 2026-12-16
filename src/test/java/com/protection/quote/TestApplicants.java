package com.protection.quote;

import java.time.LocalDate;

final class TestApplicants {

    private TestApplicants() {
    }

    /** Age 30 today, 180 cm, 75 kg (BMI 23.1), non-smoker, accountant, £250,000 over 20 years. */
    static Applicant standard() {
        return new Applicant("Sam Taylor", LocalDate.now().minusYears(30), 180, 75.0, false,
                "ACCOUNTANT", 250_000, 20);
    }

    static Applicant aged(int years) {
        Applicant applicant = standard();
        applicant.setDateOfBirth(LocalDate.now().minusYears(years));
        return applicant;
    }
}
