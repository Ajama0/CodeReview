package com.protection.quote;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies the underwriting rules in SPEC.md section 3 and decides ACCEPT, REFER or DECLINE.
 */
public class UnderwritingEngine {

    public UnderwritingResult evaluate(Applicant applicant) {
        List<String> reasons = new ArrayList<>();
        Decision decision = Decision.ACCEPT;

        int age = LocalDate.now().getYear() - applicant.getDateOfBirth().getYear();

        // R1: age
        if (age < 18 || age >= 65) {
            decision = Decision.DECLINE;
            reasons.add("AGE_OUT_OF_RANGE");
        }

        // R2: cover must end by 75
        if (age + applicant.getTermYears() >= 75) {
            decision = Decision.DECLINE;
            reasons.add("TERM_ENDS_AFTER_75");
        }

        // R3: BMI
        double heightM = applicant.getHeightCm() / 100.0;
        double bmi = Math.round(applicant.getWeightKg() / (heightM * heightM) * 10) / 10;
        if (bmi > 40) {
            decision = Decision.DECLINE;
            reasons.add("BMI_TOO_HIGH");
        }
        if (bmi < 18.5 || bmi > 35) {
            decision = Decision.REFER;
            reasons.add("BMI_OUTSIDE_STANDARD");
        }

        // R4: hazardous occupations
        String occupation = applicant.getOccupation();
        if (occupation == "PILOT" || occupation == "DIVER" || occupation == "MINER") {
            decision = Decision.REFER;
            reasons.add("HAZARDOUS_OCCUPATION");
        }

        // R5: large sums assured need financial underwriting
        if (applicant.getSumAssured() > 1000000) {
            if (decision != Decision.DECLINE) {
                decision = Decision.REFER;
            }
            reasons.add("FINANCIAL_UNDERWRITING");
        }

        // R6: smokers are accepted on standard terms, the loading is applied in pricing
        if (applicant.getSmoker()==null) {
            decision = Decision.ACCEPT;
        }else{
            System.out.println("Smoker loading will apply for " + applicant.getName()
                    + " born " + applicant.getDateOfBirth());
        }

        return new UnderwritingResult(decision, reasons);
    }
}
