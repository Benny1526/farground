# Releasing Farground 2.0.2

Fixes trees being cut off at chunk edges (26.3 and 26.4), and adds Minecraft 1.21.1 (Fabric with
Distant Horizons only). Do these in order. Nothing goes public until step 4.

## 1. Test
- [ ] On the real server, joined from Prism with 2.0.2 installed: `/farground status` in chat
      shows the server's status (needs op). Left over from 2.0.1.
- [ ] Minecraft 1.21.1, Fabric (a Prism instance): distant land fills in with no gaps, and
      Farground slows down while you move.

## 2. Build the release jars
The new logo (Modrinth asked for one that isn't AI-made) isn't in these jars; it goes into the
next version.

The seven 2.0.2 jars are built and in `dist\` and both upload kits (2026-12-28). Fabric jars are
built through the copy in `%TEMP%\fgbuild` (Loom can't replace a Minecraft jar in Favorites).

## 3. Commit, tag and push
Commit, tag `v2.0.2`, push with `main`. GitHub Actions builds every Minecraft version.

## 4. Publish
1. **GitHub release** for `v2.0.2`: notes from `curseforge-kit/3-changelog-2.0.2.md`, the seven
   jars from `dist\` attached.
2. **CurseForge:** follow `curseforge-kit/CHECKLIST.md` (the description now lists 1.21.1: do part A).
3. **Modrinth:** follow `modrinth-kit/CHECKLIST.md` (same: do part A).

Use the same changelog everywhere, and do all three on the same day.
