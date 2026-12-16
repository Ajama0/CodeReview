package com.protection.quote.pricing;

import com.protection.quote.Applicant;

/** Age is passed in, worked out once on the quote date, so pricing never reads the clock. */
public record PricingRequest(Applicant applicant, int age) {
}
