package com.protection.quote;

import java.util.List;

public class QuoteResponse {

    private final Decision decision;
    private final List<String> reasons;
    private final List<Quote> quotes;
    private final List<String> unavailableInsurers;
    private final boolean referred;

    public QuoteResponse(Decision decision, List<String> reasons, List<Quote> quotes,
                         List<String> unavailableInsurers, boolean referred) {
        this.decision = decision;
        this.reasons = reasons;
        this.quotes = quotes;
        this.unavailableInsurers = unavailableInsurers;
        this.referred = referred;
    }

    public Decision getDecision() {
        return decision;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public List<Quote> getQuotes() {
        return quotes;
    }

    public List<String> getUnavailableInsurers() {
        return unavailableInsurers;
    }

    public boolean isReferred() {
        return referred;
    }
}
