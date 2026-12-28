package dev.farground.fabric;

import dev.farground.ServerStatus;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Fabric API names that differ between 26.x and older versions. src/mc1.21.1 has its own copy. */
final class FabricCompat {
	private FabricCompat() {}

	static void registerStatusPayload() {
		PayloadTypeRegistry.clientboundPlay().register(ServerStatus.TYPE, ServerStatus.CODEC);
	}
}
