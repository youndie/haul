---
id: B-185
title: "test(server): the live feed's read bound counts from the moves' own span"
status: done
priority: P2
size: XS
stage: stage-16-mutation
---

# B-185 — test(server): the live feed's read bound counts from the moves' own span

`LiveFeedTest` › «moves are drawn once for every listener and at most once a pause» (B-164) makes twenty moves
50 ms apart and held the feed to three reads or fewer, the count for the second those moves are meant to take with a
pause of 500 ms. On a Mac under load the same moves took longer, and the feed was read four times: `the feed was read
4 times for 20 moves`. That is what the feed promises (`LiveFeed.start`: a drawing, then the pause, then a drawing of
what came meanwhile), and the test failed it for keeping its promise on a slow host.

- **The bound is counted from the span the moves took:** a drawing at the first move, one for each full pause the
  moves outlast, one more for the moves of the last pause — `span / pause + 2`. For the second the moves take on a
  quick host it is the three it was; on a slow host it grows with the span, as the drawings do.
- What it guards is unchanged: a drawing for each move is twenty reads, and is still caught.

- AC: green 3 runs of 3 on the WSL box; with the moves 80 ms apart (a slow host) the old bound is red — 4 reads over
  1.53 s, the Mac's failure — and the new one green; with a pause of zero (a drawing per move) red, 19 reads.
- Anchors: `server/src/test/kotlin/io/github/youndie/haul/feature/live/LiveFeedTest.kt`.
