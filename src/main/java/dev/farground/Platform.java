package dev.farground;

import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * The few things the shared code needs from the mod loader (Fabric or NeoForge). Each loader's
 * entry point fills these in before anything else runs.
 */
public final class Platform {
	private static volatile Predicate<String> modLoaded = id -> false;
	private static volatile Path configDir = Path.of("config");
	private static volatile String loaderName = "unknown";
	/** Sends the corner-display status to a player, if their game has Farground to receive it. */
	private static volatile BiConsumer<ServerPlayer, ServerStatus> statusSender = (p, s) -> {};

	private Platform() {}

	public static void set(String loader, Predicate<String> isModLoaded, Path config) {
		loaderName = loader;
		modLoaded = isModLoaded;
		configDir = config;
	}

	/** Whether a mod with this id is installed. */
	public static boolean isModLoaded(String id) {
		return modLoaded.test(id);
	}

	/** The game's config folder. */
	public static Path configDir() {
		return configDir;
	}

	public static void setStatusSender(BiConsumer<ServerPlayer, ServerStatus> sender) {
		statusSender = sender;
	}

	/** Sends the status to the player; does nothing for players without Farground (vanilla, Bedrock). */
	public static void sendStatus(ServerPlayer player, ServerStatus status) {
		statusSender.accept(player, status);
	}

	/** "Fabric" or "NeoForge". */
	public static String loader() {
		return loaderName;
	}
}
