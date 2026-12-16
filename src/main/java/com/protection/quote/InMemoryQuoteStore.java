package com.protection.quote;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryQuoteStore implements QuoteStore {

    private final Map<String, QuoteResponse> quotes = new ConcurrentHashMap<>();

    @Override
    public void save(String reference, QuoteResponse response) {
        quotes.put(reference, response);
    }

    @Override
    public Optional<QuoteResponse> find(String reference) {
        return Optional.ofNullable(quotes.get(reference));
    }
}
