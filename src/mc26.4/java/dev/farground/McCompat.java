package dev.farground;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.server.permissions.PermissionCheck;
import oshi.hardware.PowerSource;

import java.util.List;

/** Names that moved between Minecraft versions. Each src/mc* folder has its own copy. */
final class McCompat {
	private McCompat() {}

	/** The permission level operators need for /farground on a dedicated server. */
	static final PermissionCheck GAMEMASTERS = CommandPermissionLevels.LEVEL_GAMEMASTERS;

	/** The computer's batteries, from the OSHI library Minecraft ships. */
	static List<PowerSource> powerSources() {
		return new oshi.ffm.SystemInfo().getHardware().getPowerSources();
	}
}
