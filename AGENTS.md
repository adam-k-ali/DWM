# AGENTS.md

## Project Snapshot
- Minecraft Fabric mod *The Doctor Who Mod*. The Gradle project lives under [`dwm/`](dwm/) (`./dwm/gradlew`).
- Language/runtime baseline: Java 25.
- Version catalog: [`gradle/libs.versions.toml`](gradle/libs.versions.toml) (keep [`dwm/gradle.properties`](dwm/gradle.properties) aligned).
- Objective: maximize safe, repeatable AI-agent-driven development with strong automated verification.

## Repository Map
- `dwm/src/main/java`: Common logic safe on both logical client and logical server (`com.adamkali.dwm.*`).
- `dwm/src/client/java`: Client-only logic (rendering, HUD, client integration).
- `dwm/src/test/java`: JUnit 5 unit tests.
- `dwm/src/gametest/java`: Fabric **client** GameTests (real client + screenshots); separate source set, not shipped in the jar.
- `dwm/src/main/resources`: Common resources (`fabric.mod.json`, data, tags, recipes, lang, worldgen).
- `dwm/src/main/generated/`: Datagen output — commit intentional changes; delete `.cache/` before commit.
- `dwm/src/client/resources`: Hand-maintained client assets (models, blockstates, textures, sounds).
- `dwm/docs/`: Product-facing feature docs and release policy — read before changing player-visible behaviour.
- `dwm/tools/`: Offline Poetry Python tooling — [`palette/`](dwm/tools/palette/) (family colour docs/GUI) and [`sfx/`](dwm/tools/sfx/) (TARDIS/entity SFX); not part of Gradle build.
- `dwm/metadata/`: Modrinth listing for DWM (`modrinth.json`, `modrinth-body.md`).
- `dwm/version.json`: DWM release changelog and Modrinth/CurseForge promos — synced via `./dwm/gradlew syncVersionJson`.
- `.claude/skills/`: Agent skills (`review-pr`, `refine`, `minecraft-sprite-style`).
- `dwm/minecraft-sources/`: Generated Fabric Loom named Minecraft sources (gitignored `.java`; run `./dwm/gradlew unpackMinecraftSources`). See **Reading Minecraft sources**.

## Gradle wrappers (do not use root `./gradlew` for builds)

| Intent | Command |
| --- | --- |
| DWM client | `./dwm/gradlew runClient` |
| Client GameTests + screenshots (headless, Linux) | `./dwm/scripts/run-client-gametest.sh` |
| Client GameTests + screenshots (macOS, real client) | `./dwm/gradlew runClientGameTest [-Pgametest.tests=Name \| -Pgametest.categories=id]` |
| Minecraft named sources (Grep) | `./dwm/gradlew unpackMinecraftSources` |

## Agent-First Engineering Principles
- Prefer small, focused, reviewable diffs over broad rewrites.
- Keep behavior deterministic where practical (avoid hidden side effects and implicit global coupling).
- Design for testability first: clear boundaries, injectable collaborators, and pure logic extraction.
- Keep names and package placement consistent with existing project conventions.
- Use non-interactive, scriptable workflows and commands suitable for CI and autonomous agents.
- Do not make speculative refactors outside the requested scope.

