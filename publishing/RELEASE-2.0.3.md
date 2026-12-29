# Releasing Farground 2.0.3

One file for Fabric and NeoForge on 26.x, Roxy support on 1.21.1, Minecraft 26.4.1, and the new logo.
Do these in order. Nothing goes public until step 4.

## 1. Test
- [ ] On the real server, joined from Prism with 2.0.3 installed: `/farground status` in chat
      shows the server's status (needs op). Left over from 2.0.1.
- [ ] The 26.4 file in both Prism test instances (Fabric and NeoForge): distant land fills in.

## 2. Build the release jars
The four 2.0.3 jars are built and in `dist\` and both upload kits (2026-12-29). Fabric jars are
built through the copy in `%TEMP%\fgbuild` (Loom can't replace a Minecraft jar in Favorites), then
combined with NeoForge's (`combinedJar`).

## 3. Commit, tag and push
Commit, tag `v2.0.3`, push with `main`. GitHub Actions builds every Minecraft version.

## 4. Publish
1. **GitHub release** for `v2.0.3`: notes from `curseforge-kit/3-changelog-2.0.3.md`, the four jars
   from `dist\` attached.
2. **CurseForge:** follow `curseforge-kit/CHECKLIST.md`.
3. **Modrinth:** follow `modrinth-kit/CHECKLIST.md`.

Use the same changelog everywhere, and do all three on the same day.
