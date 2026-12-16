package com.protection.quote;

import com.protection.quote.pricing.PricingRequest;
import com.protection.quote.underwriting.Decision;
import com.protection.quote.underwriting.UnderwritingEngine;
import com.protection.quote.underwriting.UnderwritingResult;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Entry point used by the adviser portal. One instance is shared by every request thread: all its
 * state is immutable or thread-safe.
 *
 * <p>Everything it depends on is passed in: the rules, the panel, the clock, the executor for
 * insurer calls (owned and shut down by whoever creates the service), the per-insurer timeout and
 * the quote store. That is what makes every rule in SPEC.md testable without waiting or mocking
 * statics.
 */
public final class QuoteService {

    private static final System.Logger LOG = System.getLogger(QuoteService.class.getName());

    static final Duration QUOTE_VALIDITY = Duration.ofDays(30);

    private final UnderwritingEngine engine;
    private final List<Insurer> insurers;
    private final Clock clock;
    private final Executor executor;
    private final Duration insurerTimeout;
    private final QuoteStore store;
    private final DecisionCache decisions = new DecisionCache();

    public QuoteService(UnderwritingEngine engine, List<Insurer> insurers, Clock clock, Executor executor,
                        Duration insurerTimeout, QuoteStore store) {
        this.engine = Objects.requireNonNull(engine, "engine");
        this.insurers = List.copyOf(insurers);
        this.clock = Objects.requireNonNull(clock, "clock");
        this.executor = Objects.requireNonNull(executor, "executor");
        this.insurerTimeout = Objects.requireNonNull(insurerTimeout, "insurerTimeout");
        this.store = Objects.requireNonNull(store, "store");
    }

    /** The production wiring, apart from the clock and the executor, which the application owns. */
    public static QuoteService standard(Clock clock, Executor executor) {
        return new QuoteService(UnderwritingEngine.standard(), InsurerPanel.standard(), clock, executor,
                Duration.ofSeconds(2), new InMemoryQuoteStore());
    }

    public QuoteResponse getQuotes(Applicant applicant) {
        Instant now = clock.instant();
        LocalDate quoteDate = LocalDate.ofInstant(now, clock.getZone());
        ApplicantValidator.validate(applicant, quoteDate);

        UnderwritingResult underwriting = decisions.get(applicant, quoteDate,
                () -> engine.evaluate(applicant, quoteDate));

        if (underwriting.decision() == Decision.DECLINE) {
            LOG.log(System.Logger.Level.INFO, "Declined, reasons={0}", underwriting.reasons());
            return new QuoteResponse(Optional.empty(), now, Decision.DECLINE, underwriting.reasons(),
                    List.of(), List.of());
        }

        int age = Ages.ageOn(applicant.dateOfBirth(), quoteDate);
        PricedPanel priced = priceEligibleInsurers(new PricingRequest(applicant, age));

        String reference = UUID.randomUUID().toString();
        QuoteResponse response = new QuoteResponse(Optional.of(reference), now, underwriting.decision(),
                underwriting.reasons(), priced.quotes(), priced.unavailable());
        store.save(reference, response);

        LOG.log(System.Logger.Level.INFO, "Quoted reference={0} decision={1} quotes={2} unavailable={3}",
                reference, underwriting.decision(), priced.quotes().size(), priced.unavailable());
        return response;
    }

    /** Feature 4: found for 30 days after creation; at exactly 30 days it has expired. */
    public Optional<QuoteResponse> findQuote(String reference) {
        Instant now = clock.instant();
        return store.find(reference)
                .filter(response -> now.isBefore(response.createdAt().plus(QUOTE_VALIDITY)));
    }

    private record PricedPanel(List<Quote> quotes, List<UnavailableInsurer> unavailable) {
    }

    /**
     * SPEC 8 and Feature 3: every eligible insurer is called at once, each gets at most
     * {@code insurerTimeout}, and a slow or failing insurer is reported instead of failing the request.
     */
    private PricedPanel priceEligibleInsurers(PricingRequest request) {
        Map<Insurer, CompletableFuture<BigDecimal>> calls = new LinkedHashMap<>();
        for (Insurer insurer : insurers) {
            if (insurer.isEligible(request.applicant(), request.age())) {
                calls.put(insurer, CompletableFuture
                        .supplyAsync(() -> insurer.pricing().monthlyPremium(request), executor)
                        .orTimeout(insurerTimeout.toMillis(), TimeUnit.MILLISECONDS));
            }
        }

        List<Quote> quotes = new ArrayList<>();
        List<UnavailableInsurer> unavailable = new ArrayList<>();
        calls.forEach((insurer, call) -> {
            try {
                quotes.add(new Quote(insurer.name(), call.join(), insurer.rating()));
            } catch (CompletionException e) {
                UnavailableReason reason = e.getCause() instanceof TimeoutException
                        ? UnavailableReason.TIMEOUT
                        : UnavailableReason.ERROR;
                LOG.log(System.Logger.Level.WARNING, "Insurer {0} unavailable: {1}", insurer.name(), reason);
                unavailable.add(new UnavailableInsurer(insurer.name(), reason));
            }
        });
        quotes.sort(Quote.BEST_FIRST);
        return new PricedPanel(quotes, unavailable);
    }
}
