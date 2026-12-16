package com.protection.quote.underwriting;

import java.util.Objects;

/** What a rule says when it fires. A rule that passes returns Optional.empty(). */
public record RuleOutcome(Decision decision, String reason) {

    public RuleOutcome {
        Objects.requireNonNull(decision, "decision");
        Objects.requireNonNull(reason, "reason");
    }

    public static RuleOutcome decline(String reason) {
        return new RuleOutcome(Decision.DECLINE, reason);
    }

    public static RuleOutcome refer(String reason) {
        return new RuleOutcome(Decision.REFER, reason);
    }
}
