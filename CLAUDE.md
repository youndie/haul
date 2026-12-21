# Haul

An open, end-to-end marketplace storefront in Kotlin: Ktor on the JVM, kompot trees for every
screen, petich for the order, shildik for sign-in, Compose Multiplatform in the browser.

## How to start a session

1. [docs/research/research-architecture.md](docs/research/research-architecture.md) — why the system
   is built this way, the vocabulary, the sample data. A task not read against it looks like «do the
   obvious thing», which here is often wrong.
2. [backlog.md](backlog.md) and the item you are taking in `docs/backlog/`.
3. The QA cases the task touches ([docs/qa/](docs/qa/README.md)) — what the store must do there, as a
   release is walked against it. There are no feature, screen, endpoint or service documents: the code is
   the reference, and a decision goes into the research or the item.

## Modules

| Module | What it is | Targets |
|---|---|---|
| `:shared` | the contract: Haul components on the wire, `ErrorCode`, money and time — paths are the server's strings, the client follows actions | jvm, wasmJs |
| `:server` | every screen as a kompot tree, every command, the order saga, the simulators; an `application` | JVM |
| `:composeApp` | the storefront; `jvm("desktop")` draws the screenshots and is the desktop app (B-176) | wasmJs, desktop |
| `:e2e` | the whole path over HTTP against a composed stack; its `main` is the synthetic shoppers that walk it on a stand (B-31) | JVM |

One root package everywhere, `io.github.youndie.haul`; a feature lives in `feature/<name>/` in every
module it touches, and only packages several features import (`db`, `seed`, `di`, `ops`, `theme`,
`registry`, `shell`, `ui`) sit at the root (research D3a).

## What runs on every pull request

```bash
make check                                                                  # the documentation gate
./gradlew check :server:installDist :composeApp:wasmJsBrowserDistribution  # the code gate
scripts/image-check.sh                                                      # the image, its AOT cache, the page it serves
scripts/shoppers-check.sh                                                   # the synthetic shoppers' image starts and refuses an empty configuration
scripts/e2e.sh                                                              # browse, buy, receive, return over HTTP against the image
scripts/chart-check.sh                                                      # the chart renders and refuses what it must
```

A change that touches only documentation (`docs/`, `backlog.md`, `README.md`, `CLAUDE.md`) runs the
documentation gate alone in CI: the code jobs report success with their steps skipped
(`scripts/code-changed.sh`). The default branch runs everything on every push.

The server's tests, the image check and the e2e need Docker: PostgreSQL runs in Testcontainers, and the
image trains its cache against a PostgreSQL of its own (`docker/Dockerfile`). The e2e runs the image on the
host's network beside PostgreSQL and shildik, so it needs Docker on Linux
(`e2e/src/test/kotlin/io/github/youndie/haul/e2e/ComposedStack.kt` says why).

## Mutation testing

`:server:mutationTest` (kaputt, B-190) changes the server's code one small step at a time — a condition
flipped, a value returned early — and runs the tests against each change. A change no test fails on
(a *survivor*) is code the tests do not check. It is not part of `check` or CI; it answers the question
an item asks after its test and its code are written: does that test catch that code?

```bash
./gradlew :server:mutationTest -Pmutation.tests=CartRoutesTest   # the item's own tests, about a minute
./gradlew :server:mutationTest                                   # the whole suite, about eight minutes on a Mac
```

By default it mutates only the lines the branch changed against `origin/main`, uncommitted work included
(sborka's `sborka.mutation` convention, which also pins kaputt's version), so fetch first. The first form runs the baseline and every mutant against the
named test classes only — fast, and a survivor there means *those* tests miss the line, which another
test may still cover; the second form is the answer for the pull request. Both need Docker (the
baseline is the suite). The report is `server/build/reports/mutation-test/`. A survivor is either a test
to write or a mutant to explain in the item — an equivalent change, or a line no behaviour depends on.

A value computed when its class loads — a top-level or `object` property, an `object`'s `init` — is mutated in a
JVM of its own and checked by every test that reaches its file (kaputt 0.1.0.3, youndie/kaputt#1); before that a
batch reported such a mutant as a survivor falsely (B-190: `DATABASE_WENT_AWAY`'s `57P01`). A value read only from
another file can still survive unseen; `by lazy` is not treated this way.

B-125 replayed ([B-190](docs/backlog/B-190-mutation-testing-of-the-change.md)): 4 mutants on its changed lines, 42 s with its own test class, 7½
minutes with the suite; the one survivor of the first form, a parameter's default value its route always
overrides, the suite kills.

## Screenshot goldens

Goldens (`composeApp/src/desktopTest/snapshots`) are recorded on Linux, where CI verifies them: the
bundled variable fonts rasterise a few glyph edges differently on macOS (research, risk 1). Record in a
Linux checkout and commit the PNGs; `viddikVerify` runs as part of `check`.

After a change of copy, glyphs or fonts, record with `viddikRecord --force`: without it a recording keeps
any golden `viddikVerify` already accepts, and a changed word or a recut glyph is a few hundred pixels —
well under a page's tolerance — so the golden goes on showing the old text (B-84 found 24 such). Record in
a copy outside the mutagen replica (mutagen reverts files written on it), bring back only the PNGs that
changed, and look at each.

## Design references

The Claude Design canvas is a historical reference, not the acceptance criterion: the code is the source of truth
and the canvas is not caught up (research §1.6, «Decided in B-85»). `viddikDesignParity` (report-only, not part of
`check`) compares the artboards that still describe the store, `composeApp/src/desktopTest/snapshots/design/*.png`.
A decided change that takes one of them past the tolerance moves its PNG to `design/retired/` and gives its
`manifest.json` entry the `retired` line naming the decision, in the same pull request; the tolerance and the
references themselves are never changed, and no reference is re-rendered from the canvas.

## Rules

- Code, comments, KDoc, test names, exception messages, commits and pull requests in English;
  documentation in English too (research D10).
- Commits in Conventional Commits.
- A change that would make a document a lie changes the document in the same pull request.
- A library is added by the item that first needs it, not up front.
