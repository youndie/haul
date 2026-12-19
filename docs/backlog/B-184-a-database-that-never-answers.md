---
id: B-184
title: "fix(server): a database that never answers fails the start within seconds"
status: done
priority: P1
size: S
stage: stage-16-mutation
---

# B-184 — fix(server): a database that never answers fails the start within seconds

`DatabaseConfig` (B-127) promised that «a server started without one still exits at its first connection». That
holds for a database that refuses the connection. It does not hold for an address that takes the connection and never
answers: a network partition, packets dropped rather than refused. The driver gives no limit to opening a connection
(pgjdbc 42.7's `loginTimeout` is `0` by default), and the login timeout Hikari derives from its 2 s wait does not
reach it. Hikari's first connection, made as the pool is built, then waits for good: a test against a loopback socket
that accepts and says nothing hung in `ConnectionFactoryImpl.doAuthentication` for ten minutes, until it was stopped.
The bus listener (`Databases.listener`) bounded only the socket's connect and would wait the same way in the
authentication.

- **The driver is told the bound itself:** `loginTimeout` and `connectTimeout` of 1 s (`DatabaseConfig.LOGIN_TIMEOUT`),
  under the pool's 2 s, on all three ways a connection is opened: the requests' pool, the leader's pool and the bus.
  An attempt on a silent database fails inside the pool's wait with `08001` and is the cause of the pool's timeout.
- **What was believed and is not so:** a partition after the start was thought to make every page wait out all of
  Exposed's tries — the 6.02 s pages `PlacementOutageTest` saw on a Mac under Docker Desktop. The partition test
  says otherwise on Linux, before the fix as after: page one `503` in 2.03 s, the next two in 4 ms. What made those
  Mac pages 6 s is not known; this item does not explain it.
- Not covered: a statement already running on a connection when the partition comes, which waits on its socket
  without a limit (`socketTimeout` is `0`). A bound there would cut a slow query off too, and is a decision of its own.

- AC: `SilentDatabaseTest` — a pool started against a silent address fails within 5 s (before: still connecting
  after 5 s); in a partition after the start, every page `503` within B-127's 5 s; the server's suite green.
- Anchors: `server/src/main/kotlin/io/github/youndie/haul/db/Database.kt`,
  `server/src/test/kotlin/io/github/youndie/haul/SilentDatabaseTest.kt`.
