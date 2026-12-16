package com.protection.quote.pricing;

import com.protection.quote.Applicant;
import com.protection.quote.CoverType;
import com.protection.quote.SmokerStatus;
import com.protection.quote.TestApplicants;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardPricingTest {

    private static final PricingModel NORTHSTAR = StandardPricing.builder().ratePerThousand("1.20").build();
    private static final PricingModel HARBOUR = StandardPricing.builder().ratePerThousand("1.10").nonSmokerDiscount("0.10").build();
    private static final PricingModel OAKRIDGE = StandardPricing.builder().ratePerThousand("1.00").monthlyPolicyFee("1.50").build();

    private static BigDecimal price(PricingModel model, Applicant.Builder applicant, int age) {
        return model.monthlyPremium(new PricingRequest(applicant.build(), age));
    }

    // The original scenarios, same inputs and expectations

    @Test
    void thirtyYearOldNonSmokerWithNorthstar() {
        assertThat(price(NORTHSTAR, TestApplicants.standard(), 30)).isEqualByComparingTo("32.50");
    }

    @Test
    void smokerPaysFiftyPercentMore() {
        assertThat(price(NORTHSTAR, TestApplicants.standard().smokerStatus(SmokerStatus.SMOKER), 30))
                .isEqualByComparingTo("48.75");
    }

    @Test
    void longTermsCarryATenPercentLoading() {
        assertThat(price(NORTHSTAR, TestApplicants.standard().termYears(30), 30)).isEqualByComparingTo("35.75");
    }

    @Test
    void fortyFiveYearOldIsInTheFortiesBand() {
        assertThat(price(NORTHSTAR, TestApplicants.aged(45), 45)).isEqualByComparingTo("47.50");
    }

    @Test
    void harbourMutualGivesNonSmokersTenPercentOff() {
        assertThat(price(HARBOUR, TestApplicants.standard(), 30)).isEqualByComparingTo("26.81");
    }

    @Test
    void smallPoliciesPayTheMinimumPremium() {
        assertThat(price(NORTHSTAR, TestApplicants.aged(25).sumAssured(10_000).termYears(10), 25))
                .isEqualByComparingTo("5.00");
    }

    @Test
    void oakridgeAddsItsPolicyFeeOnTopOfTheMinimum() {
        assertThat(price(OAKRIDGE, TestApplicants.aged(25).sumAssured(10_000).termYears(10), 25))
                .isEqualByComparingTo("6.50");
    }

    // Regression tests for the problems found in review

    @Test
    void ageBandsChangeOnTheRightBirthdays() {
        assertThat(price(NORTHSTAR, TestApplicants.aged(29), 29)).isEqualByComparingTo("25.00");
        assertThat(price(NORTHSTAR, TestApplicants.aged(30), 30)).isEqualByComparingTo("32.50");
        assertThat(price(NORTHSTAR, TestApplicants.aged(39), 39)).isEqualByComparingTo("32.50");
        assertThat(price(NORTHSTAR, TestApplicants.aged(40), 40)).isEqualByComparingTo("47.50");
        assertThat(price(NORTHSTAR, TestApplicants.aged(49).termYears(10), 49)).isEqualByComparingTo("47.50");
        assertThat(price(NORTHSTAR, TestApplicants.aged(50).termYears(10), 50)).isEqualByComparingTo("70.00");
    }

    @Test
    void aTermOfExactlyTwentyFiveYearsIsLoaded() {
        assertThat(price(NORTHSTAR, TestApplicants.standard().termYears(24), 30)).isEqualByComparingTo("32.50");
        assertThat(price(NORTHSTAR, TestApplicants.standard().termYears(25), 30)).isEqualByComparingTo("35.75");
    }

    @Test
    void notStatedSmokerStatusIsPricedAsASmokerAndGetsNoNonSmokerDiscount() {
        Applicant.Builder notStated = TestApplicants.standard().smokerStatus(SmokerStatus.NOT_STATED);

        assertThat(price(NORTHSTAR, notStated, 30)).isEqualByComparingTo("48.75");
        assertThat(price(HARBOUR, notStated, 30)).isEqualByComparingTo("44.69");   // 536.25 / 12 = 44.6875
    }

    @Test
    void smokersGetNoHarbourDiscount() {
        assertThat(price(HARBOUR, TestApplicants.standard().smokerStatus(SmokerStatus.SMOKER), 30))
                .isEqualByComparingTo("44.69");
    }

    @Test
    void oakridgeFeeIsAddedToAnOrdinaryPremium() {
        assertThat(price(OAKRIDGE, TestApplicants.standard(), 30)).isEqualByComparingTo("28.58"); // 27.0833 + 1.50
    }

    @Test
    void roundingHappensOnceAtTheEnd() {
        // 100.036 x 1.20 x 1.3 = 156.05616 a year. Rounded only at the end: 13.00468 -> 13.00.
        // Rounding the annual figure to 156.06 first would give 13.005 -> 13.01.
        assertThat(price(NORTHSTAR, TestApplicants.standard().sumAssured(100_036), 30)).isEqualByComparingTo("13.00");
    }

    @Test
    void premiumsComeBackInPoundsAndPence() {
        assertThat(price(HARBOUR, TestApplicants.standard(), 30).scale()).isEqualTo(2);
    }

    @Test
    void noAgeFactorOutsideTheUnderwrittenRange() {
        assertThatThrownBy(() -> StandardPricing.ageFactor(66)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StandardPricing.ageFactor(17)).isInstanceOf(IllegalArgumentException.class);
    }

    // Feature 5

    @Test
    void decreasingCoverCostsSixtyPercentOfLevelCover() {
        assertThat(price(NORTHSTAR, TestApplicants.standard().coverType(CoverType.DECREASING), 30))
                .isEqualByComparingTo("19.50");
    }

    @Test
    void decreasingCoverStillPaysTheMinimumAndTheFee() {
        Applicant.Builder small = TestApplicants.aged(25).sumAssured(10_000).termYears(10).coverType(CoverType.DECREASING);

        assertThat(price(NORTHSTAR, small, 25)).isEqualByComparingTo("5.00");
        assertThat(price(OAKRIDGE, small, 25)).isEqualByComparingTo("6.50");
    }
}
