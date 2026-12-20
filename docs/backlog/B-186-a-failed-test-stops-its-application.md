---
id: B-186
title: "test(server): a test that fails stops the application it assembled"
status: done
priority: P2
size: S
stage: stage-16-mutation
---

# B-186 — test(server): a test that fails stops the application it assembled

A kaputt mutant in the cart domain made `FulfilmentRunnerTest` › «the application takes a Haul Pay plan's payments by
itself when fulfilment runs» fail at checkout («Haul Pay is offered for orders from $50 to $2,000»). The application
it had assembled kept running. Its fulfilment pass, every 20 ms, then met the pool the test had closed and logged
`HikariDataSource … has been closed` with its stack, for as long as the JVM lived. A mutation run that runs every
covering test in one JVM wrote 2.3–5.1 GB of that into one batch log, and the run died on it.

- **Ktor's `testApplication` stops the application only after a block that returned.** B-140 had found this and fixed
  it for `haulTest`. Five test files assembled `haulModule` through `testApplication` itself, because they needed what
  `haulTest` does not offer (fulfilment, observability, the web bundle, extra routes, the Koin graph):
  `FulfilmentRunnerTest`, `ErrorAnswersTest`, `PagePreviewTest`, `WebBundleTest`, `ObservabilityTest`.
  A probe on main, the same test with and without a failure after `startApplication()`, shows the mechanism: the
  application's job is cancelled after a block that returned and still active after one that threw, and the pass
  logged 41 times in the next second.
- **Every test that assembles `haulModule` goes through `stoppingTestApplication` now.** Inside the block it reads as
  Ktor's does (`application { }`, `client`, `startApplication()`), and the application is stopped either way.
  `haulTest` is built on it, so B-140's stop lives in one place. `ErrorAnswersTest`'s own catch-all case and
  `ProbesTest` keep Ktor's `testApplication`: they assemble no module of ours.
- Ktor's behaviour is not reported upstream from here: that is the owner's call.

- AC: `StoppingTestApplicationTest` shows both the failed and the passed block leaving the application cancelled;
  with the stop on failure removed, the failed case is red («the application is still running»). The probe through
  the new helper: job cancelled, no pass logged after the failure. On the Mac, the touched files plus
  `CheckoutRoutesTest` (55 tests) are green against Docker. CI runs the whole suite.
- Anchors: `server/src/test/kotlin/io/github/youndie/haul/testing/HaulTestApp.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/testing/StoppingTestApplicationTest.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/feature/fulfilment/FulfilmentRunnerTest.kt`.
