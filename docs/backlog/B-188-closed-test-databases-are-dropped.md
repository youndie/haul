---
id: B-188
title: "test(server): a test database is dropped once its pool is closed"
status: done
priority: P2
size: XS
stage: stage-16-mutation
---

# B-188 — test(server): a test database is dropped once its pool is closed

`PostgresHarness.freshDatabase()` makes a new database for each test that needs one and never dropped it: the
suite's container kept every database the suite had made until the JVM ended. On the Mac, one `:server:test` on
`af37de54` left 250 of them in the container, 4,496 MB of data (sampled every 15 s with `du` inside the container).
A kaputt mutation fork runs the covering tests for each of its 25 mutants in one JVM, so it made that many times
over: a fork's volume reached 8.7 GB in 22 minutes, three forks filled the Mac's disk on 19.12, and a fork that does
not stop at the first failure lives for more than an hour.

- **A database whose pool was closed is dropped at the next `freshDatabase()`.** Closing the pool is already the
  contract (B-100): a test closes what it opened, and `checkNoneLeft` is where the harness looks at what is closed.
  `DROP DATABASE … WITH (FORCE)`, for a connection a test opened past the pool. The suite's own databases that stay
  open to its end (the shared seeded one, a class's `companion` database) stay.

- AC: `PostgresHarnessTest` shows a closed database gone from the container once the next one opens; with the drop
  removed it is red («the closed database is still in the container», expected 1 but was 2). One `:server:test` on the
  Mac, same sampling: at most 4 databases in the container and 222 MB at the peak (main: 250 and 4,496 MB); the
  suite took as long (about 6 minutes each) and its 610 tests pass. CI runs the whole suite.
- Anchors: `server/src/test/kotlin/io/github/youndie/haul/testing/PostgresHarness.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/testing/PostgresHarnessTest.kt`.
