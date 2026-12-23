# Releasing Farground 2.0.1

A small fix: `/farground` typed in chat on a server reaches the server's command instead of
being answered "only runs in singleplayer" by the player's own game. Also adds Minecraft 26.4
(with Distant Horizons only; Voxy has no 26.4 version yet). Do these in order.
Nothing goes public until step 4.

## 1. Test
- [ ] On the real server, joined from Prism with 2.0.1 installed: `/farground status` in chat
      shows the server's status (needs op), and tab-completion offers the server's subcommands.
- [ ] Singleplayer: `/farground status` still answers as before.
- [ ] Minecraft 26.4, Fabric and NeoForge (Prism test instances): distant land fills in with no gaps,
      and Farground slows down while you move.

## 2. Build the release jars
The six 2.0.1 jars are built and in `dist\` and both upload kits (2026-12-23). Fabric jars are
built through the copy in `%TEMP%\fgbuild` (Loom can't replace a Minecraft jar in Favorites).

## 3. Commit, tag and push
Commit, tag `v2.0.1`, push with `main`. GitHub Actions builds every Minecraft version.

## 4. Publish
1. **GitHub release** for `v2.0.1`: notes from `curseforge-kit/3-changelog-2.0.1.md`, the six
   jars from `dist\` attached.
2. **CurseForge:** follow `curseforge-kit/CHECKLIST.md` (the description now lists 26.4: do part A).
3. **Modrinth:** follow `modrinth-kit/CHECKLIST.md` (same: do part A).

Use the same changelog everywhere, and do all three on the same day.
