package com.protection.quote;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Entry point used by the adviser portal. One instance is shared by every request thread.
 */
public class QuoteService {

    private final UnderwritingEngine engine;
    private final PremiumCalculator calculator;
    private final List<Insurer> insurers;
    private final Map<Applicant, UnderwritingResult> decisionCache = new HashMap<>();

    public QuoteService(UnderwritingEngine engine, PremiumCalculator calculator, List<Insurer> insurers) {
        this.engine = engine;
        this.calculator = calculator;
        this.insurers = insurers;
    }

    public static QuoteService withDefaultPanel() {
        return new QuoteService(new UnderwritingEngine(), new PremiumCalculator(), List.of(
                new Insurer("Northstar Life", 5, 1.20, 2_000_000, 60),
                new Insurer("Harbour Mutual", 4, 1.10, 1_000_000, 65),
                new Insurer("Oakridge Assurance", 3, 1.00, 500_000, 55)));
    }

    public QuoteResponse getQuotes(Applicant applicant) {
        if (applicant == null) {
            throw new IllegalArgumentException("applicant is required");
        }
        if (applicant.getSumAssured() <= 0) {
            throw new IllegalArgumentException("sum assured must be positive");
        }

        UnderwritingResult result = decisionCache.get(applicant);
        if (result == null) {
            result = engine.evaluate(applicant);
            decisionCache.put(applicant, result);
        }

        int age = Period.between(applicant.getDateOfBirth(), LocalDate.now()).getYears();

        List<Quote> quotes = new ArrayList<>();
        insurers.parallelStream()
                .filter(insurer -> applicant.getSumAssured() < insurer.getMaxSumAssured()
                        && age <= insurer.getMaxAge())
                .forEach(insurer -> {
                    double premium = calculator.monthlyPremium(applicant, insurer, age);
                    quotes.add(new Quote(insurer.getName(), premium, insurer.getRating()));
                });

        quotes.sort((a, b) -> (int) (a.getMonthlyPremium() - b.getMonthlyPremium()));

        System.out.println("Quoted " + applicant + ": " + quotes);

        return new QuoteResponse(result.getDecision(), result.getReasons(), quotes, new ArrayList<>(),
                result.getDecision() == Decision.REFER);
    }
}
