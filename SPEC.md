# Specification: Protection Quote Engine

This document is the source of truth. Where the code and this spec disagree, the spec is right.

The engine takes an applicant for life cover, decides whether the cover can be offered
(underwriting), then asks every insurer on the panel for a monthly premium and returns the quotes,
best first. It is called by the adviser portal. Advisers often edit one detail of an applicant (sum
assured, term, smoker status) and quote again.

---

## 1. Input and validation

An applicant has: name, date of birth, height (cm), weight (kg), smoker status (yes, no or not
stated), occupation, sum assured (£) and term (years).

A request that breaks any of these rules is invalid. It gets no decision and no quotes: the engine
throws `IllegalArgumentException` with a message that names the field.

| Field | Rule |
|---|---|
| applicant | required |
| name | required, not blank |
| date of birth | required, not after the quote date |
| height | 100 to 250 cm inclusive |
| weight | 30 to 300 kg inclusive |
| occupation | required, not blank |
| sum assured | £10,000 to £5,000,000 inclusive |
| term | 5 to 40 years inclusive |

Smoker status "not stated" is valid input.

## 2. Age

Age means **age last birthday on the quote date** (the day the quote is requested). Someone born on
10 June 2000 is 25 on 9 June 2026 and 26 on 10 June 2026.

## 3. Underwriting rules

Every rule is evaluated for every applicant, in this order:

| Rule | Condition | Outcome | Reason |
|---|---|---|---|
| R1 Age | age under 18 or over 65 | DECLINE | `AGE_OUT_OF_RANGE` |
| R2 Term | age + term is over 75 | DECLINE | `TERM_ENDS_AFTER_75` |
| R3 BMI | BMI over 40.0 | DECLINE | `BMI_TOO_HIGH` |
| R3 BMI | otherwise, BMI under 18.5 or over 35.0 | REFER | `BMI_OUTSIDE_STANDARD` |
| R4 Occupation | occupation is a hazardous occupation (below) | REFER | `HAZARDOUS_OCCUPATION` |
| R5 Sum assured | sum assured over £1,000,000 | REFER | `FINANCIAL_UNDERWRITING` |

- **BMI** is weight in kg divided by the square of height in metres, rounded half up to one decimal
  place, then compared. 175 cm and 107.3 kg is 35.03..., which rounds to 35.0: not over 35.0, so
  standard. An applicant gets at most one BMI reason.
- **Hazardous occupations:** `PILOT`, `DIVER`, `MINER`, `OFFSHORE_WORKER`. Matching ignores case and
  surrounding spaces: `" pilot "` is a pilot.
- **Smoker status never changes the decision.** It only changes the price (section 6).
- **Combining:** the overall decision is the most severe outcome of any rule: DECLINE beats REFER
  beats ACCEPT. The reasons are every reason produced, in rule order, without duplicates. An
  accepted applicant has no reasons.

## 4. What each decision means

| Decision | Quotes | `referred` |
|---|---|---|
| ACCEPT | yes | `false` |
| REFER | yes, as indicative quotes: the final price depends on an underwriter | `true` |
| DECLINE | none, and no insurer is asked for a price | `false` |

## 5. The insurer panel

| Insurer | Rating (stars) | Rate per £1,000 a year | Max sum assured | Max age at entry |
|---|---|---|---|---|
| Northstar Life | 5 | £1.20 | £2,000,000 | 60 |
| Harbour Mutual | 4 | £1.10 | £1,000,000 | 65 |
| Oakridge Assurance | 3 | £1.00 | £500,000 | 55 |

An insurer quotes only when the sum assured is **at most** its maximum and the applicant's age is
**at most** its maximum age. Insurers that are not eligible are left out silently: they are not
"unavailable".

## 6. Pricing

Each eligible insurer's monthly premium is worked out in this order:

1. **Base:** sum assured ÷ 1,000 × the insurer's rate gives the annual premium.
2. **Age:** multiply by the age factor:

   | Age | Factor |
   |---|---|
   | 18 to 29 | 1.0 |
   | 30 to 39 | 1.3 |
   | 40 to 49 | 1.9 |
   | 50 to 65 | 2.8 |

3. **Smoker:** multiply by 1.5 if the applicant smokes **or has not stated** their smoker status.
4. **Long term:** multiply by 1.1 if the term is 25 years or more.
5. **Insurer discount:** Harbour Mutual takes 10% off for applicants who have stated they do not
   smoke. No other insurer has a discount.
6. **Monthly:** divide by 12.
7. **Minimum:** if the monthly premium is under £5.00, it becomes £5.00.
8. **Policy fee:** Oakridge Assurance adds a £1.50 monthly policy fee, after the minimum.
9. **Rounding:** round half up to the penny, **once, at the end**. No step before this one rounds.

All money arithmetic is exact: no binary floating point anywhere money is calculated.

Worked example: age 30, non-smoker, £250,000 over 20 years.

| Insurer | Steps | Monthly |
|---|---|---|
| Northstar Life | 250 × 1.20 = 300; × 1.3 = 390; ÷ 12 = 32.50 | £32.50 |
| Harbour Mutual | 250 × 1.10 = 275; × 1.3 = 357.50; × 0.9 = 321.75; ÷ 12 = 26.8125 | £26.81 |
| Oakridge Assurance | 250 × 1.00 = 250; × 1.3 = 325; ÷ 12 = 27.0833...; + 1.50 = 28.5833... | £28.58 |

## 7. Ranking

Quotes are returned cheapest first. If two premiums are equal, the higher rating comes first. If the
ratings are equal too, insurer name A to Z.

## 8. When an insurer fails

If working out one insurer's price fails, that insurer is left out of the quotes and its name is
added to `unavailableInsurers`. The other insurers' quotes are still returned: one insurer can never
make the whole request fail.

## 9. Reusing decisions

To save work, an underwriting decision may be reused for a later request about an applicant with
exactly the same details on the same day. If any detail has changed, or it is another day, the
applicant must be underwritten again.

## 10. Running in production

- One `QuoteService` instance is shared by every request thread, so it must be safe to call from
  many threads at once.
- Results handed to callers must not let them change the engine's internal state.
- Logs go through a logger, never `System.out`, and never contain personal data (name, date of
  birth, health details).
