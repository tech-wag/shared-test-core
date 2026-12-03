# Changelog

All notable changes to `shared-test-core`. Versions follow [Semantic Versioning](https://semver.org/): minor versions add capabilities without breaking existing projects; breaking changes are kept for major versions and announced with upgrade notes.

## [1.1.0]

Backward compatible with 1.0.0. Projects upgrade by changing `shared-test-core.version`; no changes to feature files or steps are needed.

### Added
- `ui` module: `DriverFactory` for browser sessions and `BasePage` for team page objects.
- `a11y` module: `AccessibilityCheck.wcag21aaViolations(...)`, WCAG 2.1 Level A and AA checks with axe-core.
- Example web project using `ui` and `a11y`.

### Changed
- Telemetry waits up to five seconds for queued events when a run ends, instead of stopping immediately.
- Scenario names are no longer sent with telemetry by default; set `stc.telemetry.include-scenario-name=true` to include them.

### Security
- The HTTP telemetry sink requires HTTPS, except for a local endpoint, so tokens are never sent unencrypted over a network.

## [1.0.0]

### Added
- Shared core as a single Maven artifact, with modules switched on per project through `stc.modules`.
- `api` module: minimal HTTP client for API scenarios.
- `telemetry` module: asynchronous, bounded scenario-result publishing and a Cucumber plugin.
- Example API project.
