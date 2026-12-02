# Paper 26.3 compatibility

Stats 0.4.0 targets Paper 26.3 stable build 273 and Java 25. The unit tests also pass against the previous Paper 26.2 build 112 API. A loopback-only 26.3 build 273 server loaded the distribution, entered safe mode, activated SQLite, returned a successful database ping, reloaded the plugin-specific metrics opt-out and shut down cleanly. SQLite passed its integrity check. The pre-registration build reported `unregistered build`. The registered distribution embeds project ID `35846`. [Official Paper builds](https://fill.papermc.io/v3/projects/paper/versions/26.3/builds)

## Historical alpha candidate

Stats `0.3.3-alpha.1` is an unreleased source build for Minecraft/Paper 26.3. As of September 23, 2026, the newest build listed by the [official Paper downloads API](https://fill.papermc.io/v3/projects/paper/versions/26.3/builds) was build 35 in the ALPHA channel. Do not treat alpha validation as stable-build approval. The published Stats release remains `0.3.2` for Paper 26.2.

## Compatibility boundary

- The default compile and test dependency is `paper-api:26.3.build.35-alpha` on Java 25. Override it with `-PpaperApiVersion=26.2.build.112-stable` to check the previous supported API.
- `plugin.yml` retains `api-version: "26.2"` because Stats does not require a 26.3-only API. This preserves the 26.2 minimum declared to Paper; it is not evidence that every Paper build works.
- No NMS, CraftBukkit, packet, or version-specific adapter is used. Existing events, command registration, YAML configuration, and SQL backends compile with both tested APIs.
- Config version 4, database schema version 2, command names, permission nodes, table prefix, and durable spool format are unchanged. No data migration is required by this candidate.
- The [Minecraft 26.3 release notes](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-3) list new Poplar blocks, wool/concrete slabs and stairs, and other decorative blocks. The existing material classifier groups tested Poplar wood and wool/concrete variants using their material names. New decorative blocks without a matching category remain `other`. WorldEdit-style material arguments are saved only as validated material names, not as raw command text.

## Validation performed

- `clean test build` passed against Paper API 26.3 build 35 alpha and Paper API 26.2 build 112 stable. The 26.3-only material and command tests are skipped for the 26.2 API run.
- A disposable Paper 26.3 build 35 / Java 25 server loaded Stats `0.3.3-alpha.1` with the unchanged `api-version` and resolved the external MariaDB Connector/J library. After a local-only restart, it loaded that library from cache, initialized SQLite, answered `/stats status` and `/stats db ping`, handled an empty `/stats flush`, and shut down its Hikari pool cleanly.
- A separate disposable Paper 26.2 build 112 / Java 25 server loaded the same candidate JAR, answered `/stats status` in safe setup mode, and shut down normally. Active database operation was not repeated on 26.2.
- The runtime check had no players, PostgreSQL or MariaDB service, so it did not exercise actual player-event accumulation, nonempty flushes, or remote database connections. Existing automated tests cover the storage and failure paths, but a stable 26.3 build requires a fresh runtime regression pass.

## Before release or deployment

1. Wait for a Paper 26.3 stable build and repeat the clean API build, unit tests, disposable server boot, active SQLite commands, library cache restart, and clean shutdown against that exact build.
2. Exercise player join/quit, block place/break, chat counters, command normalization, movement/playtime sampling, and a nonempty flush in a disposable or staging environment. Check schema and spool replay with fixture data.
3. Validate PostgreSQL and MariaDB connectivity against test databases, including pool shutdown and transient failure recovery. Do not use a production database for compatibility testing.
4. Recheck new materials against the final 26.3 registry and adjust categories only if product semantics require a change; changing categories would change aggregate meaning for new events.
5. Verify the final JAR descriptor, ZIP integrity, Java class major, dependency exclusions and licenses, then produce a new hash. Deploy only after the complete server/plugin stack is compatible and backed up.
