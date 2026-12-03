# Shared Test Core

[![Build](https://github.com/tech-wag/shared-test-core/actions/workflows/build.yml/badge.svg)](https://github.com/tech-wag/shared-test-core/actions/workflows/build.yml)
[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.24793266.svg)](https://doi.org/10.5281/zenodo.24793266)

A small, clean-room sample of a **layered, plug-and-play test automation framework**: a versioned shared core that many teams depend on, and thin team-owned projects that take only the capabilities they need.

> **This is a clean-room sample, not production code.** It was written from scratch to illustrate the design. It contains no code, configuration or data from any employer, and it implements only a few capabilities in a minimal way.

## The idea in one picture

```
 Team project (owned by each team)        Team project (owned by each team)
 ┌──────────────────────────────┐         ┌──────────────────────────────┐
 │ feature files · steps        │         │ feature files · steps        │
 │ page objects · config        │         │ config                       │
 │ stc.modules=ui,a11y          │         │ stc.modules=api,telemetry    │
 └──────────────┬───────────────┘         └──────────────┬───────────────┘
                │  depends on a pinned version            │
                ▼                                         ▼
 ┌──────────────────────────────────────────────────────────────────────┐
 │ shared-test-core (one versioned Maven artifact, owned centrally)     │
 │  api · ui (page objects, browser sessions) · a11y (axe-core, WCAG)   │
 │  telemetry (asynchronous, never blocks or fails a run)               │
 └──────────────────────────────────────────────────────────────────────┘
```

- **One artifact, modules switched on per project.** The core ships as a single Maven artifact. Each project lists the modules it uses in `shared-test-core.properties`. Using a module that is not listed fails fast with a message saying how to enable it.
- **Teams add only the libraries they need.** Third-party libraries for a module (Selenium, axe-core, Cucumber) are optional dependencies of the core, so an API team never pulls in a browser stack.
- **Distribute releases, not code.** Teams depend on a version (`<shared-test-core.version>1.1.0</shared-test-core.version>`) instead of copying the framework. Upgrading is a one-line change, and minor versions stay backward compatible (see [CHANGELOG.md](CHANGELOG.md)).
- **Telemetry that never gets in the way.** Scenario results are sent on a background thread through a bounded queue. Failures and a full queue are counted and logged, never turned into test failures.

## Repository layout

| Path | What it is |
|---|---|
| `core/` | The shared core (`com.example.qe:shared-test-core`) |
| `examples/api-project/` | An API team's project: `stc.modules=api,telemetry` |
| `examples/web-project/` | A web team's project: `stc.modules=ui,a11y`, with a page object and an accessibility check |
| `docs/design.md` | Design notes and how to add a module |

## Modules in this sample

| Module | Package | What it provides | Libraries the team adds |
|---|---|---|---|
| `api` | `com.example.qe.api` | Minimal HTTP client for API scenarios | none |
| `ui` | `com.example.qe.ui` | Browser sessions and a `BasePage` for page objects | `selenium-java` |
| `a11y` | `com.example.qe.a11y` | WCAG 2.1 A/AA checks with axe-core | `selenium-java`, `axe-core selenium` |
| `telemetry` | `com.example.qe.telemetry`, `com.example.qe.cucumber` | Asynchronous scenario-result reporting from Cucumber | `cucumber-java` |

Other capabilities a real framework would offer (database, batch, mainframe, performance, visual, device grids) are not included. They would be added the same way: see [docs/design.md](docs/design.md).

## Build and run

Requirements: JDK 17 or newer and Maven 3.9 or newer.

```bash
# Core plus the API example (no browser needed)
mvn verify

# Also run the web example (needs a local Chrome browser)
mvn -Pweb verify
```

Each example writes a Cucumber JSON report to `examples/<project>/target/cucumber-report.json`.

## Configuration

Values come from a JVM system property, then an environment variable (key in upper case, dots replaced by underscores), then `shared-test-core.properties` on the project's test classpath.

| Key | Environment variable | Purpose |
|---|---|---|
| `stc.modules` | `STC_MODULES` | Modules the project uses, comma-separated |
| `stc.team.id`, `stc.project.id` | `STC_TEAM_ID`, `STC_PROJECT_ID` | Identifiers sent with telemetry |
| `stc.run.id` | `STC_RUN_ID` | Run identifier, usually set by CI |
| `stc.telemetry.url` | `STC_TELEMETRY_URL` | Telemetry endpoint; HTTPS required except for localhost. If unset, telemetry is off |
| `stc.telemetry.token` | `STC_TELEMETRY_TOKEN` | Bearer token. **Set it only as an environment variable**, never in a file |
| `stc.telemetry.include-scenario-name` | | Send scenario names (default `false`, since names can contain data) |
| `stc.ui.headless` | `STC_UI_HEADLESS` | Run Chrome headless (default `true`) |

Telemetry is best-effort: queued events get a short grace period when the run ends, and anything still unsent is counted as dropped. The local Cucumber report remains the record of each run.

## Licence

MIT. See [LICENSE](LICENSE).