## Working Rules For Agents
- Before coding, identify whether change is common, client-only, data-driven, or test-only.
- Preserve `main`/`client` source-set separation inside DWM.
- Avoid touching large generated/resource surfaces unless the task requires it.
- When fixing bugs, prefer the smallest change that addresses root cause and add regression coverage.
- If a requested behavior cannot be fully automated/tested, document the limitation and propose follow-up automation.
- Product backlog lives on GitHub: issues in [adam-k-ali/DWM](https://github.com/adam-k-ali/DWM/issues) and the [DWM project board](https://github.com/users/adam-k-ali/projects/7/views/1). Titles keep stable IDs (`DWM-NNN — …`, `E-NNN — …`). Status is Project Status (`Backlog` / `Ready` / `In progress` / `Done` / `Cancelled`) plus issue state; priority is the project Priority field (`P0`–`P3`). Epics are parent issues with ticket sub-issues. A local `tickets/` folder may exist as a gitignored archive — do not use it as the live board.

## Fabric-Specific Development Rules
- Keep Java 25 compatibility.
- Favor Fabric API events/hooks/utilities before introducing Mixins.
- Use Mixins only when needed; keep them minimal and as targeted as possible.
- Maintain compatibility-minded behavior (avoid fragile assumptions about execution order or side effects).

## Reading Minecraft sources
DWM uses **Mojang official mappings** for the Minecraft version in [`dwm/gradle.properties`](dwm/gradle.properties) / [`gradle/libs.versions.toml`](gradle/libs.versions.toml). There is no `yarn_mappings` line — do not guess Yarn 1.20/1.21 names.

- Path: [`dwm/minecraft-sources/net/minecraft/...`](dwm/minecraft-sources/) (Grep/Read with that path; the repo index will not contain it).
- If the tree is missing or [`dwm/minecraft-sources/.version`](dwm/minecraft-sources/.version) does not match `minecraft_version`, run `./dwm/gradlew unpackMinecraftSources`. First run may take several minutes (`genSources`); later unpacks are cheap.
- **Do not** glob `~/.gradle/caches` for `*.java` — that hits NeoForge `ng_execute` transforms (wrong loader). **Do not** extract jars to the repo root.
- Before reimplementing chunk streaming, lighting, tickets, or similar: open the vanilla class under `dwm/minecraft-sources` and wrap it. Matching vanilla policy is not the same as copying `PlayerChunkSender` (that class sends whole chunks to a `ServerPlayer`).

## Networking & Side Safety
- Treat server as authoritative for gameplay/world state changes.
- Keep client-only classes out of common/server paths.
- Use side checks where required to prevent desync/crashes.
- For custom networking payloads:
  - Define payload ID/type/codec clearly.
  - Register payload types before handler registration/sending.
  - Validate all C2S payload inputs server-side before applying state changes.

## Data Generation Rules
- Use datagen for data-driven resources when appropriate.
- When changing data-generated content, run `./dwm/gradlew runDatagen` and include required generated outputs.
- Avoid committing unrelated generated churn.
- Keep datagen providers deterministic (same inputs should produce same outputs).

## Testability-First Design Rules
- New behavior should include automated tests by default.
- Bug fixes should include a regression test whenever feasible.
- Prefer unit tests for logic-heavy code and decision branches.
- Add integration/gameplay-focused tests when unit tests cannot prove behavior.
- If no automated test is added, explicitly state why and what test should be added later.

## Testing Expectations
- **DWM unit tests** (`./dwm/gradlew test`): JUnit 5 via `fabric-loader-junit`. Included in `./dwm/gradlew build` and CI.
- **GameTests** (`./dwm/gradlew runGametest`): Headless dedicated-server in-world tests in `dwm/src/main/java/.../gametest/`. Not run by CI today — run locally when GameTest code changes.
- **Client GameTests** (`./dwm/scripts/run-client-gametest.sh`): launch a real client under `xvfb-run` with software GL, load a singleplayer world and save screenshots to `dwm/build/run/clientGameTest/screenshots/` (open the PNGs to check client-side/rendering changes). Tests live in `dwm/src/gametest/java/.../gametest/client/` and are registered in `DwmClientGameTests` (the one entrypoint in `dwm/src/gametest/resources/fabric.mod.json`).
  - **Run only what you need** — a full run boots 19 worlds and is slow. Select with Gradle properties (also accepted by the script):
    - One test (use this while writing/iterating on a test): `./dwm/gradlew runClientGameTest -Pgametest.tests=TardisVariants` (comma list; name = test class minus `ClientGameTest`).
    - By category: `./dwm/gradlew runClientGameTest -Pgametest.categories=portal,items-ui` (default `all`).
    - If a name/category is unknown the run fails and prints the valid ones.

    | Category | Tests | Run when you change |
    | --- | --- | --- |
    | `tardis-exterior` | TardisExterior, TardisVariants, TardisGlobe, TardisMonitor, TimeRotorColumn | TARDIS exterior/variant models, globes, monitors, time rotor column |
    | `portal` | TardisBotiPortal, TardisSotoPortal, TardisSotoRelocate, TardisVortexPortal, TardisPortalParallax, TardisPortalPerf (slowest) | BOTI/SOTO portal, ghost chunk or door rendering |
    | `entities` | Entities, MondasFauna | mob models/renderers |
    | `worldgen` | ConversionFacility, DalekOutpost, DalekTrench, MondasBlocks, MondasDimension, MondasFauna, MondasFlora, MondasPatrol, MondasSurfaceLandmarks, MondasianRefuge, SkaroFlora, ThalSettlement | structures, flora, settlements |
    | `items-ui` | Chalkboard, FieldGuide, SonicHud, LaserGun, ConsoleAndSuit, Series7Console, SteelBlocks, ToyotaHall | HUD, screens, item models, JSON-model meshes |

    Run the matching category (or just the one test) during development; run `all` once before handoff only for broad changes or changes to shared code (`ClientGameTestSupport`, shared renderers).
  - **Adding a client test:** annotate the class with `@ClientGameTestCategory(GameTestCategory.X)` and add it to `DwmClientGameTests.entries()` (the single entrypoint registered in `fabric.mod.json`); the run fails if a listed test has no category.
  - **On macOS** agents do not need `xvfb-run` or software GL: run `./dwm/gradlew runClientGameTest` directly and the real client opens a window. Screenshots land in the same `dwm/build/run/clientGameTest/screenshots/` directory. The script is for Linux/cloud VMs only.
- Keep test runs reproducible and suitable for unattended agent execution.

## Automation Pipeline For Agents
- During development:
  - Run targeted tests for changed scope when available.
- Before handoff/PR:
  - Run `./dwm/gradlew test`.
  - Run `./dwm/gradlew build` for full compile/package confidence on larger changes.
  - Run `./dwm/gradlew runDatagen` when DWM data-driven content changed.
- Prefer fast feedback loops, but do not skip required quality gates.

## Build/Test/Validation
- Main automated commands:
  - `./dwm/gradlew test` — DWM JUnit suite
  - `./dwm/gradlew build` — compile DWM + JUnit (CI gate)
  - `./dwm/gradlew runDatagen` — regenerate `dwm/src/main/generated/` (only when datagen providers or promoted assets change); finalized by `pruneDatagenItemModels`
  - `./dwm/gradlew runGametest` — headless GameTests → `dwm/build/gametest/report.xml`
  - `./dwm/scripts/run-client-gametest.sh` — client GameTests + screenshots (Linux; needs `xvfb-run`)
  - `./dwm/gradlew runClientGameTest [-Pgametest.tests=… | -Pgametest.categories=…]` — client GameTests + screenshots on macOS (real client, no Xvfb); prefer a single test or category
  - `./dwm/gradlew syncVersionJson` / `checkVersionSync` — keep `dwm/version.json` aligned with `dwm/gradle.properties`
  - `./dwm/gradlew unpackMinecraftSources` — explode Fabric named Minecraft sources into `dwm/minecraft-sources/` (local/agent; not CI)
  - `./dwm/gradlew generateStructureTemplates` — rewrite worldgen structure `.nbt` templates from their Java layouts in `dwm/src/test/java/.../world/structure/` (the `test` drift check fails until you do)
- If a command fails, surface the failure clearly and fix root causes before handoff where possible.

## Releases / CI
- CI runs on GitHub Actions ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)); CircleCI is retired.
- A push to `main` whose `v{minecraft}-{mod}` tag does not exist yet publishes that release and creates the tag — see [dwm/docs/release-policy.md](dwm/docs/release-policy.md). Do not push release tags by hand.
- Do not bump `mod_version` or `version.json` promos except when cutting a release; use `./dwm/gradlew syncVersionJson` at cut time.
- The release workflow publishes the GitHub Release, Modrinth version, CurseForge file, and Discord `#releases` announcement from `dwm/version.json` (`summary` + changelog lists). Requires `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN`, and `DISCORD_WEBHOOK_URL` secrets.
- Modrinth project listing fields live in `dwm/metadata/`; sync with the manual **Sync Modrinth Project** workflow.

