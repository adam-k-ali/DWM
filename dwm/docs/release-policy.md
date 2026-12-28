# DWM Release Policy

See also: [Docs Index](./index.md), [Branding Guidelines](./branding-guidelines.md)

This document defines when we cut a release, what “enough” means, how versions are named, and the distribution checklist (GitHub, Modrinth, CurseForge, Discord).

## Cadence (hybrid)

- Aim for a **player-facing release every 2–4 weeks** when there is enough value since the last published tag.
- Ship **hotfixes anytime** for severe issues (see below).
- Do not cut a calendar release with no player-facing value.

## Versioning

Public release id and git tag:

```text
v{minecraft_version}-{mod_version}
```

Example: `v1.21.4-1.2.0` → Minecraft `1.21.4`, mod `1.2.0`.

| Field | Source |
| --- | --- |
| `minecraft_version` | [`gradle.properties`](../gradle.properties) |
| `mod_version` | [`gradle.properties`](../gradle.properties) (SemVer piece only) |
| Player changelog + promos | [`version.json`](../version.json) (source for GitHub Release notes, Modrinth/CurseForge changelogs, and Discord) |

Each per-version entry under `version.json` → `{minecraft_version}` → `{mod_version}` includes:

| Field | Purpose |
| --- | --- |
| `summary` | Short player-facing blurb (required, non-blank). Leads the GitHub Release body and Modrinth/CurseForge changelogs; used as the Discord embed description. |
| `added` / `changed` / `removed` | Detailed changelog bullets for GitHub, Modrinth, and CurseForge. |

### SemVer meaning for `mod_version`

- **patch** — bugfixes / polish; no intentional behavior change players rely on
- **minor** — new player-facing features or content families (default for hybrid drops)
- **major** — breaking world/save/API changes or a deliberate reset

## What is “enough” for a scheduled release

Cut a hybrid release when **any** of these landed since the last published tag **and** the quality bar passes:

- New **stable** player-facing feature or interaction
- New/expanded **content family** players can use in survival
- Gameplay-impacting bugfix (crashes, desync, travel/door/console breakage)
- Minecraft / dependency support bump that players need

**Not enough alone** (hold for the next hybrid window unless bundled with the above):

- Docs, CI, refactors, tooling
- Experimental / config-gated-only work that stays disabled
- Dependency bumps with no player-visible effect

### Hotfix anytime

Ship a patch immediately for:

- Crash on load
- Data loss
- Soft-lock
- Severe multiplayer desync

## Quality bar before cut

- `./dwm/gradlew test` and `./dwm/gradlew build` green (includes `checkVersionSync`)
- Player-facing notes filled in for the new entry under `version.json` → `{minecraft_version}` → `{mod_version}`: non-blank `summary` plus `added` / `changed` / `removed` as needed
- `promos.latest` and `promos.recommended` match `{minecraft_version}-{mod_version}` (use `./dwm/gradlew syncVersionJson` at cut time)
- Experimental features remain clearly labeled in docs and configs
- Release notes describe **shipped behavior only** (no roadmap fluff)

### Between releases

- Keep `mod_version` and `version.json` promos on the **last published** release until you intentionally cut the next one.
- Do not bump promos on routine `develop` merges; a release is published only when `main` receives a version that has no tag yet.

## Branches

| Branch | Holds | Receives |
| --- | --- | --- |
| `develop` | Work for the next release | Feature, fix and release-prep pull requests |
| `main` | The released version | A `develop` → `main` release pull request, or a hotfix |

Merge into `main` with a **merge commit**, never squash or rebase. For a hotfix, branch from `main`, bump the patch version, merge into `main`, then merge `main` back into `develop` through a temporary branch (the repo auto-deletes merged head branches, so never open a pull request with `main` as its head).

## Source of truth

- **[`version.json`](../version.json)** is the only release-notes and promo channel (GitHub Release body, Modrinth/CurseForge changelogs, Discord summary).
- Do not maintain a separate changelog file; dual ledgers drift.
- **[`metadata/`](../metadata/)** is the source of truth for the Modrinth **project listing** (`description`, long-form `body`, categories, Discord URL). Edit those files, then run the **Sync Modrinth Project** workflow; listing updates are manual and are not part of the tag Release workflow. CurseForge has no official listing PATCH API — update the CurseForge project page description and categories by hand when they change.

## Distribution checklist

1. On a branch from `develop`, bump `mod_version` in `gradle.properties` (and `minecraft_version` if needed).
2. Run `./dwm/gradlew syncVersionJson`, then fill `summary` and `added` / `changed` / `removed` for the new version in `version.json`.
3. Confirm `./dwm/gradlew build` is green, then merge into `develop`.
4. Open a pull request from `develop` into `main` and merge it with a **merge commit**. The push to `main` starts the release, which creates tag `v{minecraft_version}-{mod_version}`.
5. Confirm the **Release** GitHub Actions workflow succeeds:
   - GitHub Release with remapped JAR (+ sources JAR) and notes from `version.json` (`summary` + detailed lists)
   - Modrinth version upload (Fabric + Minecraft from the tag; Fabric API dependency)
   - CurseForge file upload (project `355957`; Fabric + Client/Server + Minecraft from the tag; Fabric API required dependency)
   - Discord `#releases` embed (summary + Modrinth and CurseForge links)

If the release fails part-way, use **Re-run failed jobs** on that run. Once the GitHub Release exists, a new run skips that version. A re-run repeats every publish step, so check which uploads already succeeded first.

### Required GitHub Actions secrets

| Secret | Purpose |
| --- | --- |
| `MODRINTH_TOKEN` | Modrinth personal access token with `VERSION_CREATE` (Release) and `PROJECT_WRITE` (Sync Modrinth Project) |
| `CURSEFORGE_TOKEN` | CurseForge authors upload token ([API Tokens](https://console.curseforge.com/#/api-tokens)); account must be able to upload to project `355957` |
| `DISCORD_WEBHOOK_URL` | Incoming webhook for Discord `#releases` |

## CI overview

| Workflow | Trigger | Purpose |
| --- | --- | --- |
| [`.github/workflows/ci.yml`](../../.github/workflows/ci.yml) | `pull_request`, push to `main` or `develop` | `./dwm/gradlew build` (compile + unit tests + version sync check) |
| [`.github/workflows/release.yml`](../../.github/workflows/release.yml) | push to `main`, or `workflow_dispatch` on `main` | If the version has no tag: build; publish GitHub Release (creating the tag), Modrinth version, CurseForge file, and Discord announcement from `version.json` |
| [`.github/workflows/sync-modrinth-project.yml`](../../.github/workflows/sync-modrinth-project.yml) | `workflow_dispatch` | PATCH Modrinth project listing from [`metadata/`](../metadata/) on `main` (Modrinth only; CurseForge listing stays manual) |

CircleCI is retired; do not add draft GitHub releases on every merge.
