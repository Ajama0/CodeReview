package com.protection.quote;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class TestApplicants {

    public static final ZoneId LONDON = ZoneId.of("Europe/London");
    /** Every test quotes on this day, so ages never depend on when the suite runs. */
    public static final LocalDate QUOTE_DATE = LocalDate.of(2026, 6, 15);
    public static final Instant QUOTE_INSTANT = QUOTE_DATE.atTime(10, 0).atZone(LONDON).toInstant();

    private TestApplicants() {
    }

    public static Clock fixedClock() {
        return Clock.fixed(QUOTE_INSTANT, LONDON);
    }

    /** Age 30 on the quote date, 180 cm, 75 kg (BMI 23.1), non-smoker, accountant, £250,000 over 20 years, level cover. */
    public static Applicant.Builder standard() {
        return Applicant.builder()
                .name("Sam Taylor")
                .dateOfBirth(QUOTE_DATE.minusYears(30))
                .heightCm(180)
                .weightKg(75.0)
                .smokerStatus(SmokerStatus.NON_SMOKER)
                .occupation("ACCOUNTANT")
                .sumAssured(250_000)
                .termYears(20);
    }

    public static Applicant.Builder aged(int years) {
        return standard().dateOfBirth(QUOTE_DATE.minusYears(years));
    }
}
