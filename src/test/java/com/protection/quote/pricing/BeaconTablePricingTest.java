package com.protection.quote.pricing;

import com.protection.quote.Applicant;
import com.protection.quote.CoverType;
import com.protection.quote.SmokerStatus;
import com.protection.quote.TestApplicants;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BeaconTablePricingTest {

    private final BeaconTablePricing beacon = new BeaconTablePricing();

    private BigDecimal price(Applicant.Builder applicant, int age) {
        return beacon.monthlyPremium(new PricingRequest(applicant.build(), age));
    }

    @Test
    void workedExampleFromTheStory() {
        assertThat(price(TestApplicants.standard(), 30)).isEqualByComparingTo("29.17"); // 350 / 12
    }

    @Test
    void smokersAndNotStatedAreLoadedSixtyPercent() {
        assertThat(price(TestApplicants.standard().smokerStatus(SmokerStatus.SMOKER), 30)).isEqualByComparingTo("46.67");
        assertThat(price(TestApplicants.standard().smokerStatus(SmokerStatus.NOT_STATED), 30)).isEqualByComparingTo("46.67");
    }

    @Test
    void noLongTermLoading() {
        assertThat(price(TestApplicants.standard().termYears(30), 30)).isEqualByComparingTo("29.17");
    }

    @Test
    void rateTableBoundaries() {
        assertThat(price(TestApplicants.aged(29), 29)).isEqualByComparingTo("19.79");             // 237.50 / 12
        assertThat(price(TestApplicants.aged(49).termYears(10), 49)).isEqualByComparingTo("47.92");
        assertThat(price(TestApplicants.aged(50).termYears(10), 50)).isEqualByComparingTo("75.00");
        assertThatThrownBy(() -> BeaconTablePricing.rateFor(61)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void minimumIsSixPounds() {
        assertThat(price(TestApplicants.aged(25).sumAssured(10_000).termYears(10), 25)).isEqualByComparingTo("6.00");
    }

    @Test
    void decreasingCoverUsesTheSameSixtyPercent() {
        assertThat(price(TestApplicants.standard().coverType(CoverType.DECREASING), 30)).isEqualByComparingTo("17.50");
    }
}
