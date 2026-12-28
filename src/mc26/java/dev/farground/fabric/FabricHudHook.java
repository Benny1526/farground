package dev.farground.fabric;

import dev.farground.Hud;
import dev.farground.HudCanvas;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

/** Registers the HUD line with Fabric API for 26.x. src/mc1.21.1 has its own copy. */
final class FabricHudHook {
	private FabricHudHook() {}

	static void register(Hud hud) {
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("farground", "status"), new HudCanvas.Layer(hud)::extractRenderState);
	}
}
