package com.protection.quote;

import java.util.Optional;

/** Where quotes live between the adviser's request and the client's purchase. In memory today; a database later. */
public interface QuoteStore {

    void save(String reference, QuoteResponse response);

    Optional<QuoteResponse> find(String reference);
}
