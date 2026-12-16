package com.protection.quote;

import com.protection.quote.underwriting.UnderwritingResult;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * SPEC 9: a decision is reused only for an identical applicant on the same day. Keyed by the
 * applicant record (value equality), and the whole map is dropped when the day changes, so it holds
 * at most one day of entries. Thread-safe.
 */
final class DecisionCache {

    private record Day(LocalDate date, Map<Applicant, UnderwritingResult> results) {
    }

    private final AtomicReference<Day> current = new AtomicReference<>(new Day(LocalDate.MIN, new ConcurrentHashMap<>()));

    UnderwritingResult get(Applicant applicant, LocalDate date, Supplier<UnderwritingResult> underwrite) {
        Day day = current.updateAndGet(d -> d.date().equals(date) ? d : new Day(date, new ConcurrentHashMap<>()));
        return day.results().computeIfAbsent(applicant, a -> underwrite.get());
    }
}
