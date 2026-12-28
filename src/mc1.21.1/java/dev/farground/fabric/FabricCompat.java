package dev.farground.fabric;

import dev.farground.ServerStatus;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Fabric API names that differ between versions, for 1.21.1. The 26.x copy is in src/mc26. */
final class FabricCompat {
	private FabricCompat() {}

	static void registerStatusPayload() {
		PayloadTypeRegistry.playS2C().register(ServerStatus.TYPE, ServerStatus.CODEC);
	}
}
