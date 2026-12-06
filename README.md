# OnzeSMPBeta plugin development

Source workspace for `OnzeSMPBeta 1.14.58-sell-hopper-trust`, taken from the live server through
the `minecraft` MCP and decompiled locally with CFR 0.152. The server-side plugin data under
`plugins/OnzeSMPBeta/` on the machine was not modified.

## Files

| Path | What it is |
| --- | --- |
| `OnzeSMPBeta-1.14.58-SELL-HOPPER-TRUST.jar` | Baseline jar from the server, unmodified (1,548,643 bytes). |
| `OnzeSMPBeta-1.14.58-PAPI-LISTENER-FIX.jar` | Variant (2026-12-04) with proxy-listener fixes in `Bounty230`, `SellGuard230` and `ChoiceCrateSystem148`; sources under `patch-build/src/`. |
| `OnzeSMPBeta-1.14.58.jar` | **Canonical live jar** (2026-12-05): PAPI fixes + crate keys in `/gemshop` + AFK arena 50 Gems/5 min (configurable) + `/team` alias `t` + `/pay cash\|gems` + `/settings` scoreboard toggle + `/shop <zoekterm>`. Use this name on the server and as the build base. |
| `OnzeSMPBeta-1.14.58-GEMSHOP-CRATE-KEYS.jar` | Intermediate build (crate keys only). Rebuild with `scripts/build-gemshop-cratekeys.sh`. |
| `OnzeSMPBeta-1.14.58-AFK-50-GEMS.jar` | Intermediate build (crate keys + AFK gems). Rebuild with `scripts/build-afk-gems-jar.sh`. |
| `OnzeSMPBeta-1.14.58-PAY-GEMS-CASH.jar` | Intermediate build (+ `/pay cash\|gems`). Rebuild with `scripts/build-pay-gems-jar.sh`. |
| `OnzeSMPBeta-1.14.58-AUTOSELL-EQUAL-SHARE.jar` | **Deployed 2026-12-05** (restart 18:02): multiple `trust` for Auto Sell Chest/Sell Hopper, proceeds split equally over owner + trusted players, and `/autosellchest team [off]` to send all proceeds to the team bank. Source: `patch-build/src/onzesmp/plugin/update/PlaceableGemSpawnerSystem.java`. |
| `OnzeSMPBeta-1.14.58-TEAMBANK-LEADERBOARD.jar` | **Deployed 2026-12-06** (restart 09:55): adds `/leaderbordcreate teambank` (top 10 teams by bank balance, from `ReleaseExpansion163`'s `teams.properties`). Buildscript: `scripts/build-teambank-leaderboard-jar.sh`; source: `decompiled/onzesmp/plugin/extra/LeaderboardSystem162.java`. Base for further work is now the live `OnzeSMPBeta-1.14.58.jar`. |
| `OnzeSMPBeta-1.14.58-AUTOSELL-TEAM.jar` | Intermediate build before the equal-split change (owner 50% / trusted 50%). Superseded by `-AUTOSELL-EQUAL-SHARE.jar`. |
| `OnzeSMPBeta-1.14.58-AUTOSELL-NOTIFY-TEAMONLY.jar` | **Deployed 2026-12-06**: autosell notifications go only to online team members when a chest/hopper is in team-bank mode, and only to the owner + trusted players in trust mode; `/autosellnotify` and the `/settings` toggle can turn them off. Sell Hopper honors the toggle too. Built from the live jar; only `PlaceableGemSpawnerSystem` changed. |
| `OnzeSMPBeta-1.14.58-AUTOSELL-NOTIFY.jar` | Intermediate build before the team-only correction (also notified trusted players/owner in team mode). Superseded by `-AUTOSELL-NOTIFY-TEAMONLY.jar`. |
| `decompiled/` | 191 `.java` files decompiled from 279 compiled classes — the runnable plugin code. |
| `embedded-sources/` | 139 original `.java` patch sources bundled in the jar under `META-INF/onzesmp-patch*/` and `onzesmp-gemspawner/`. Prefer these over decompiled output when a class exists in both, **behalve** `PlaceableGemSpawnerSystem`: de actuele versie (autosell-team + chunkloader) staat in `patch-build/src/onzesmp/plugin/update/PlaceableGemSpawnerSystem.java`. |
| `resources/` | `plugin.yml`, `config.yml`, properties, and patch `LEESMIJ`/`README` notes. |
| `tools/cfr.jar` | The decompiler, kept for re-runs. |
| `DECOMPILE-NOTES.md` | Details of how the source was obtained and decompiled. |

## Entry point

`decompiled/onzesmp/plugin/OnzeSMP186.java` — `plugin.yml` declares
`main: onzesmp.plugin.OnzeSMP186`, `api-version: '1.21'` (Paper 1.21.11 / Java 21).

Other useful starting points:
- `decompiled/onzesmp/plugin/commands/` — command handlers.
- `decompiled/onzesmp/plugin/extra/` — large feature classes (crates, shops, duels, claims, etc.).
- `decompiled/onzesmp/plugin/update/` — newer patch implementations; check `embedded-sources/` first.

## Notes

- Decompiled Java is valid Java but has no original comments or local variable names. CFR's Bukkit
  classpath warnings are harmless.
- Patch notes in `resources/META-INF/onzesmp-patch*/` document intended behaviour and deployment:
  stop server, replace jar, start again, keep data, never `/reload`.
- No Maven/Gradle here and local JDK is 17 while the plugin targets Java 21. A full rebuild needs a
  Java 21 JDK and the Paper 1.21.11 API jar; individual patch classes have been compiled with javac 17.

To re-decompile after a new baseline jar:

```sh
java -jar tools/cfr.jar OnzeSMPBeta-<version>.jar --outputdir decompiled
```

## Gradle project (new, 2026-12-06)

The plugin is now a real Gradle project in this directory:

```
build.gradle.kts / settings.gradle.kts / gradle.properties / gradlew
src/main/java/onzesmp/OnzeSMPBeta.java      # entry point (plugin.yml main)
src/main/java/onzesmp/feature/…             # migrated patch features (settings, gemshop, bounty, sellconfirm, rewards)
src/main/java/onzesmp/plugin/…              # legacy core: managers, commands, extra, update (still CFR-decompiled)
src/main/java/onzesmp/util/Reflect.java     # the only reflection helper (legacy code only)
src/main/resources/plugin.yml, config.yml, staff-ranks198.properties
```

Build (JDK 21 required): `./gradlew shadowJar` → `build/libs/OnzeSMPBeta-1.14.58.jar`.
Sources were assembled from, newest first: the live `OnzeSMPBeta-1.14.58-FIXED.jar` embedded
patch sources, `patch-build/src/` (PAPI fixes + scoreboard/autosellnotify), and the `decompiled/`
tree. The old `OnzeSMP186` classloader path (runtime compilation of `META-INF/*.java`) and the
`GlyphPatch232` ASM step are gone: all code is compiled at build time and the ASM change it made
is already present in the source.

Feature mapping (migration table):

| Old location | New package |
| --- | --- |
| `META-INF/onzesmp-patch196` + `patch231` + patch-build `Community196` | `onzesmp.feature.settings` |
| `META-INF/onzesmp-gemspawner/PlaceableGemSpawnerSystem` | `onzesmp.feature.gemshop` |
| `META-INF/onzesmp-patch230…232` `Bounty230`/`FeaturePatch230` | `onzesmp.feature.bounty` |
| `SellGuard230` | `onzesmp.feature.sellconfirm` |
| `Opening203` + `Blind204` + `Season1Features` | `onzesmp.feature.rewards` |
| everything else (managers, commands, extra, update) | `onzesmp.plugin.*` (legacy, unchanged behaviour) |

Notes for editing:
- `Season1Features` exposes its static helpers (`invoke`, `msg`, `perm`, …) publicly because the
  legacy `update/` classes call them via `import static`.
- `Reflect`, `SafeTools195` and `Season1Features` helpers are `public` so cross-package patch
  code compiles; do not shrink visibility without updating callers.
- To migrate a patch into `onzesmp.feature.*`: move the class, add a `package-info.java`, update
  the `install(...)` call in `onzesmp.OnzeSMPBeta`, and keep Dutch player-facing text identical.


## Archive

The old manual-patching workspace (baseline/intermediate jars, `decompiled/`, `embedded-sources/`,
`patch-build/`, old `resources/`, `backups/`, `tools/cfr.jar`, `DECOMPILE-NOTES.md`) is kept in
[archive.zip](archive.zip) (10.4 MB, 379 files, verified). Only the Gradle project remains in
this directory; everything needed to build lives in `src/` and the Gradle files.
