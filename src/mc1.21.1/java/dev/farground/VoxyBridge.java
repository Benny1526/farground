package dev.farground;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

import java.nio.file.Path;

/**
 * Voxy has no version for Minecraft 1.21.1, so here Farground only feeds Distant Horizons. If an
 * unofficial Voxy build is installed anyway, Farground leaves it alone. The real one is in src/mc26.
 */
final class VoxyBridge {
	private VoxyBridge() {}

	/** Whether this Farground build can feed Voxy at all. */
	static final boolean SUPPORTED = false;

	static String notReady() { return null; }
	static boolean enabledFor(ServerLevel level) { return false; }
	static Path worldFolder(ServerLevel level) { return null; }
	static boolean send(ServerLevel level, ChunkAccess chunk, int cx, int cz, boolean realLight) { return false; }
}
