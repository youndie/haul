---
id: B-192
title: "test(server): every connection the server opens is bounded under test, not only the requests' pool"
status: open
priority: P3
size: S
stage: stage-16-mutation
---

# B-192 — test(server): every connection the server opens is bounded under test, not only the requests' pool

The kaputt rollout (youndie/kaputt#5) replayed B-184 (`ddf4a1da`) and B-189 (`fd42cbdf`) on the lines they
changed. The run was on the Mac, on kaputt `0.1.0.9` through sborka's convention:

```
./gradlew :server:mutationTest -Pmutation.since=ddf4a1da~1 \
  -Pmutation.tests=ErrorAnswersTest,SilentDatabaseTest,DatabaseOutageTest,NumbersRoutesTest,LeaderTest,PostgresBusTest,ServerConfigTest
```

It placed 28 mutants: 22 were killed and 6 survived, in 229 s. All six survivors are in `db/Database.kt`, and each
was read:

- **`leaseSource`, line 104.** Two mutants: `addDataSourceProperty` removed, and the `driverTimeouts()` loop
  removed. The leader election's pool can lose the driver's bounds and no test notices. Against a silent
  database, its first connection would hang the way the server's start hung before B-184.
- **`listener`, line 125.** The `driverTimeouts()` loop removed. The bus's own connection is in the same
  position.
- **`LOGIN_TIMEOUT`, line 52.** `1` → `2` survives. At two seconds the driver's limit equals the pool's
  `CONNECTION_TIMEOUT`, so B-184's rule "under the pool's wait" no longer holds. The pool's own timeout then
  fails the start first, without the driver's `08001` as its cause. `SilentDatabaseTest`'s start case asserts
  that the start fails and how quickly, but not why.
- **The request pool's `ApplicationName`, line 77.** The name is replaced with `""`. `LeaderTest` and
  `PostgresBusTest` find their sessions by `application_name`, but nothing reads the request pool's.

What to add:

- **A silent-database case for `leaseSource` and for `listener`.** Each one's first connection fails within
  `LOGIN_TIMEOUT` plus a margin, in the same way as the start case.
- **The start case asserts its cause:** the pool's failure carries the driver's `08001` (a connection attempt
  timed out). It must not be the pool's own timeout.
- **The request pool's connections are found by their name in `pg_stat_activity`.** This belongs in an existing
  database test.

Not holes:

- `"connectTimeout"` → `""` (line 57). pgjdbc's `loginTimeout` bounds the whole attempt, and every silent case
  passes without the key. What `connectTimeout` adds is a bound on the socket of an attempt `loginTimeout`
  already abandoned, which no test can see without counting threads. Check this by hand when the item is
  worked: remove the key and run `SilentDatabaseTest`.

AC: the replay above leaves no survivor except the one named in "Not holes". Each mutant named here, applied by
hand, turns at least one test red.

The rollout's first run of the same range, on kaputt `0.1.0.8`, reported 63 mutants. 35 of them sat in
kotlinx.serialization's `$serializer` for `feature/about/domain/StackNumbers.kt` (its descriptor's name, element
count and `addElement` flags), and 8 of those survived. That code is the plugin's, not this repository's, and
kaputt `0.1.0.9` no longer mutates it (youndie/kaputt#8).
