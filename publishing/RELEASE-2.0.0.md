# Releasing Farground 1.11.1

A small fix release. Do these in order. Nothing goes public until step 4.

## 1. Test in-game
1.11.1 has one change: Farground notices when Voxy's storage for a world was replaced and
fills the distance in again.

- [x] Updating keeps your progress: "Maybe forever" opened with the new jar, wrote
      `voxy/<id>/farground-id.txt` and `data/farground/minecraft_overworld.bin.voxy`, and
      didn't regenerate anything (2026-11-29).
- [x] A normal session and closing the world are clean (2026-11-29, 20:19-22:00).
- [ ] Optional: in a copy of a world, close it, rename its `voxy/<id>` folder, and reopen it.
      The log says "Voxy's storage for minecraft:overworld is new or was replaced" and the
      distance fills in again.

## 2. Build the release jars
The four 1.11.1 jars are already built and in `dist\` and both upload kits (2026-11-30).
`build-release.ps1` can't build the Fabric jars inside the Favorites folder (Loom can't
replace a Minecraft jar there), so a rebuild goes through a copy in `%TEMP%\fgbuild`.

## 3. Commit, tag and push
Suggested commit message:

```
1.11.1: rebuild distant terrain when Voxy's storage is replaced
```

The fix itself is already committed. Then tag `v1.11.1` and push `main` and the tag. GitHub
Actions builds both Minecraft versions on the push.

## 4. Publish
1. **GitHub release** for `v1.11.1`: notes from `curseforge-kit/3-changelog-1.11.1.md`, the four
   jars from `dist\` attached.
2. **CurseForge:** follow `curseforge-kit/CHECKLIST.md`. The description hasn't changed, so skip
   part A and upload the four files.
3. **Modrinth:** follow `modrinth-kit/CHECKLIST.md`. Same here: skip part A, add the four versions.

Use the same changelog everywhere. Do all three on the same day, so nobody finds a version on one
site that isn't on the others.
