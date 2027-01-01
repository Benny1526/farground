# Farground

A Fabric and NeoForge mod for Minecraft 26.2, 26.3, 26.4, 26.4.1 and 1.21.1 that fills in distant
terrain for [Voxy](https://modrinth.com/mod/voxy), [Roxy](https://modrinth.com/mod/roxy) (1.21.1) or
[Distant Horizons](https://modrinth.com/mod/distanthorizons) in the background, nearest first, while
staying out of your way. Works in singleplayer, when hosting a LAN world, and on dedicated servers.

**Download:** [GitHub releases](https://github.com/Benny1526/farground/releases) ·
[CurseForge](https://www.curseforge.com/projects/1767570) · [Modrinth](https://modrinth.com/mod/farground)

## Requirements
Each 26.x file works on both Fabric and NeoForge.

| | 26.2 | 26.3 | 26.4 and 26.4.1 |
|---|---|---|---|
| Jar | `farground-2.0.4+26.2-fabric-neoforge.jar` | `farground-2.0.4+26.3-fabric-neoforge.jar` | `farground-2.0.4+26.4-fabric-neoforge.jar` |
| Fabric Loader | 0.18+ | 0.18+ | 0.20.1+ |
| NeoForge | 26.2.0.93+ | 26.3.0.99+ | 26.4.0.10-beta+ |
| Distant Horizons (both loaders) | 3.3.3+ | 3.3.4+ | 3.4.1+ |
| Voxy (Fabric only) | 0.2.19-beta | 0.2.20-beta | no 26.4 version yet |

- **Fabric:** needs Distant Horizons or Voxy (or both), and Fabric API. Distant Horizons already comes
  with Fabric API; with Voxy, install it yourself (Voxy needs it too).
  Optional: Mod Menu + Cloth Config, for the settings screen.
- **NeoForge:** needs Distant Horizons. Optional: Cloth Config, for the settings screen (under
  Mods → Farground → Config).
- **Dedicated servers:** Distant Horizons on either loader, or on Fabric Voxy Server (+ Voxy, Sodium).

**Minecraft 1.21.1** has a separate file for each loader, and needs Java 21+:
- **Fabric:** `farground-2.0.4+1.21.1-fabric.jar`, with Fabric Loader 0.18+ and Fabric API.
- **NeoForge:** `farground-2.0.4+1.21.1-neoforge.jar` (tested with NeoForge 21.1.269).

Both work with Distant Horizons 3.4.1+ (tested with 3.5.0), with [Roxy](https://modrinth.com/mod/roxy)
(tested with 0.5.1), which runs Voxy on 1.21.1, or with both. Follow Roxy's own instructions for the
other mods it needs, the Voxy file, and where to put it. Cloth Config (and Mod Menu on Fabric) is optional,
for the settings screen. Tested in singleplayer; not yet on a dedicated server.

Voxy itself is Fabric-only, so on NeoForge 26.x Farground works with Distant Horizons. There is no Forge
version: no LOD mod runs on Forge for Minecraft 26.x.

The 26.4 file also works on 26.4.1, with Distant Horizons 3.5.0 or newer (3.4.1 only runs on 26.4).

Without a LOD mod, Farground stays idle and says so.

## Languages
English, Spanish (Spain and Mexico), Brazilian Portuguese, Russian, German, French,
Simplified Chinese and Japanese. All text is in `assets/farground/lang/`; to add a language,
copy `en_us.json`, translate the values (keep every `%s`) and send it in. Messages carry the
English text too, so players without Farground (for example on a server) never see raw keys.

## Distant Horizons
Farground hands each finished chunk to Distant Horizons through DH's public API, the same
way DH receives chunks Minecraft loads normally. While Farground runs it pauses DH's own
distant generator (through DH's API, so nothing is written to DH's settings; DH gets its
setting back when Farground stops), so the same land isn't generated twice and Farground's
smooth-play limits apply. Turn **Pause Distant Horizons' own generator** off in the
settings to let both run.

DH's update queue throws away the furthest chunks when it overflows, so Farground waits
whenever that queue is more than half full ("letting Distant Horizons catch up").

The automatic full-detail distance is worked out from Voxy's settings; with only Distant
Horizons it uses the manual value (128 chunks by default).

## Speed
Benchmark: same seed, same 81x81-chunk area, the full "Everything Voxy" 26.3 pack plus
Terralith and structure mods, RTX 4060 laptop / i7-13650HX.

| Generator | Chunks per second |
|---|---|
| Chunky 1.5.3 | 83-86 |
| Farground 1.1+ (full detail) | 100-106 |
| Farground 1.4 with terrain-only far rings | faster still (see below) |

What makes it fast:
- **Non-blocking requests**, topped up the moment a chunk finishes.
- **Tile order**: 8x8 tiles, nearest first, so neighbouring chunks reuse each other's work.
- **Short hold**: finished chunks stay loaded 10 seconds for the next tile.
- **Fast lighting**: sky light from terrain height instead of Minecraft's lighting pass.
- **Terrain-only far rings**: past the full-detail distance, only the land shape is generated
  (no trees, ores, caves or structures). From thousands of blocks away it looks the same.
  If you later come closer, those chunks are regenerated with full detail.
- **Automatic full-detail distance**: by default it works out where Voxy's blocks get too
  coarse to show trees (from Voxy's detail setting, your screen height and FOV) and stops
  generating trees there. The Nether and the End use a short distance (32 chunks) since the
  ceiling and the void hide distant detail.
- **Look direction first**: each new ring starts with the part in front of you.
- **Turbo while away**: when the window isn't focused, or you haven't moved for 60 seconds,
  it ignores frame rate and runs up to 1.5x faster.
- **Auto-tune**: the first time you're away, it tries several speeds for about 1.5 minutes
  and keeps the smallest one that is within 8% of the fastest. Run it again with
  `/farground autotune`.
- **Works with C2ME**: with C2ME installed, chunks are built on C2ME's threads, so the
  auto-tune tries speeds in steps of C2ME's thread count, and tunes again by itself when that
  count changes. If C2ME is set to fewer threads than its default for your PC,
  `/farground status` says so: Farground can't go faster than those threads, Turbo included.
- **Faster with lithostitched** (26.3): worldgen mods built on lithostitched, such as
  Lithosphere, make Minecraft work out biomes one point at a time. Farground gives them
  Minecraft's batched version instead, with the same biomes. That speeds up all world
  generation in those packs: 47 chunks/s instead of 13 in a test with Lithosphere. Setting:
  `fastModdedBiomes`.

## Staying out of your way
- Slows to a trickle while you move or look around, then ramps back up gently once you stand still.
- Backs off when your frame rate dips below its recent average, or the server tick gets slow.
- Watches your 1% lows: a few very slow frames (the hitches you feel, even when the average
  FPS looks fine) make it back off hard and hold for a few seconds.
- Waits if Java memory is still above 90% full right after a cleanup (a real shortage),
  so it never pushes the game into long garbage-collection pauses.
- Waits until the chunks around you have loaded (joining a world, flying into new land).
- Pauses on battery power (laptops), and while Voxy's own queue is backed up.
- When flying fast, it generates ahead of where you are heading.

## Commands
Singleplayer: anyone. Dedicated server: operators (`/farground status|pause|resume|radius|speed|area|prune`).

| Command | What it does |
|---|---|
| `/farground` | Progress, speed, and what it is doing |
| `/farground pause` / `resume` | Stop or start generating |
| `/farground radius <chunks>` | Generate a fixed distance (8-4096), instead of matching your LOD mod |
| `/farground radius auto` | Match your LOD mod's render distance again (the default) |
| `/farground fulldetail <chunks>` | Full detail out to here, land shape only beyond (0-4096) |
| `/farground speed <n>` | Most chunks at once while you stand still |
| `/farground movingspeed <n>` | Most chunks at once while moving (0 = pause while moving) |
| `/farground area <x> <z> <radius>` | Fill a square around a block position at full detail, Chunky-style |
| `/farground area border` | Fill everything inside the world border (up to 65,536 blocks across) |
| `/farground area cancel` | Cancel queued area jobs |
| `/farground autotune` / `autotune cancel` | Find the best speed for this PC (stand still ~1.5 min) |
| `/farground prune` / `prune cancel` | When the world closes, delete saved far land-shape chunks (see Disk use) |
| `/farground hud off\|generating\|always` | Progress display in a screen corner |
| `/farground reset` | Forget progress for your current dimension |

## Settings
Everything is in **Mod Menu -> Farground** (needs Cloth Config), or `config/farground.json`:

| Setting | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Master switch |
| `autoRadius` | `true` | Generate exactly as far as Voxy or Distant Horizons draws |
| `radiusChunks` | `256` | How far out to generate when `autoRadius` is off |
| `fullDetailRadius` | `-1` (auto) | Trees, ores and structures out to here; land shape only beyond |
| `autoDetailVoxelSize` | `4` | For auto: stop trees once Voxy draws blocks this big |
| `otherDimensionFullDetail` | `32` | Full-detail cap in the Nether and the End |
| `afkTurbo` | `true` | Run faster while you are away |
| `afkSeconds` | `60` | Seconds without moving before you count as away |
| `memoryPausePercent` | `90` | Wait while Java memory is above this (0 = never) |
| `autoTuneOnFirstAfk` | `true` | Run the speed tune once, the first time you are away |
| `fastLighting` | `true` | Sky light from terrain height (faster) |
| `maxConcurrent` | 4x CPU threads (16-128) | Most chunks at once while standing still |
| `activeConcurrent` | `6` | Most chunks at once while moving (0 = pause) |
| `idleSeconds` | `3` | Seconds still before speeding back up |
| `rampPerSecond` | `4` | How fast it climbs back to full speed |
| `frameRateAware` | `true` | Back off when FPS dips |
| `pauseOnBattery` | `true` | Pause while a laptop is unplugged |
| `flyAhead` | `true` | Generate ahead when flying fast |
| `generateWhileEmpty` | `true` | Dedicated servers: keep generating around spawn and where players last were while nobody is online |
| `minFreeDiskGb` | `5` | Pause while the world's drive has less free space than this (0 = never) |
| `saveFarTerrain` | `false` | `true` = also save far chunks that only have the land shape (see Disk use) |
| `hud` | `WHILE_GENERATING` | `OFF`, `WHILE_GENERATING` (not for small top-ups as you move around), `ALWAYS` |
| `hudCorner` | `TOP_LEFT` | Corner for the progress display |
| `announceDone` | `true` | Chat message when everything in range is done |
| `tickBudgetMs` | `40` | Back off when the server tick is slower than this |
| `holdTicks` | `200` | Keep finished chunks loaded this long so neighbours reuse them |
| `recenterChunks` | `8` | Restart from your position after moving this far |

## Disk use
Most of the land Farground fills in is far away, where it only generates the land shape (no
trees). Those far chunks aren't saved: your LOD mod already has them, and Minecraft's
land-shape step only writes into its own chunk, so if you ever go there they are re-created
exactly the same. Chunks with trees, and the chunks next to them, are always saved, because
trees spill over into neighbouring chunks and would otherwise be cut off.

While generating, Minecraft also saves early copies of the chunks around the ones it is working
on. Farground uses those to go faster, then deletes them once it is well past them, and shrinks
the region files when the world closes (usually well under a second, 20 seconds at most). It only
deletes copies from before any blocks existed, so they can't hold anything from a neighbour.

Measured on a new world filled out to 128 chunks with full detail to 16: region files were
59 MB after closing, against 305 MB with everything saved, and generating was no slower. A band
of early copies stays just outside your generate distance, ready for when it grows.

Tested in-game: an area filled in by Farground, left to unload, then fully loaded again has the
same trees at its edges as a world Farground never touched, within the small differences any
two runs have. A control that deleted saved chunks with trees lost about a quarter of the leaves
along its edge. Set `saveFarTerrain` to `true` to save everything anyway.

`/farground prune` frees the same space in worlds generated before 1.11.0. It runs once, after
the world has closed and saved, and:
- deletes only chunks that have just the land shape, and only when no chunk next to them has
  trees (a chunk you have been near is never touched),
- copies every region file it changes to `farground-prune-backup` in the world folder first.

Your LOD mod keeps the far view, so nothing changes on screen. If you travel into pruned land,
Minecraft generates it again (same seed, same terrain). Delete the backup folder once you are
happy.

## Dedicated servers
Put Farground and your LOD mod on the server:
- **Distant Horizons:** Farground + Distant Horizons. Players need Distant Horizons.
- **Voxy:** Farground + Voxy + Sodium + Voxy Server. Players need Voxy, Sodium and Voxy Server.

Farground generates finished chunks around online players, throttled by server tick time,
and the LOD mod stores them and sends them to players. Operators can fill an area ahead of
time with `/farground area <x> <z> <radius>`, or the whole world border with
`/farground area border` (also from the server console, with nobody online). Area jobs are
saved with the world and carry on after a restart. Tested on 26.3 with both: an 81x81-chunk
area at full detail took under a minute.

While nobody is online, Farground keeps going around spawn and where each player last was,
and holds off the server's `pause-when-empty-seconds` until that land is done; then the
server pauses as usual (`generateWhileEmpty`). Players who have Farground installed see the
progress display in the corner on the server too; players without it (including Bedrock
players through Geyser) can join as normal. The automatic radius, terrain-only rings, fast
lighting and FPS checks are singleplayer-only.

## Existing worlds
Farground loads chunks you have already explored straight from disk (no regenerating), so
running it in an old world imports that terrain into Voxy too.

## Building
Fabric:
```
gradlew build -Pmc=1.21.1
gradlew build -Pmc=26.2
gradlew build -Pmc=26.3
gradlew build -Pmc=26.4
```
NeoForge (shares all the code in `src/`; only the loader hookup lives in `neoforge/src/`):
```
gradlew -p neoforge build -Pmc=1.21.1
gradlew -p neoforge build -Pmc=26.2
gradlew -p neoforge build -Pmc=26.3
gradlew -p neoforge build -Pmc=26.4
```
The release files for 26.x are both of those in one jar. After building Fabric:
```
gradlew -p neoforge combinedJar -Pmc=26.4
```
The jars end up in `build/libs/`, `neoforge/build/libs/` and `neoforge/build/combined/`. Library versions for each
Minecraft version are in `versions/<mc>.properties` and `neoforge/versions/<mc>.properties`.
Code that only one loader needs goes in `src/main/java/dev/farground/fabric/` or
`neoforge/src/`; everything else talks to the loader through `Platform`. Code and mixins for one
Minecraft version only go in `src/mc<version>/` (both builds add it), and what all 26.x versions
share but 1.21.1 does differently in `src/mc26/`. More in
[CONTRIBUTING.md](CONTRIBUTING.md).

If Gradle fails with "Unable to establish loopback connection" on Windows, point Java's local
sockets somewhere outside the temp folder first:
```
$env:JAVA_TOOL_OPTIONS="-Djdk.net.unixdomain.tmpdir=$env:USERPROFILE\.gradle\sock"
```
Very long folder paths can also break the build; building from a short path helps.
