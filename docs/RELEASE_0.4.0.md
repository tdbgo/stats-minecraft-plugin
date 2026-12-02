# Stats 0.4.0 pre-release

This testing build targets Paper 26.3 build 273 and Java 25. The latest stable release is 0.3.2.

## Changes

- The standard bStats Bukkit reporter tracks adoption, concurrent players and version distributions on the [playcity-stats dashboard](https://bstats.org/plugin/bukkit/playcity-stats/35846).
- Reporting starts only when Stats collection is active. Administrators can turn it off with `metrics.bstats.enabled: false` or the global `plugins/bStats/config.yml` setting. Check the local reporter state with `/stats status`.
- Existing configuration version 4 and database schema version 2 remain supported.

## Testing limits

- When the database stays unavailable through shutdown, activity buffered after the first failed batch can be lost. This build does not wait for the I/O executor to finish on disable.
- Opening a newer database schema can create missing tables before the version check rejects it. Use a separate test database for evaluation.
- A reload or restart within an hour can undercount distinct active minutes.
- The bundled PostgreSQL driver is 42.7.5. Review the [upstream security advisories](https://jdbc.postgresql.org/security/) before connecting to a remote PostgreSQL service.

The automated suite passed 26 tests on the Paper 26.3 API. A disposable Paper 26.3 server on Java 25 activated the reporter with project ID 35846. This verifies reporter initialization. Dashboard counts depend on submissions from participating servers.