## Change Scope & Safety
- Keep unrelated files untouched.
- Do not change dependency versions/tooling unless the task requires it.
- Preserve backward compatibility assumptions unless the task explicitly allows breaking changes.
- Minimize risk in networking, persistence, and registry code by adding/adjusting tests first.

## Delivery Checklist
- Change is scoped and minimal.
- Source-set sidedness (`main` vs `client`) is preserved.
- Automated tests were added/updated when behavior changed.
- Required automation commands were run (or explicitly reported as not run).
- Datagen was run when relevant.
- Handoff notes include what changed, what was validated, and any follow-up automation tasks.

## Git Conventions

### Branches

- `develop` is the integration branch. Branch from it and open pull requests into it.
- `main` holds the released version. Only two kinds of pull request target it: a release (`develop` → `main`) and a hotfix.
- Merge a pull request into `main` with a **merge commit**, never squash or rebase, so `main` and `develop` keep a shared history.
- Hotfix: branch from `main`, bump the patch version, open the pull request into `main`, then merge `main` back into `develop` through a temporary branch (the repo auto-deletes merged head branches, so never open a pull request with `main` as its head).

### Commits

Conventional Commits: `<type>(<scope>): <description>`
Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`

Commits must be atomic - one change per commit.

### Pull requests

The default pull request description structure is defined in `.github/pull_request_template.md`. When creating or updating a pull request, write the **body** using that template: keep the three sections below in this order, replace placeholder bullets with concrete content, and do not leave a section empty — if nothing applies, use a single line `None`.

- **Why this matters** — business value / product reason, tightened for clarity
- **Proposed Implementation** — brief summary of what changed
- **Problems Encountered / Decisions Made** — deviations from the plan or issues that surfaced during implementation

### Pull request labels

After creating or updating a pull request, apply the appropriate label(s) using the `EditPullRequestLabels` tool:

- **`documentation`** — the PR contains changes to documentation only (e.g. `AGENTS.md`, `README.md`, inline code comments, or other docs)
- **`enhancement`** — the PR introduces a change in intended behaviour, an improvement to an existing feature, or a new feature
- **`bug`** — the PR fixes a defect / unintended behaviour

A single PR may carry more than one label if it touches multiple categories.

## Nested Context
- `dwm/src/main/java/com/adamkali/dwm/tardis/AGENTS.md` — TARDIS domain layout (logic vs data vs interior vs portal rendering).
- `dwm/src/main/java/com/adamkali/dwm/entity/AGENTS.md` — living mob classes vs JSON attribute/AI definitions.
- `dwm/docs/feature-block-item-definitions.md` — JSON block/item definitions (`data/dwm/{block,item}/definition/`); prefer editing JSON over `DWMBlockSettings` for plain blocks and items.
- `dwm/tools/AGENTS.md` — index for offline Poetry tools; see also `dwm/tools/palette/AGENTS.md` and `dwm/tools/sfx/AGENTS.md`.
- `.claude/skills/refine/SKILL.md` — refine GitHub issues (`DWM-NNN` / `E-NNN`) into build-ready descriptions via `gh`; Project Status → `Ready` only when confirmed.
- `.claude/skills/minecraft-sprite-style/SKILL.md` — Minecraft-readable sprite style guidance and templates.
- `.claude/skills/release-prep/SKILL.md` — prepare release metadata (`mod_version`, `version.json` changelog/promos, Modrinth listing) for a new version; never tags or publishes.

## Cloud VM specific instructions

These notes are for agents running in a cloud VM. The standard build/test/datagen commands are already documented above; this section only captures non-obvious environment caveats.

- Java 25 is what Gradle targets (`./dwm/gradlew` picks up the system JDK; no `JAVA_HOME` tweaking needed). Local agents may need `JAVA_HOME` pointed at a JDK 25 install.
- The startup update script should resolve dependencies via `./dwm/gradlew dependencies -q`. The very first Loom configuration on a cold cache is slow and network-heavy; once cached, subsequent Gradle invocations are fast.
- Running the mod end-to-end without a display: use `./dwm/gradlew runGametest` (server) or `./dwm/scripts/run-client-gametest.sh` (client, via Xvfb).
- `./dwm/gradlew runClient` and `./dwm/gradlew runServer` start the actual game; `runClient` needs a GUI/display and will not work in the headless VM (use the client GameTest script, which wraps `runClientGameTest` in `xvfb-run`).
- `./dwm/gradlew build` also compiles the `client` source set and runs the full JUnit suite.
- `./dwm/gradlew runDatagen` writes generated resources under `dwm/src/main/generated/` and also leaves an untracked `.cache/` directory — delete that `.cache` dir before committing to avoid stray churn.
- IDE: open `dwm/` as the Gradle project.
- `./dwm/gradlew unpackMinecraftSources` is local/agent (not CI); first `genSources` on a cold cache is slow.
