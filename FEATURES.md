# Features

New requirements from the product team, **one at a time**. Finish each one with tests before you
read the next: cover everything below the current feature.

Do these **after** the review and fixes in the README. Each feature assumes the code already does
what `SPEC.md` says, and each one is much easier if the design is clean.

The time next to each feature is a target for a mid-level engineer, including the tests.

---

## Feature 1: A new insurer with a different pricing model (20 min)

**Story:** *Beacon Life is joining the panel. They don't use a rate per £1,000. They price from
their own table.*

| Beacon Life | |
|---|---|
| Rating | 4 stars |
| Max sum assured | £750,000 |
| Max age at entry | 60 |

Beacon's monthly premium:

1. Annual premium = sum assured ÷ 1,000 × the rate for the applicant's age:

   | Age | Rate per £1,000 a year |
   |---|---|
   | 18 to 29 | £0.95 |
   | 30 to 39 | £1.40 |
   | 40 to 49 | £2.30 |
   | 50 to 60 | £3.60 |

2. × 1.6 for smokers and for applicants who haven't stated their smoker status (not 1.5)
3. No long-term loading and no discount
4. ÷ 12, minimum £6.00 a month, rounded half up to the penny once, at the end

**Acceptance criteria:**

- Beacon Life is quoted, ranked and filtered like every other insurer
- Adding Beacon doesn't change the pricing code of the three existing insurers. **The next insurer
  should be a new class, not another branch in an `if`/`switch`.**
- Each insurer's pricing can be tested on its own, without the rest of the engine
- Worked example to test: age 30, non-smoker, £250,000, 20 years → 250 × 1.40 = 350 ÷ 12 = **£29.17**
- All existing tests still pass

**Hints:**

- Ask: "What varies between insurers, and what's shared?" Say which design pattern you're using
  and why.
- Is an insurer's discount or policy fee *data* or *behaviour*? Both are defensible; pick one and
  say why.

---

## Feature 2: Pluggable underwriting rules (25 min)

**Story:** *The underwriting team adds and retires rules every quarter. Adding a rule should mean
writing one small class, not editing a long method. First new rule: applicants who declare a
pending medical investigation are referred.*

**Acceptance criteria:**

- The applicant gets a new field: whether they have a pending medical investigation (yes/no)
- New rule **R6 Pending investigation:** if yes → REFER, reason `PENDING_INVESTIGATION`. It runs
  after R5.
- Every rule (R1 to R6) is its own class behind one interface, and each has its own small test
- The engine takes its rules as a list. The order of the list is the order of the reasons.
- The combining logic (most severe wins, reasons in order, no duplicates) lives in **one** place
- A rule can be left out of the engine (for example in a test) without changing any other class
- Age and BMI are each worked out in one place, not once per rule

**Hints:**

- What does a rule need as input? Only the applicant, or the applicant plus things worked out from
  it (age on the quote date, BMI)?
- What does a rule return when it passes? `null` isn't the only option.

---

## Feature 3: Insurers are remote and sometimes slow (30 min)

**Story:** *Insurers are moving their pricing behind their own APIs. A call can take a few
milliseconds, or several seconds, or never come back. Advisers must still get an answer quickly.*

**Acceptance criteria:**

- All eligible insurers are asked for a price **at the same time**, not one after another
- Each insurer gets at most **2 seconds** (configurable when the service is created)
- An insurer that doesn't answer in time is left out and listed as unavailable with reason
  `TIMEOUT`. One that throws is listed with reason `ERROR`. Change `unavailableInsurers` to carry the
  name and the reason.
- With one insurer that never answers and two that answer at once, the response arrives in about 2
  seconds, not more, and contains the two quotes
- The service doesn't create a new thread pool per request and doesn't leak threads: say who
  creates the executor that makes the calls, who shuts it down, and which kind of threads suit
  calls that mostly wait on the network
- Tests don't depend on `Thread.sleep` timing to pass reliably, and the whole test class runs in a
  few seconds

**Hints:**

- Ask: "Is a partial answer better than a slow one?" (The story says yes.)
- `CompletableFuture` has methods for timeouts. Check what happens to the slow call after you've
  stopped waiting for it.
- A fake insurer that blocks on a `CountDownLatch` until the test releases it gives you a slow
  insurer you control.

---

## Feature 4: Quote references that expire (20 min)

**Story:** *Advisers send the client a quote reference and the client comes back days later to
buy. The quote must still be retrievable, but only for 30 days.*

**Acceptance criteria:**

- Every response that contains quotes gets a unique reference and its creation time. A declined
  response gets no reference.
- `findQuote(reference)` returns the stored response for 30 days after it was created, and nothing
  after that (not `null`)
- Exactly 30 days after creation, it has expired
- The tests prove the 30-day boundary **without waiting**, and without a test-only method on the
  service
- Storing and finding quotes is safe from many threads at once

**Hints:**

- Where does "now" come from, everywhere in the engine? If the answer is "it depends on the class",
  that's worth fixing first.
- Ask: "What happens to expired quotes, do they stay in memory forever?" Saying how you'd handle it
  in production is enough.

---

## Feature 5: Decreasing cover (20 min)

**Story:** *Mortgage advisers want decreasing term cover, where the payout falls as the mortgage is
repaid. It's cheaper.*

**Acceptance criteria:**

- The applicant chooses `LEVEL` (today's behaviour, the default) or `DECREASING` cover
- Decreasing cover is priced at **60%** of the level-cover annual premium, taken after all loadings
  and discounts and before dividing by 12. The minimum premium and policy fee then apply as usual.
- Oakridge Assurance doesn't offer decreasing cover: it is left out silently, like any ineligible
  insurer
- Beacon Life uses the same 60%
- Worked example: age 30, non-smoker, £250,000, 20 years, decreasing, Northstar Life →
  390 × 0.6 = 234 ÷ 12 = **£19.50**

**Hints:**

- Which insurers offer which cover types: is that a property of the insurer or of its pricing?

---

## Questions to answer out loud afterwards

- How would you put this behind an HTTP API? What status codes for invalid input, a decline, and a
  partial result with one insurer down?
- A pricing change goes live tomorrow. How do you roll it out safely and know it's right?
- What would you log, and what metrics would you alert on, for this service?
- The engine runs on four instances behind a load balancer. What in your design still works, and
  what doesn't?
- Where did you use an interface, and where did you decide not to? Why?
