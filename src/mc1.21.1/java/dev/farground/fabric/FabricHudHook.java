package dev.farground.fabric;

import dev.farground.Hud;
import dev.farground.HudCanvas;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;

/** Registers the HUD line with Fabric API for 1.21.1. The 26.x copy is in src/mc26. */
final class FabricHudHook {
	private FabricHudHook() {}

	static void register(Hud hud) {
		HudRenderCallback.EVENT.register((graphics, delta) -> {
			// Unlike 26.x's HUD elements, this callback still runs while F1 hides the GUI.
			if (!Minecraft.getInstance().options.hideGui) hud.draw(new HudCanvas(graphics));
		});
	}
}
