package com.protection.quote;

import java.util.List;

public class UnderwritingResult {

    private final Decision decision;
    private final List<String> reasons;

    public UnderwritingResult(Decision decision, List<String> reasons) {
        this.decision = decision;
        this.reasons = reasons;
    }

    public Decision getDecision() {
        return decision;
    }

    public List<String> getReasons() {
        return reasons;
    }

    @Override
    public String toString() {
        return decision + " " + reasons;
    }
}
