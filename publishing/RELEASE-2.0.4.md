# Releasing Farground 2.0.4

Minecraft 1.21.1 on NeoForge (with Distant Horizons, Roxy, or both), and the holes at the corners of
the view distance with Voxy and Roxy. Do these in order. Nothing goes public until step 4.

## 1. Test
- [ ] On the real server, joined from Prism with 2.0.4 installed: `/farground status` in chat
      shows the server's status (needs op). Left over from 2.0.1.
- [ ] Optional: the NeoForge 1.21.1 file on Java 21 (it was tested on Java 25).

## 2. Build the release jars
The five 2.0.4 jars are built and in `dist\` and both upload kits (2026-12-29). Fabric jars are
built through the copy in `%TEMP%\fgbuild` (Loom can't replace a Minecraft jar in Favorites), then
combined with NeoForge's for 26.x (`combinedJar`).

## 3. Commit, tag and push
Commit, push `main`, wait for GitHub Actions to build every version, then tag `v2.0.4` and push it.

## 4. Publish
1. **GitHub release** for `v2.0.4`: notes from `curseforge-kit/3-changelog-2.0.4.md`, the five jars
   from `dist\` attached.
2. **CurseForge:** follow `curseforge-kit/CHECKLIST.md`.
3. **Modrinth:** follow `modrinth-kit/CHECKLIST.md`.

Use the same changelog everywhere, and do all three on the same day.
