package dev.farground.neoforge;

import dev.farground.Hud;
import dev.farground.HudCanvas;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Registers the HUD line on 1.21.1. Each src/mc* folder has its own copy. */
final class HudHook {
	private HudHook() {}

	static void register(IEventBus modBus, Hud hud) {
		modBus.addListener((RegisterGuiLayersEvent e) ->
				e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("farground", "status"), (graphics, delta) -> {
					if (!Minecraft.getInstance().options.hideGui) hud.draw(new HudCanvas(graphics));
				}));
	}
}
