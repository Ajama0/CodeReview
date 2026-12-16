package com.protection.quote;

import com.protection.quote.pricing.PricingModel;
import com.protection.quote.underwriting.Decision;
import com.protection.quote.underwriting.UnderwritingEngine;
import com.protection.quote.underwriting.UnderwritingRule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuoteServiceTest {

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final MutableClock clock = new MutableClock(TestApplicants.QUOTE_INSTANT, TestApplicants.LONDON);
    private final QuoteService service = QuoteService.standard(clock, executor);

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    private QuoteService serviceWith(UnderwritingEngine engine, List<Insurer> panel) {
        return new QuoteService(engine, panel, clock, executor, Duration.ofSeconds(2), new InMemoryQuoteStore());
    }

    private static Insurer fixedPrice(String name, int rating, String monthly) {
        return new Insurer(name, rating, new BigDecimal("5000000"), 65, EnumSet.allOf(CoverType.class),
                request -> new BigDecimal(monthly));
    }

    private static List<Insurer> standardPanelWith(String failingInsurer) {
        List<Insurer> panel = new ArrayList<>();
        for (Insurer insurer : InsurerPanel.standard()) {
            if (insurer.name().equals(failingInsurer)) {
                PricingModel down = request -> {
                    throw new IllegalStateException(failingInsurer + " pricing is unavailable");
                };
                panel.add(new Insurer(insurer.name(), insurer.rating(), insurer.maxSumAssured(), insurer.maxAge(),
                        insurer.coverTypes(), down));
            } else {
                panel.add(insurer);
            }
        }
        return panel;
    }

    // The original scenarios, same inputs and amounts (Beacon Life has joined the panel since)

    @Test
    void acceptedApplicantGetsQuotesCheapestFirst() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard().build());

        assertThat(response.decision()).isEqualTo(Decision.ACCEPT);
        assertThat(response.referred()).isFalse();
        assertThat(response.quotes())
                .extracting(Quote::insurerName)
                .containsExactly("Harbour Mutual", "Oakridge Assurance", "Beacon Life", "Northstar Life");
        assertThat(response.quotes())
                .extracting(Quote::monthlyPremium)
                .containsExactly(new BigDecimal("26.81"), new BigDecimal("28.58"), new BigDecimal("29.17"),
                        new BigDecimal("32.50"));
    }

    @Test
    void referredApplicantGetsIndicativeQuotesFromInsurersThatCoverTheAmount() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard().sumAssured(1_500_000).build());

        assertThat(response.decision()).isEqualTo(Decision.REFER);
        assertThat(response.referred()).isTrue();
        assertThat(response.reasons()).containsExactly("FINANCIAL_UNDERWRITING");
        assertThat(response.quotes()).extracting(Quote::insurerName).containsExactly("Northstar Life");
    }

    @Test
    void unknownSmokerStatusIsPricedAsASmoker() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard().smokerStatus(SmokerStatus.NOT_STATED).build());

        assertThat(response.decision()).isEqualTo(Decision.ACCEPT);
        assertThat(response.quotes())
                .extracting(Quote::monthlyPremium)
                .containsExactly(new BigDecimal("42.13"), new BigDecimal("44.69"), new BigDecimal("46.67"),
                        new BigDecimal("48.75"));
    }

    @Test
    void oneFailingInsurerDoesNotFailTheWholeRequest() {
        QuoteService service = serviceWith(UnderwritingEngine.standard(), standardPanelWith("Harbour Mutual"));

        QuoteResponse response = service.getQuotes(TestApplicants.standard().build());

        assertThat(response.quotes())
                .extracting(Quote::insurerName)
                .containsExactly("Oakridge Assurance", "Beacon Life", "Northstar Life");
        assertThat(response.unavailableInsurers())
                .containsExactly(new UnavailableInsurer("Harbour Mutual", UnavailableReason.ERROR));
    }

    @Test
    void missingApplicantIsRejected() {
        assertThatThrownBy(() -> service.getQuotes(null)).isInstanceOf(IllegalArgumentException.class);
    }

    // Regression tests for the problems found in review

    @Test
    void invalidInputGetsNoDecision() {
        assertThatThrownBy(() -> service.getQuotes(TestApplicants.standard().sumAssured(5_000).build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sumAssured");
    }

    @Test
    void declinedApplicantGetsNoQuotesAndNoInsurerIsAsked() {
        AtomicInteger calls = new AtomicInteger();
        Insurer counting = new Insurer("Counting", 3, new BigDecimal("5000000"), 65, EnumSet.allOf(CoverType.class),
                request -> {
                    calls.incrementAndGet();
                    return new BigDecimal("10.00");
                });
        QuoteService service = serviceWith(UnderwritingEngine.standard(), List.of(counting));

        QuoteResponse response = service.getQuotes(TestApplicants.aged(17).build());

        assertThat(response.decision()).isEqualTo(Decision.DECLINE);
        assertThat(response.quotes()).isEmpty();
        assertThat(response.referred()).isFalse();
        assertThat(calls.get()).isEqualTo(0);
    }

    @Test
    void sumAssuredExactlyAtAnInsurersMaximumIsQuoted() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard().sumAssured(1_000_000).build());

        assertThat(response.decision()).isEqualTo(Decision.ACCEPT);
        assertThat(response.quotes()).extracting(Quote::insurerName)
                .containsExactlyInAnyOrder("Harbour Mutual", "Northstar Life");
    }

    @Test
    void ageExactlyAtAnInsurersMaximumIsQuoted() {
        QuoteResponse response = service.getQuotes(TestApplicants.aged(55).termYears(10).build());

        assertThat(response.quotes()).extracting(Quote::insurerName).contains("Oakridge Assurance");
        assertThat(service.getQuotes(TestApplicants.aged(56).termYears(10).build()).quotes())
                .extracting(Quote::insurerName).doesNotContain("Oakridge Assurance");
    }

    @Test
    void premiumsLessThanAPoundApartAreStillRankedAndTiesUseRatingThenName() {
        QuoteService service = serviceWith(UnderwritingEngine.standard(), List.of(
                fixedPrice("Zeta", 3, "10.40"),
                fixedPrice("Bravo", 5, "10.10"),
                fixedPrice("Alpha", 5, "10.10"),
                fixedPrice("Aardvark", 2, "10.10"),
                fixedPrice("Echo", 1, "10.09")));

        QuoteResponse response = service.getQuotes(TestApplicants.standard().build());

        assertThat(response.quotes()).extracting(Quote::insurerName)
                .containsExactly("Echo", "Alpha", "Bravo", "Aardvark", "Zeta");
    }

    @Test
    void anEditedApplicantIsUnderwrittenAgain() {
        Applicant original = TestApplicants.standard().build();
        assertThat(service.getQuotes(original).decision()).isEqualTo(Decision.ACCEPT);

        Applicant edited = original.toBuilder().sumAssured(1_500_000).build();

        assertThat(service.getQuotes(edited).decision()).isEqualTo(Decision.REFER);
    }

    @Test
    void anIdenticalApplicantReusesTheDecisionOnlyOnTheSameDay() {
        AtomicInteger evaluations = new AtomicInteger();
        UnderwritingRule counting = context -> {
            evaluations.incrementAndGet();
            return Optional.empty();
        };
        QuoteService service = serviceWith(new UnderwritingEngine(List.of(counting)), InsurerPanel.standard());

        service.getQuotes(TestApplicants.standard().build());
        service.getQuotes(TestApplicants.standard().build()); // a new but equal object
        assertThat(evaluations.get()).isEqualTo(1);

        clock.advance(Duration.ofDays(1));
        service.getQuotes(TestApplicants.standard().build());
        assertThat(evaluations.get()).isEqualTo(2);
    }

    @Test
    void callersCannotChangeTheResponse() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard().occupation("PILOT").build());

        assertThatThrownBy(() -> response.reasons().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> response.quotes().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void applicantToStringHasNoPersonalData() {
        String text = TestApplicants.standard().build().toString();

        assertThat(text).doesNotContain("Sam");
        assertThat(text).doesNotContain("1996");
    }

    // Feature 5

    @Test
    void oakridgeIsLeftOutOfDecreasingCoverQuotes() {
        QuoteResponse response = service.getQuotes(TestApplicants.standard().coverType(CoverType.DECREASING).build());

        assertThat(response.quotes()).extracting(Quote::insurerName)
                .containsExactly("Harbour Mutual", "Beacon Life", "Northstar Life");
        assertThat(response.unavailableInsurers()).isEmpty();
    }
}
