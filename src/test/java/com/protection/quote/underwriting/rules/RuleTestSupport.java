package com.protection.quote.underwriting.rules;

import com.protection.quote.Applicant;
import com.protection.quote.TestApplicants;
import com.protection.quote.underwriting.UnderwritingContext;

final class RuleTestSupport {

    private RuleTestSupport() {
    }

    static UnderwritingContext context(Applicant.Builder applicant) {
        return UnderwritingContext.of(applicant.build(), TestApplicants.QUOTE_DATE);
    }
}
