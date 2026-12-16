package com.protection.quote.underwriting;

import com.protection.quote.Applicant;
import com.protection.quote.underwriting.rules.AgeRule;
import com.protection.quote.underwriting.rules.BmiRule;
import com.protection.quote.underwriting.rules.OccupationRule;
import com.protection.quote.underwriting.rules.PendingInvestigationRule;
import com.protection.quote.underwriting.rules.SumAssuredRule;
import com.protection.quote.underwriting.rules.TermRule;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Runs every rule in order and combines the outcomes: the only place combining happens (SPEC 3). */
public final class UnderwritingEngine {

    private final List<UnderwritingRule> rules;

    public UnderwritingEngine(List<UnderwritingRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static UnderwritingEngine standard() {
        return new UnderwritingEngine(List.of(
                new AgeRule(),
                new TermRule(),
                new BmiRule(),
                OccupationRule.standard(),
                new SumAssuredRule(),
                new PendingInvestigationRule()));
    }

    public UnderwritingResult evaluate(Applicant applicant, LocalDate quoteDate) {
        UnderwritingContext context = UnderwritingContext.of(applicant, quoteDate);
        Decision decision = Decision.ACCEPT;
        Set<String> reasons = new LinkedHashSet<>();
        for (UnderwritingRule rule : rules) {
            Optional<RuleOutcome> outcome = rule.evaluate(context);
            if (outcome.isPresent()) {
                decision = decision.mostSevere(outcome.get().decision());
                reasons.add(outcome.get().reason());
            }
        }
        return new UnderwritingResult(decision, List.copyOf(reasons));
    }
}
