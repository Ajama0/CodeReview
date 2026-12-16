package com.protection.quote.underwriting.rules;

import com.protection.quote.underwriting.RuleOutcome;
import com.protection.quote.underwriting.UnderwritingContext;
import com.protection.quote.underwriting.UnderwritingRule;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** R4: compared by value, ignoring case and surrounding spaces. The list is data, injected. */
public final class OccupationRule implements UnderwritingRule {

    private final Set<String> hazardous;

    public OccupationRule(Set<String> hazardous) {
        this.hazardous = hazardous.stream().map(OccupationRule::normalise).collect(Collectors.toUnmodifiableSet());
    }

    public static OccupationRule standard() {
        return new OccupationRule(Set.of("PILOT", "DIVER", "MINER", "OFFSHORE_WORKER"));
    }

    @Override
    public Optional<RuleOutcome> evaluate(UnderwritingContext context) {
        return hazardous.contains(normalise(context.applicant().occupation()))
                ? Optional.of(RuleOutcome.refer("HAZARDOUS_OCCUPATION"))
                : Optional.empty();
    }

    private static String normalise(String occupation) {
        return occupation.strip().toUpperCase(Locale.ROOT);
    }
}
