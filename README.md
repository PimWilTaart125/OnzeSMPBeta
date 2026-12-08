# OnzeSMPBeta

Source and build project for the live `OnzeSMPBeta 1.14.58` plugin on **play.onzesmp.nl**
(Paper 1.21.11, Java 21, `api-version: '1.21'`). The code originated from the server jar
(decompiled with CFR) but is now a normal, editable Gradle project.

## Build

```sh
./gradlew
```

Requires JDK 21. Output: `build/libs/OnzeSMPBeta-1.14.58.jar` — this is the jar to deploy.

## Project layout

```
build.gradle.kts / settings.gradle.kts / gradle.properties / gradlew*
gradle/wrapper/
src/main/java/onzesmp/OnzeSMPBeta.java   # entry point (plugin.yml main: onzesmp.OnzeSMPBeta)
src/main/java/onzesmp/feature/           # migrated patch features (see table below)
src/main/java/onzesmp/plugin/            # legacy core: managers, commands, extra, update
src/main/java/onzesmp/util/Reflect.java  # reflection helper (legacy code only)
src/main/resources/                      # plugin.yml, config.yml, staff-ranks198.properties
archive.zip                              # old manual-patching workspace (see below)
```

There is no runtime classloading or compilation: all code is compiled at build time. The old
`OnzeSMP186` classloader path and the `GlyphPatch232` ASM step are gone (the ASM change is baked
into `ResourcePackBadges157`).

## Feature packages

Migrated patch features live in `onzesmp.feature.*` (each with a `package-info.java`):

| Old location | New package |
| --- | --- |
| `META-INF/onzesmp-patch196` + `patch231` + patch-build `Community196` | `onzesmp.feature.settings` |
| `META-INF/onzesmp-gemspawner/PlaceableGemSpawnerSystem` | `onzesmp.feature.gemshop` |
| `META-INF/onzesmp-patch230…232` `Bounty230`/`FeaturePatch230` | `onzesmp.feature.bounty` |
| `SellGuard230` | `onzesmp.feature.sellconfirm` |
| `Opening203` + `Blind204` + `Season1Features` | `onzesmp.feature.rewards` |
| everything else (managers, commands, extra, update) | `onzesmp.plugin.*` (legacy, unchanged behaviour) |

## Editing notes

- **Visibility:** `Reflect`, `SafeTools195` and the `Season1Features` static helpers (`invoke`,
  `msg`, `perm`, `elements`, `Cmd`/`Ev`, …) are `public` because legacy `update/` classes call
  them via `import static`. Do not shrink visibility without updating callers.
- **Migrating a patch** into `onzesmp.feature.*`: move the class, add a `package-info.java`,
  update the `install(...)` call in `onzesmp.OnzeSMPBeta`, and keep Dutch player-facing text
  identical. All user-facing plugin text is Dutch.
- Legacy code under `onzesmp.plugin.*` is still CFR-decompiled output: keep edits small and
  targeted (no original comments or local variable names exist).

## Deployment (only when explicitly requested)

Backup → stop server → replace the OnzeSMPBeta jar → start server. Keep the server's
`plugins/OnzeSMPBeta/` data folder intact. Never `/reload`, and never load two OnzeSMP
versions at once. Local edits are not live until a server action confirms it.

## GitHub Actions

`.github/workflows/build-and-deploy.yml`:

- **Push naar `main`/`master`:** alleen `./gradlew build` (incl. tests en spotless-controle).
  Er wordt niets naar de server gestuurd en er wordt geen release gemaakt.
- **"Run workflow" (workflow_dispatch):** zelfde build, daarna pas de deploy-job:
  backup van de huidige jar naar `plugins/OnzeSMPBeta/backups/`, upload van
  `build/libs/OnzeSMP.jar` naar `plugins/OnzeSMP.jar`, byte-voor-byte verificatie en een
  eenmalige `restart` via `schedule_task` (30 seconden later). Daarna volgt automatisch een
  GitHub Release met tag `v<run_number>`.

Voor de deploy is het repository-secret `MCP_AUTH_TOKEN` nodig. De token gaat via de
`Authorization`-header, nooit via de URL. `DO_RESTART=false` (workflow-input of env) slaat
de herstart over.

## History / archive

The old manual-patching workspace (baseline and intermediate jars, `decompiled/`,
`embedded-sources/`, `patch-build/`, old `resources/`, `backups/`, `tools/cfr.jar`,
`DECOMPILE-NOTES.md`) is kept in [archive.zip](archive.zip) (10.4 MB, 379 files, verified).
Everything needed to build lives in `src/` and the Gradle files.
