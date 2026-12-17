package com.protection.quote;

/**
 * Works out one insurer's monthly premium, following SPEC.md section 6.
 */
public class PremiumCalculator {

    public double monthlyPremium(Applicant applicant, Insurer insurer, int age) {
        double annual = applicant.getSumAssured() / 1000 * insurer.getRatePerThousand();
        if (age >= 18 && age < 30) {
            annual = annual * 1.0;

        } else if (age >= 30 && age < 40) {
            annual = annual * 1.3;
        } else if (age >= 40 && age <= 50) {
            annual = annual * 1.9;
        } else {
            annual = annual * 2.8;
        }

        boolean smoker = Boolean.TRUE.equals(applicant.getSmoker());
        if (smoker) {
            annual = annual * 1.5;
        }

        if (applicant.getTermYears() > 25) {
            annual = annual * 1.1;
        }

        annual = Math.round(annual * 100) / 100.0;



        switch (insurer.getName()) {
            case "Harbour Mutual":
                if (!smoker) {
                    annual = annual * 0.9;
                }
                break;
            default:
                break;
        }

        double monthly = annual / 12;


        if (monthly < 5) {
            monthly = 5;
        }

        if ("Oakridge Assurance".equals(insurer.getName())) {
            monthly = monthly + 1.50;

        }
        return Math.round(monthly * 100) / 100.0;

    }
}
