# Releasing Farground 2.0.0

A major update for servers. Do these in order. Nothing goes public until step 4.

## 1. Test
- [x] On a copy of the Geyser server (fresh world, nobody online, 2026-12-16): generates around
      spawn at ~170 chunks/s and keeps the server awake; once done, the server pauses 60 s later
      and saves first.
- [x] Area jobs: `/farground area border` refuses a 100,000-block border and queues a 1,600-block
      one; stopped mid-job, the next start logs "Carrying on with 1 area job(s)" and finishes it.
- [x] Low disk: with `minFreeDiskGb` above the free space it pauses at once with a warning.
- [x] Corner display on the real server, joined from Prism with Farground installed (2026-12-16).
- [ ] Optional: a singleplayer session with the pause menu open for a few minutes; memory stays flat.

## 2. Build the release jars
The four 2.0.0 jars are built and in `dist\` and both upload kits (2026-12-16). Fabric jars are
built through the copy in `%TEMP%\fgbuild` (Loom can't replace a Minecraft jar in Favorites).

## 3. Commit, tag and push
Done: `v2.0.0` tagged and pushed with `main`. GitHub Actions builds both Minecraft versions.

## 4. Publish
1. **GitHub release** for `v2.0.0`: notes from `curseforge-kit/3-changelog-2.0.0.md`, the four
   jars from `dist\` attached.
2. **CurseForge:** follow `curseforge-kit/CHECKLIST.md`. The description changed (server
   features), so do part A too, then upload the four files.
3. **Modrinth:** follow `modrinth-kit/CHECKLIST.md`. Same: part A for the description, then add
   the four versions.

Use the same changelog everywhere. Do all three on the same day, so nobody finds a version on one
site that isn't on the others.
