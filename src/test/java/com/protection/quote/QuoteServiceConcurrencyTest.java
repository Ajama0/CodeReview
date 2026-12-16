package com.protection.quote;

import com.protection.quote.underwriting.Decision;
import com.protection.quote.underwriting.UnderwritingEngine;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** Feature 3, plus SPEC 10: one service shared by many threads. */
class QuoteServiceConcurrencyTest {

    private final ExecutorService insurerCalls = Executors.newVirtualThreadPerTaskExecutor();
    private final CountDownLatch releaseSlowInsurer = new CountDownLatch(1);

    @AfterEach
    void shutDown() {
        releaseSlowInsurer.countDown();
        insurerCalls.shutdownNow();
    }

    private static Insurer insurer(String name, com.protection.quote.pricing.PricingModel pricing) {
        return new Insurer(name, 3, new BigDecimal("5000000"), 65, EnumSet.allOf(CoverType.class), pricing);
    }

    private QuoteService serviceWith(Duration timeout, List<Insurer> panel) {
        return new QuoteService(UnderwritingEngine.standard(), panel, TestApplicants.fixedClock(), insurerCalls,
                timeout, new InMemoryQuoteStore());
    }

    @Test
    void anInsurerThatNeverAnswersIsReportedAsTimedOutAndTheOthersAreStillQuoted() {
        QuoteService service = serviceWith(Duration.ofMillis(300), List.of(
                insurer("Fast One", request -> new BigDecimal("10.00")),
                insurer("Never Answers", request -> {
                    try {
                        releaseSlowInsurer.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return new BigDecimal("1.00");
                }),
                insurer("Fast Two", request -> new BigDecimal("11.00"))));

        long start = System.nanoTime();
        QuoteResponse response = service.getQuotes(TestApplicants.standard().build());
        long tookMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

        assertThat(response.quotes()).extracting(Quote::insurerName).containsExactly("Fast One", "Fast Two");
        assertThat(response.unavailableInsurers())
                .containsExactly(new UnavailableInsurer("Never Answers", UnavailableReason.TIMEOUT));
        assertThat(tookMillis).isGreaterThanOrEqualTo(300L);
        assertThat(tookMillis).isLessThan(1_500L);
    }

    @Test
    void insurersAreCalledAtTheSameTimeNotOneAfterAnother() {
        // Each insurer waits until all three have been called. Called one after another, the first
        // would wait for ever and time out; called together, all three answer.
        CountDownLatch allCalled = new CountDownLatch(3);
        com.protection.quote.pricing.PricingModel waitsForTheOthers = request -> {
            allCalled.countDown();
            try {
                if (!allCalled.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("not called concurrently");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            return new BigDecimal("10.00");
        };
        QuoteService service = serviceWith(Duration.ofSeconds(2), List.of(
                insurer("A", waitsForTheOthers), insurer("B", waitsForTheOthers), insurer("C", waitsForTheOthers)));

        QuoteResponse response = service.getQuotes(TestApplicants.standard().build());

        assertThat(response.quotes()).hasSize(3);
        assertThat(response.unavailableInsurers()).isEmpty();
    }

    @Test
    void manyAdvisersQuotingAtOnceAllGetCompleteAnswers() throws Exception {
        QuoteService service = QuoteService.standard(TestApplicants.fixedClock(), insurerCalls);
        ExecutorService advisers = Executors.newFixedThreadPool(16);
        try {
            List<Future<QuoteResponse>> results = new ArrayList<>();
            for (int i = 0; i < 400; i++) {
                int sumAssured = 100_000 + (i % 40) * 1_000; // repeats, so the decision cache is shared too
                results.add(advisers.submit(() -> service.getQuotes(
                        TestApplicants.standard().sumAssured(sumAssured).build())));
            }
            for (Future<QuoteResponse> result : results) {
                QuoteResponse response = result.get(10, TimeUnit.SECONDS);
                assertThat(response.decision()).isEqualTo(Decision.ACCEPT);
                assertThat(response.quotes()).hasSize(4);
                assertThat(response.unavailableInsurers()).isEmpty();
            }
        } finally {
            advisers.shutdownNow();
        }
    }
}
