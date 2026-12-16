package com.protection.quote;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

/** Feature 4. */
class QuoteReferenceTest {

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final MutableClock clock = new MutableClock(TestApplicants.QUOTE_INSTANT, TestApplicants.LONDON);
    private final QuoteService service = QuoteService.standard(clock, executor);

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    @Test
    void everyQuotedResponseHasItsOwnReferenceAndCanBeFound() {
        QuoteResponse first = service.getQuotes(TestApplicants.standard().build());
        QuoteResponse second = service.getQuotes(TestApplicants.standard().build());

        assertThat(first.reference()).isPresent();
        assertThat(first.reference()).isNotEqualTo(second.reference());
        assertThat(first.createdAt()).isEqualTo(TestApplicants.QUOTE_INSTANT);
        assertThat(service.findQuote(first.reference().orElseThrow())).contains(first);
    }

    @Test
    void aQuoteCanBeFoundUntilJustBeforeThirtyDaysAndNotAtThirtyDays() {
        String reference = service.getQuotes(TestApplicants.standard().build()).reference().orElseThrow();

        clock.advance(Duration.ofDays(30).minusSeconds(1));
        assertThat(service.findQuote(reference)).isPresent();

        clock.advance(Duration.ofSeconds(1));
        assertThat(service.findQuote(reference)).isEmpty();
    }

    @Test
    void declinedResponsesHaveNoReference() {
        QuoteResponse declined = service.getQuotes(TestApplicants.aged(17).build());

        assertThat(declined.reference()).isEmpty();
    }

    @Test
    void anUnknownReferenceFindsNothing() {
        assertThat(service.findQuote("no-such-reference")).isEmpty();
    }
}
