---
id: B-187
title: "fix(server): the driver's login timeout leaves room for a busy runner"
status: open
priority: P2
size: S
stage: stage-16-mutation
---

# B-187 — fix(server): the driver's login timeout leaves room for a busy runner

B-184 gave pgjdbc a login timeout of one second (`DatabaseConfig.LOGIN_TIMEOUT`), under the pool's two-second
`connectionTimeout`, so that a database which accepts the connection and never answers fails a start and a page in
seconds instead of never. On a hosted runner the bound was hit by a healthy database: haul#237's pull-request run of
`312f02ac` (run 50572204270, attempt 1) failed `SchemaTest` › «the migrated schema needs no further DDL for the
checkout tables» at `HikariPool$PoolInitializationException: Failed to initialize pool: Connection attempt timed out`
(`PSQLException`, the driver's login timeout), one test of 609. The push run of the same commit passed. B-186's change
does not touch that path: the test opens a pool over `PostgresHarness.freshDatabase()` and reads the schema.

- **First, how long a login takes on a hosted runner** under the suite's own load: the distribution of
  connection-open times in one `:server:test` there, not a guess. One second is a lot for a database in the same
  cluster and little for a Testcontainers PostgreSQL shared by the test forks of a two-core runner.
- **Then the bound, with its two constraints written down.** It stays under `connectionTimeout`, so that a caller's
  timeout carries the driver's failure as its cause and `FailFastDataSource` opens its window (B-127, B-184). pgjdbc
  counts it in whole seconds, so «under two seconds» can only be one. Raising it means raising `connectionTimeout`
  too, and that moves what B-127 and B-139 measured: how long a page waits in an outage, and the placement's patience.
  The item says which of those it moves and re-measures them.
- Not a retry and not a test-only timeout: the tests open their pools through `Databases.dataSource` on purpose, so
  that what they hold is what production runs.

- AC: the login-time distribution on a hosted runner in the findings; the chosen bounds with their reason in
  `DatabaseConfig`'s KDoc; `SilentDatabaseTest`, `DatabaseOutageTest`, `PlacementOutageTest` still green and their
  timings written down; `:server:test` green on three hosted-runner runs in a row.
- Anchors: `server/src/main/kotlin/io/github/youndie/haul/db/Database.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/SilentDatabaseTest.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/db/SchemaTest.kt`.
