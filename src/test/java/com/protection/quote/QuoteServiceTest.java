package com.protection.quote;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuoteServiceTest {

    private final QuoteService service = QuoteService.withDefaultPanel();

    @Test
    void acceptedApplicantGetsQuotesCheapestFirst() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard());

        assertThat(response.getDecision()).isEqualTo(Decision.ACCEPT);
        assertThat(response.isReferred()).isFalse();
        assertThat(response.getQuotes())
                .extracting(Quote::getInsurerName)
                .containsExactly("Harbour Mutual", "Oakridge Assurance", "Northstar Life");
        assertThat(response.getQuotes())
                .extracting(Quote::getMonthlyPremium)
                .containsExactly(26.81, 28.58, 32.50);
    }

    @Test
    void referredApplicantGetsIndicativeQuotesFromInsurersThatCoverTheAmount() {
        Applicant applicant = TestApplicants.standard();
        applicant.setSumAssured(1_500_000);

        QuoteResponse response = service.getQuotes(applicant);

        assertThat(response.getDecision()).isEqualTo(Decision.REFER);
        assertThat(response.isReferred()).isTrue();
        assertThat(response.getReasons()).containsExactly("FINANCIAL_UNDERWRITING");
        assertThat(response.getQuotes())
                .extracting(Quote::getInsurerName)
                .containsExactly("Northstar Life");
    }

    @Test
    void unknownSmokerStatusIsPricedAsASmoker() {
        Applicant applicant = TestApplicants.standard();
        applicant.setSmoker(null);

        QuoteResponse response = service.getQuotes(applicant);

        assertThat(response.getDecision()).isEqualTo(Decision.ACCEPT);
        assertThat(response.getQuotes())
                .extracting(Quote::getMonthlyPremium)
                .containsExactly(42.13, 44.69, 48.75);
    }

    @Test
    void oneFailingInsurerDoesNotFailTheWholeRequest() {
        PremiumCalculator harbourIsDown = new PremiumCalculator() {
            @Override
            public double monthlyPremium(Applicant applicant, Insurer insurer, int age) {
                if (insurer.getName().equals("Harbour Mutual")) {
                    throw new IllegalStateException("Harbour Mutual pricing is unavailable");
                }
                return super.monthlyPremium(applicant, insurer, age);
            }
        };
        QuoteService service = new QuoteService(new UnderwritingEngine(), harbourIsDown, List.of(
                new Insurer("Northstar Life", 5, 1.20, 2_000_000, 60),
                new Insurer("Harbour Mutual", 4, 1.10, 1_000_000, 65),
                new Insurer("Oakridge Assurance", 3, 1.00, 500_000, 55)));

        QuoteResponse response = service.getQuotes(TestApplicants.standard());

        assertThat(response.getQuotes())
                .extracting(Quote::getInsurerName)
                .containsExactly("Oakridge Assurance", "Northstar Life");
        assertThat(response.getUnavailableInsurers()).containsExactly("Harbour Mutual");
    }

    @Test
    void missingApplicantIsRejected() {
        assertThatThrownBy(() -> service.getQuotes(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
