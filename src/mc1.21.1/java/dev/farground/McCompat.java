package dev.farground;

import oshi.hardware.PowerSource;

import java.util.List;

/** Names that moved between Minecraft versions. Each src/mc* folder has its own copy. */
final class McCompat {
	private McCompat() {}

	/** The computer's batteries, from the OSHI library Minecraft ships. */
	static List<PowerSource> powerSources() {
		return new oshi.SystemInfo().getHardware().getPowerSources();
	}
}
