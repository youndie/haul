---
id: B-190
title: "chore(server): mutation testing of the change an item makes"
status: done
priority: P2
size: S
stage: stage-16-mutation
---

# B-190 — chore(server): mutation testing of the change an item makes

The mutation trial (B-182…B-189) ran kaputt over the server from a local copy of its source, and every run
mutated whole files: the cart's domain alone was 233 mutants and 39 minutes on the Mac, with the suite's
seven-minute baseline in front of it. That answers «how good are the tests», once. An item asks something
smaller after its test and its code are written — does *that* test catch *that* code — and needs the answer
in a minute, the way a Rust crate gets it from cargo-mutants.

The portfolio's fork of kaputt (youndie/kaputt, branch `snapshots`) publishes what the trial needed and the
original does not: Kotlin 2.5, a mutant stopped at its first failing test, the trial's three fixes, and two
switches for exactly that question — mutants only on the lines changed since a ref, and a baseline and
mutant runs limited to named test classes. Its snapshots go to the portfolio's repository as
`io.github.youndie.kaputt` 0.1.0.<run>; the plugin id stays the original's `dev.pott.kaputt`.

- **The plugin on the server**, from the catalog (`kaputt` 0.1.0.2), its marker admitted by the plugin
  repository's filter (`settings.gradle.kts`: a marker's group is the plugin id). It instruments nothing
  unless `mutationTest` is asked for, so `check`, the distribution and the image do not change.
- **The default is the branch's change**: `since = origin/main`, changed lines only (`server/build.gradle.kts`).
  `-Pmutation.changedLines=false` and `-Pmutation.since=<ref>` widen it.
- **How to use it** is CLAUDE.md, «Mutation testing»: the item's own test classes first, the whole suite for
  the pull request. Not in CI: the suite's baseline alone is minutes, and the gate is the tests themselves.

Measured on the Mac (M1, parallelism 3, each run once), replaying B-125 — its server change reverse-applied and
applied again on the trial branch, `since` at the commit before it:

| run | mutants | time | killed / survived |
|---|---|---|---|
| whole files touched (the trial's way) | 145 | 932 s | 106 / 39 |
| changed lines, whole suite | 4 | 448 s (baseline 427 s) | 4 / 0 |
| changed lines, `CartRoutesTest` only | 4 | 42 s (baseline 10.5 s) | 3 / 1 |

The survivor of the last run is `CartCommands.kt:36`, `lineOnly: Boolean = false` made `true`: the route always
passes `lineOnly`, so `CartRoutesTest` never executes the default, and another test does.

**On main's last change** (#240, B-189: `57P01…57P03` answered as an outage), `-Pmutation.since=origin/main~1
-Pmutation.tests=ErrorAnswersTest`: 16 mutants, 1 min 42 s, 13 killed and 3 survived, all three in
`DATABASE_WENT_AWAY`. Two are real — `ErrorAnswersTest` throws only `57P01`, so `57P02` and `57P03` could leave the
set unnoticed. The third, `57P01` itself, is the test's own case, and with `-Pmutation.batchSize=1` it is killed:
the set is built once when its file's class loads, inside a batch's shared JVM, before the mutant meant to change
it is switched on. A defect in kaputt, not in the tests; CLAUDE.md says to re-run such a survivor alone.

- AC: `./gradlew check` is unchanged by the plugin (CI on this branch); `:server:mutationTest` resolves the
  plugin, its compiler plugin and its runtime from the portfolio's repository and finishes on this branch.
