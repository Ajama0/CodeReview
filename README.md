# Protection Quote Engine: Code Review and Fix

A mid-level practice project for a live Java round at an insurtech: underwriting rules and a quote
comparison across a panel of insurers. It's plain Java, with no framework and no AI.

> **You're on the solutions branch.** The fixed code, all five features and
> [`ANSWER_KEY.md`](ANSWER_KEY.md) are here, and `./gradlew test` is all green (95 tests). The
> exercise itself is on `main`.

## The situation

The engine has been live for a month. It's called by the adviser portal: an adviser enters an
applicant, the engine decides whether cover can be offered and returns quotes from three insurers,
cheapest first.

Support tickets are piling up:

- *"My client was declined, but she meets every rule in the underwriting guide."*
- *"The prices don't match the rate card. Sometimes they're a penny out, sometimes a lot more."*
- *"I changed my client's sum assured and quoted again, and the decision didn't change."*
- *"One insurer's pricing went down for ten minutes and the whole portal stopped quoting."*
- *"Under load we sometimes get two quotes back instead of three."*

The previous developer left. There is a spec ([`SPEC.md`](SPEC.md)), written with the underwriting
team, and a test suite that partly agrees with it.

**Your job:** find every place where the code doesn't do what the spec says, plus anything that
would hurt in production or in the next change, then fix it. **Nobody will tell you where the
problems are.** Some of them have a failing test. Most of them don't, and you'll only find those by
reading the code against the spec.

## Tech stack

- **Java 21** (language level; any newer JDK works)
- **JUnit 5, AssertJ 3, Mockito 5**
- **Gradle**, with the wrapper included
- No Spring, no database, no network

## Getting started

```bash
./gradlew test
```

Expected result on `main`: **23 tests, 6 failures.** (On Windows: `gradlew.bat test`.)

The code is in `src/main/java/com/protection/quote`. The tests are in `src/test/java/com/protection/quote`.

## How to run the session

Treat it like the real thing: own IDE, AI completion off, a timer, and talk out loud.

| Part | Time | What you do |
|---|---|---|
| 1. Explore | 10 min | Read `SPEC.md`, run the tests, read the failures out loud, find the entry point. No edits yet. |
| 2. Review | 20 min | Go through the code as if it were a colleague's pull request. Write down every problem you find, ranked by how much damage it does in production, before you fix anything. |
| 3. Fix | 60 min | Fix the problems in your order. For every bug, **first write a test that fails because of it**, then fix the code, then run the whole suite. Small commits. |
| 4. Features | 20 to 30 min each | [`FEATURES.md`](FEATURES.md): new requirements, one at a time. |

Rules for yourself:

- Don't change a test's expected value to make it pass unless the spec says the test is wrong. If
  you change one, say which section of the spec proves it.
- Some fixes will change public method signatures. That's allowed: change the tests mechanically
  (same scenarios, same expected amounts).
- Keep a list as you go (`REVIEW_NOTES.md` is a good place): the problem, the spec section, why it
  matters, how you fixed it. In a real interview this list is half the score.

## Mid-level bar

A junior answer makes the failing tests green. The mid-level answer you're aiming for:

- finds the problems with no failing test, including the ones that only show up with real data,
  real dates, or many threads at once
- ranks the problems by production impact and explains the ranking
- writes a regression test for each bug, on both sides of every boundary
- leaves the design in a state where the next change (see `FEATURES.md`) is easy: small classes with
  one job, interfaces where things vary, no logic copied in two places

## Answer key

`git checkout solutions/protection-quote-engine` shows the fixed code, the features and
`ANSWER_KEY.md` with every planted problem. **Don't open it until you're done.**

To go back to the exercise: `git checkout main`.
