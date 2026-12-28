package dev.farground.neoforge;

import dev.farground.Hud;
import dev.farground.HudCanvas;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Registers the HUD line. NeoForge renamed this event in 26.4, so each src/mc* folder has its own copy. */
final class HudHook {
	private HudHook() {}

	static void register(IEventBus modBus, Hud hud) {
		modBus.addListener((RegisterGuiLayersEvent e) ->
				e.registerAboveAll(Identifier.fromNamespaceAndPath("farground", "status"), new HudCanvas.Layer(hud)::extractRenderState));
	}
}
