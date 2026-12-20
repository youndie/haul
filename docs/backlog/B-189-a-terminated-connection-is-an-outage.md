---
id: B-189
title: "fix(server): a connection the database terminated is answered 503"
status: done
priority: P2
size: XS
stage: stage-16-mutation
---

# B-189 — fix(server): a connection the database terminated is answered 503

The kaputt trial's baseline on the Mac (B-186's trial, `f1a83c5d`) failed twice in a row on one test of 610:
`DatabaseOutageTest` «a stopped database answers a page in seconds…» got `500 internal` for the first `/ui/home`
after the stop, where it expects `503 unavailable`. The page's statement had failed with
`FATAL: terminating connection due to unexpected postmaster exit`, SQLSTATE `57P01` (Hikari: «marked as broken because
of SQLSTATE(57P01)»), and `ErrorAnswers` counted only class `08` and Hikari's own timeout as an outage, so the page
logged it at `error` with its stack and reported it to katcher.

The mechanism is B-140's: Hikari does not check a connection used within its last 500 ms, and the test's `/readyz`
used one just before the stop, so a stop faster than that hands the page a connection the shutdown already
terminated. B-140 fixed it for the saga (`FailFastDataSource` under `ConnectionPatience`); a page has no patience and
answered its first failure. Docker Desktop on the Mac stops the container inside the window; the build box's Docker,
at 0.5–0.9 s (B-140), does not, and a plain `:server:test` on the Mac passed the same test the same morning.

- **`57P01` (shut down, or an operator's `pg_terminate_backend`), `57P02` (crashed) and `57P03` (starting up) are the
  outage**, as class `08` is: `503 unavailable`, a line at `info`, nothing reported. A statement the database refused
  (`23505` and the rest) stays `500`.

- AC: `ErrorAnswersTest` «a connection the database terminated is 503 unavailable, not reported»; with the `57P` states
  removed it is red (expected 503, was 500). The kaputt baseline on the Mac passes on this branch.
- Anchors: `server/src/main/kotlin/io/github/youndie/haul/ErrorAnswers.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/ErrorAnswersTest.kt`.
