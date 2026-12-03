# Design notes

## Layers

1. **Project layer (owned by each team).** Feature files, step definitions, page objects and the project's `shared-test-core.properties`. Nothing in this layer is shared.
2. **Shared core (owned centrally).** Reusable capabilities, published as one versioned Maven artifact. Teams depend on a version; they never copy core code.
3. **Reporting.** The local Cucumber report for each run, plus optional central telemetry so results can be compared across projects.

## Principles

- **Take only what you need.** A project enables modules in `stc.modules` and adds only those modules' libraries. Unused capabilities cost nothing.
- **Fail fast and explain.** Using a module that is not enabled throws `ModuleNotEnabledException` with the fix in the message.
- **Backward compatibility is a promise.** Minor versions add capabilities; they do not change behaviour that existing projects rely on. Breaking changes wait for a major version.
- **Reporting must never slow down or fail a run.** Telemetry is asynchronous and bounded, and its failures are counted, not thrown.
- **Keep data out of telemetry.** Only identifiers, outcome, duration and time are sent by default.

## Adding a module

1. Build and prove the capability with one or two teams first, outside the core if needed.
2. Add a package under `com.example.qe.<module>` with a small public API, and register the module name in `Modules.KNOWN`.
3. Call `Modules.fromConfig().require("<module>")` at the module's entry points.
4. Add any third-party library as an `<optional>` dependency of the core, so only teams that enable the module pull it in.
5. Add an example scenario, document the module in the README, and release it in a minor version with a CHANGELOG entry.
