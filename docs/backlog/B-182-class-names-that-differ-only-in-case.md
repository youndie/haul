---
id: B-182
title: "fix(server): no two classes whose names differ only in case"
status: done
priority: P1
size: XS
stage: stage-16-mutation
---

# B-182 — fix(server): no two classes whose names differ only in case

`StackNumbers` (`server/src/main/kotlin/io/github/youndie/haul/feature/about/domain/StackNumbers.kt`, B-173) nested
two classes, `StartUp` (one start-up question) and `Startup` (the start-up block's rounds). On a file system that
ignores case — macOS, Windows — their class files are one file, the second compiled overwrites the first, and the
numbers page fails with `NoClassDefFoundError: …StackNumbers$StartUp$$serializer (wrong name: …StackNumbers$Startup$$serializer)`.
On a Mac `:server:test` failed 8 tests for it: the three of `NumbersRoutesTest`, and `UniqueIdsTest` (4) and
`TabTitlesTest` (1), which walk every page and so the numbers page too. A server jar built on a Mac carries the same
defect. Linux, where CI and the image build run, keeps both files, so nothing there saw it. Found while trying the
mutation tool kaputt on the server on a Mac.

- **Renamed, not annotated:** `StartUp` is `StartupQuestion`, `Startup` is `StartupRuns`. The JSON is unchanged —
  its keys are the fields' names, not the classes'.
- **A guard, because the compiler says nothing:** `ClassNamesTest` reads the class files of the server and the
  contract and fails on two names that differ only in case. It can only fail where both files exist, which is Linux,
  where CI runs it; on a Mac the second has already replaced the first.

- AC: compiled on a Mac, `server/build/classes` holds both `StackNumbers$StartupQuestion` and
  `StackNumbers$StartupRuns`; `ClassNamesTest` is red on Linux with the old names and green with the new; the
  server's whole suite is green on Linux.
- Anchors: `server/src/main/kotlin/io/github/youndie/haul/feature/about/domain/StackNumbers.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/ClassNamesTest.kt`.
