---
id: B-183
title: "test(server): the outage test fails the database the same way on every host"
status: done
priority: P1
size: XS
stage: stage-16-mutation
---

# B-183 — test(server): the outage test fails the database the same way on every host

`ObservabilityTest` › «a database outage answered 503 to every page files nothing and logs no stack per page» (B-148)
stood in for an outage with a pool at `127.0.0.1:1`, «nothing listens on port 1, and a connection is refused at
once», and held the pool's one warning to name that cause, `127.0.0.1:1 refused`. Where a closed port is refused —
Linux on CI, a Mac — it was green. On the WSL box the portfolio builds on (`networkingMode=mirrored`), a connection
to any closed loopback port is neither refused nor answered: it runs into the pool's 250 ms timeout, the driver's
cause is `The connection attempt failed.`, and the test failed 5 runs of 5 there, on `main` at `50a019ce`. What
the test is about held each time — every page `503` at `info` without a stack, nothing filed, one warning — only
the cause's words differed. Found when the server's suite was run on that box ahead of a kaputt trial, whose
baseline it would have failed.

- **A database that hangs up, not a port that is closed:** the test's database is a loopback socket that accepts
  every connection and closes it at once. Every host meets it the same way, at once, and the driver names the same
  cause, so the warning is held to that.
- Rejected: dropping the check on the cause — it is what B-148 asks of the warning, that it says what the database's
  address answered.
- Not covered: the warning's own words, «connections refused for … at a time», which it says whatever the cause; it
  is read by people, and the cause beside it is the fact.

- AC: the test is green on the WSL box three runs of three, and in CI; with the closed port back it is red on the
  box again.
- Anchors: `server/src/test/kotlin/io/github/youndie/haul/ops/ObservabilityTest.kt`.
