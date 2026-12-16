# Answer Key: Protection Quote Engine

> Spoilers. Finish the exercise on `main` first.

`main` has **26 planted problems**. The 6 failing tests catch 7 of them, and the rest only show up when
you read the code against `SPEC.md`. They're ranked below by production impact: how much money or
trust each one costs, how many applicants it hits, and how quietly it fails.

The "Test on main" column says whether the original suite caught it. **Hidden** means every test
passed with the bug in place.

## Ranked list

### Severity 1: wrong decisions (regulatory and insurer risk)

| # | Problem | Where on `main` | Spec | Test on main |
|---|---|---|---|---|
| 1 | **Later rules overwrite an earlier DECLINE.** Each rule sets `decision = ...` directly, so the BMI refer branch and the occupation rule turn DECLINE into REFER. A 70-year-old pilot gets "indicative quotes". | `UnderwritingEngine.evaluate` | 3 (combining) | Failing: `declinedApplicantInAHazardousJobStaysDeclined`, `bmiOverFortyIsDeclined` |
| 2 | **Declined applicants still get quotes**, and every insurer is called for them. `getQuotes` never looks at the decision before pricing. | `QuoteService.getQuotes` | 4 | Hidden |
| 3 | **Age is `now.getYear() - birthYear`**, not age last birthday. Anyone whose birthday hasn't happened yet this year is a year too old, so applicants are wrongly declined (R1, R2) around their birthday. The tests all build dates with `minusYears(n)`, which hides it. `QuoteService` works age out a second way (`Period`), so underwriting and pricing can use **different ages for the same person**. | `UnderwritingEngine`, `QuoteService` | 2 | Hidden |
| 4 | **65-year-olds are declined:** `age >= 65` instead of `age > 65`. | `UnderwritingEngine` R1 | 3 R1 | Failing: `sixtyFiveYearOldOnATenYearTermIsAccepted` |
| 5 | **Cover ending at exactly 75 is declined:** `>= 75` instead of `> 75`. The same test fails for this reason too, so fixing #4 alone doesn't turn it green. | `UnderwritingEngine` R2 | 3 R2 | Failing (same test) |
| 6 | **BMI is truncated to a whole number.** `Math.round(x * 10) / 10` is `long / int` division, assigned to a `double` after the fraction is gone. BMI 35.4 counts as 35 (standard instead of REFER), and 40.3 counts as 40 (REFER instead of DECLINE). | `UnderwritingEngine` R3 | 3 BMI | Hidden |
| 7 | **BMI over 40 gets two reasons** (no `else`), and the second one downgrades the decision (see #1). | `UnderwritingEngine` R3 | 3 BMI | Failing: `bmiOverFortyIsDeclined` |
| 8 | **Occupation compared with `==`.** It works in the tests only because `"PILOT"` literals are interned; a value typed into the portal is a different `String` object and never matches. It's also case- and space-sensitive, and `OFFSHORE_WORKER` is missing from the list. | `UnderwritingEngine` R4 | 3 R4 | Hidden |
| 9 | **Decision cache returns stale decisions.** `Applicant` is mutable and overrides `equals` without `hashCode`. An *equal* new applicant has a different identity hash, so the cache never hits (it grows forever). The *same* object edited by the adviser keeps its identity hash, so it hits and returns the old decision: "I changed the sum assured and the decision didn't change". There's no day boundary either. | `QuoteService.decisionCache`, `Applicant` | 9 | Hidden |

### Severity 2: wrong prices (money)

| # | Problem | Where on `main` | Spec | Test on main |
|---|---|---|---|---|
| 10 | **`NullPointerException` for "not stated" smoker status:** `if (applicant.getSmoker())` unboxes a `null` `Boolean`. Every applicant who skips that question crashes the request. | `UnderwritingEngine` R6 | 1, 3 | Failing: `unknownSmokerStatusIsPricedAsASmoker` |
| 11 | **"Not stated" is priced as a non-smoker** (`Boolean.TRUE.equals(...)`): no 50% loading, plus Harbour's non-smoker discount: £26.81 instead of £44.69 with Harbour, a 40% undercharge. The engine and the pricing each decide "is this a smoker?" in their own way. | `PremiumCalculator` | 6.3, 6.5 | Failing after #10 is fixed |
| 12 | **50-year-olds priced in the forties band:** `age <= 50` with factor 1.9 instead of 2.8, a 32% undercharge. | `PremiumCalculator` | 6.2 | Hidden |
| 13 | **A term of exactly 25 years isn't loaded:** `> 25` instead of `>= 25`. | `PremiumCalculator` | 6.4 | Hidden |
| 14 | **Money in `double`, rounded mid-calculation.** The annual premium is rounded to pennies before the discount and before dividing by 12, so results are a penny out (£100,036 with Northstar: 13.01 instead of 13.00). `double` can't represent most decimal amounts exactly either. | `PremiumCalculator` | 6.9 | Hidden ("a penny out" ticket) |
| 15 | **Oakridge's fee is added before the minimum** (as £18 a year on the annual premium), so small policies pay £5.00 instead of £6.50. | `PremiumCalculator` | 6.7, 6.8 | Failing: `oakridgeAddsItsPolicyFeeOnTopOfTheMinimum` |
| 16 | **Exactly-at-the-limit sums assured are excluded:** `sumAssured < max` instead of `<=`. A £1,000,000 applicant loses Harbour Mutual. | `QuoteService` filter | 5 | Hidden |
| 17 | **Ranking truncates:** `(int) (a - b)` makes any two premiums less than £1 apart compare as equal, so the order is whatever the threads produced. There's no rating or name tie-break, and it breaks the `Comparator` contract. | `QuoteService` sort | 7 | Hidden |

### Severity 3: availability and production safety

| # | Problem | Where on `main` | Spec | Test on main |
|---|---|---|---|---|
| 18 | **Race condition:** `parallelStream().forEach(quotes::add)` on an `ArrayList` from several threads. Adds get lost ("two quotes instead of three") or throw `ArrayIndexOutOfBoundsException` when the array grows. | `QuoteService` | 10 | Hidden (rare with 3 insurers) |
| 19 | **One insurer failing fails the whole request**, and `unavailableInsurers` is always empty. | `QuoteService` | 8 | Failing: `oneFailingInsurerDoesNotFailTheWholeRequest` |
| 20 | **`HashMap` shared by every request thread.** Concurrent `put`s can lose entries or corrupt the map. It's also unbounded: a memory leak. | `QuoteService.decisionCache` | 10 | Hidden |
| 21 | **Internal state leaks to callers.** `UnderwritingResult.getReasons()` returns the internal list, which is cached and handed to every later response, so one caller's `add` or `clear` changes other advisers' answers. | `UnderwritingResult`, `QuoteResponse` | 10 | Hidden |
| 22 | **Validation is almost missing:** only `null` and `sumAssured <= 0` are checked. A 3-metre applicant, a 0-year term or a date of birth in the future gets a decision. | `QuoteService` | 1 | Hidden |
| 23 | **Personal data in logs** via `System.out`: name and date of birth in the engine, and the whole `Applicant.toString()` in the service. | Both | 10 | Hidden |

### Severity 4: design (makes every next change risky)

| # | Problem | Where on `main` |
|---|---|---|
| 24 | **Untestable time:** `LocalDate.now()` is called directly, in the server's default time zone. Age and "same day" depend on the machine, and nothing can be tested across a birthday, a day change or 30 days. | `UnderwritingEngine`, `QuoteService` |
| 25 | **Insurer behaviour chosen by `switch` on the insurer's name.** Adding Beacon Life (Feature 1) means editing shared code, and renaming an insurer silently drops its discount or fee. | `PremiumCalculator` |
| 26 | **God method plus magic numbers:** every rule inline in one method with literal thresholds; age and smoker logic duplicated; `referred` stored separately from the decision, so the two can disagree; mutable classes where records fit (`Applicant`, `Insurer`, `Quote`). | Throughout |

## How the solution fixes them

- **`Applicant` is a record** (value `equals`/`hashCode`, immutable, `toString` redacted) with a
  builder. `SmokerStatus` (`SMOKER`, `NON_SMOKER`, `NOT_STATED`) replaces `Boolean`, and
  `pricedAsSmoker()` is the one place that question is answered. Fixes #9, #10, #11, #23.
- **`Clock` injected** into `QuoteService`. The quote date is worked out once and passed down;
  `Ages.ageOn` (`Period.between`) is the only age calculation. Fixes #3, #24.
- **`ApplicantValidator`** implements SPEC 1 field by field. Fixes #22.
- **Rules are classes** behind `UnderwritingRule` and return `Optional<RuleOutcome>`.
  `UnderwritingContext` computes age and BMI once (BMI in `BigDecimal`, `HALF_UP` to 1 dp).
  `UnderwritingEngine` is the only place outcomes are combined: `Decision` is declared from least
  to most severe, so `mostSevere` is one comparison, and reasons go in a `LinkedHashSet`. Fixes
  #1, #4 to #8, #26; it's also Feature 2.
- **Money is `BigDecimal`** end to end. `Money` holds the shared steps: divide by 12 at a working
  scale, apply the minimum, then one `setScale(2, HALF_UP)` at the end. Fixes #12 to #15.
- **`PricingModel` interface:** `StandardPricing` takes rate, non-smoker discount and policy fee
  as data, so there's no switch on names, and `BeaconTablePricing` is the new model. Fixes #25;
  it's also Feature 1.
- **`Insurer` is a record** with `isEligible` (`<=` on both limits plus cover type). Fixes #16; it's
  also Feature 5.
- **`Quote.BEST_FIRST`**: `comparing(premium).thenComparing(rating desc).thenComparing(name)`.
  Fixes #17.
- **Insurer calls** go through `CompletableFuture.supplyAsync(..., executor).orTimeout(...)` on an
  executor that the caller owns. Each result is collected by the calling thread, so nothing shared
  is mutated, and a failure becomes `UnavailableInsurer(name, TIMEOUT | ERROR)`. Fixes #18, #19;
  it's also Feature 3.
- **`DecisionCache`**: a `ConcurrentHashMap` keyed by the applicant record that only holds today's
  day and is swapped atomically when the date changes. Fixes #9, #20.
- **Immutable results:** `List.copyOf` in every record's compact constructor, and `referred()` is
  derived from the decision. Fixes #21, #26.
- **DECLINE returns early**, without calling insurers or creating a reference. Fixes #2.
- **Logging** uses `System.Logger` with counts and references only. Fixes #23.
- **Feature 4:** a `QuoteStore` interface with an `InMemoryQuoteStore` (`ConcurrentHashMap`). A
  quote is found while `now < createdAt + 30 days`, tested by moving a `MutableClock` instead of
  waiting.

Run it: `./gradlew test`. That's 95 tests, all green, including at least one regression test for
each bug above on both sides of every boundary.

## What a mid-level review sounds like

You don't need to find all 26 in an hour. A strong mid-level performance:

1. Runs the tests first and reads the six failures against the spec, without editing anything yet.
2. Ranks the problems by impact before fixing: wrong declines and wrong prices before naming and
   style.
3. Finds at least some of the hidden ones: the `==` on strings, the integer division in BMI, the
   `(int)` comparator, the `parallelStream` race, `equals` without `hashCode`, `LocalDate.now()`.
4. Writes a failing test *before* each fix, especially for the hidden ones, because that proves
   the bug exists.
5. Explains *why* each bug matters in production, not only that it's wrong.

## Questions you'll likely get, with short answers

- **Why not `double` for money?** Binary floating point can't represent 0.1 or most other decimal
  amounts exactly, so sums drift and a cast or `floor` can lose a penny. Use `BigDecimal` with an
  explicit `RoundingMode`, or `long` pence. Compare with `compareTo`, not `equals` (`2.0` and
  `2.00` aren't `equals`).
- **What breaks with `equals` but no `hashCode`?** Hash collections find the bucket using
  `hashCode` first, then `equals` inside the bucket. Equal objects with different hash codes land
  in different buckets, so `get` misses. A mutable key that changes after `put` also lands in the
  wrong bucket.
- **Why did `==` on strings pass the tests?** Literals are interned, so two `"PILOT"` literals are
  the same object. Strings from user input, `substring` or `StringBuilder` aren't.
- **Why is `parallelStream().forEach(list::add)` wrong?** `ArrayList` isn't thread-safe:
  `size++` isn't atomic, and growing the array can race. Use `collect(...)`, which merges per-thread
  results safely, or collect the futures and join them on one thread.
- **What does `orTimeout` do to the slow call?** It completes the *future* exceptionally. The
  task carries on running on the executor and isn't interrupted. That's why the executor is shared
  and bounded (or virtual threads), and why a real client also sets its own HTTP timeout.
- **Why inject a `Clock`?** So time is an input. Tests can pin it or move it, and production can
  set the zone explicitly instead of trusting the server's default.
- **Four instances behind a load balancer?** The in-memory `DecisionCache` still works (it's only
  an optimisation), but the in-memory `QuoteStore` doesn't: a quote created on instance A can't be
  found on instance B. Move it to a database or Redis with a 30-day TTL, which also solves expiry
  clean-up.
