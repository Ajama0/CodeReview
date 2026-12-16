package com.protection.quote;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AgesTest {

    @Test
    void ageGoesUpOnTheBirthdayNotOnNewYearsDay() {
        LocalDate born = LocalDate.of(2000, 6, 10);

        assertThat(Ages.ageOn(born, LocalDate.of(2026, 1, 1))).isEqualTo(25);
        assertThat(Ages.ageOn(born, LocalDate.of(2026, 6, 9))).isEqualTo(25);
        assertThat(Ages.ageOn(born, LocalDate.of(2026, 6, 10))).isEqualTo(26);
    }

    @Test
    void leapDayBabiesAgeOnTheFirstOfMarchInOtherYears() {
        LocalDate born = LocalDate.of(2000, 2, 29);

        assertThat(Ages.ageOn(born, LocalDate.of(2025, 2, 28))).isEqualTo(24);
        assertThat(Ages.ageOn(born, LocalDate.of(2025, 3, 1))).isEqualTo(25);
    }
}
