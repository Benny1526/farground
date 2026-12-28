package dev.farground.fabric;

import dev.farground.FargroundClient;
import dev.farground.Hud;
import dev.farground.ServerStatus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Fabric client entry point: the HUD line and the singleplayer /farground command. */
public final class FargroundFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FargroundClient.init();
		FabricHudHook.register(new Hud());
		ClientPlayNetworking.registerGlobalReceiver(ServerStatus.TYPE, (status, context) -> ServerStatus.receive(status));
		var replies = new FargroundClient.Replies<FabricClientCommandSource>(
				FabricClientCommandSource::sendFeedback, FabricClientCommandSource::sendError);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) ->
				dispatcher.register(FargroundClient.commandTree(replies).requires(s -> FargroundClient.hostingWorld())));
	}
}
