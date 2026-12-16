package com.protection.quote;

import com.protection.quote.underwriting.Decision;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Immutable: callers can't change what is stored or cached (SPEC 10). */
public record QuoteResponse(
        Optional<String> reference,
        Instant createdAt,
        Decision decision,
        List<String> reasons,
        List<Quote> quotes,
        List<UnavailableInsurer> unavailableInsurers) {

    public QuoteResponse {
        reasons = List.copyOf(reasons);
        quotes = List.copyOf(quotes);
        unavailableInsurers = List.copyOf(unavailableInsurers);
    }

    /** Derived rather than stored, so it can never disagree with the decision (SPEC 4). */
    public boolean referred() {
        return decision == Decision.REFER;
    }
}
