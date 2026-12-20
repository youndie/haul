---
id: B-191
title: "test(server): every state of a terminated connection is answered 503 under test"
status: done
priority: P3
size: XS
stage: stage-16-mutation
---

# B-191 — test(server): every state of a terminated connection is answered 503 under test

B-189 made three SQLSTATEs an outage — `57P01` (shut down), `57P02` (crashed), `57P03` (starting up) — and
`ErrorAnswersTest` throws only the first. B-190's first run on main (`-Pmutation.since=origin/main~1
-Pmutation.tests=ErrorAnswersTest`, the Mac, `-Pmutation.batchSize=1`) left two survivors, both in
`ErrorAnswers.kt`'s `DATABASE_WENT_AWAY`: `"57P02"` and `"57P03"` replaced with `""`. Either state could leave the
set and a crashed or restarting database would answer `500 internal` and be reported to katcher as a bug again,
with every test green.

- A route per state (or one parameterised by it) in `ErrorAnswersTest`, each asserting `503 unavailable`, nothing
  reported; `23505` stays the `500` case.
- AC: `./gradlew :server:mutationTest -Pmutation.since=f1a83c5d
  -Pmutation.tests=ErrorAnswersTest -Pmutation.batchSize=1` leaves no survivor on `DATABASE_WENT_AWAY`; each
  state removed from the set by hand turns its case red.
  (`f1a83c5d` is main just before B-189; `batchSize=1` until youndie/kaputt#1 — in a batch, `57P01` itself is
  reported as a survivor, falsely.)

**Done.** The route takes the state, `ErrorAnswersTest` asks it for each of `57P01`, `57P02`, `57P03` with what
PostgreSQL says for it, and expects `503 unavailable`, nothing reported, one quiet line. The AC run on the Mac:
16 mutants on the lines changed since `f1a83c5d`, 16 killed in 45 s — all three `DATABASE_WENT_AWAY` strings among
them; before the test, `57P02` and `57P03` survived the same run (B-190).
