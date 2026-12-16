package com.protection.quote;

import java.time.LocalDate;
import java.time.Period;

/** The one place age is worked out (SPEC 2). */
public final class Ages {

    private Ages() {
    }

    /** Age last birthday on the given date. */
    public static int ageOn(LocalDate dateOfBirth, LocalDate date) {
        return Period.between(dateOfBirth, date).getYears();
    }
}
