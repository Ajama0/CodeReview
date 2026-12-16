package com.protection.quote.underwriting;

import java.util.List;

public record UnderwritingResult(Decision decision, List<String> reasons) {

    public UnderwritingResult {
        reasons = List.copyOf(reasons);
    }
}
