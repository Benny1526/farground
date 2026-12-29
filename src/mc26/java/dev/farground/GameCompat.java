package dev.farground;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * The game calls that differ between Minecraft 26.x and older versions. This copy is for all of
 * 26.x; src/mc1.21.1 has its own. (What differs within 26.x is in {@link McCompat}.)
 */
final class GameCompat {
	private GameCompat() {}

	// ---- Names ----

	/** "minecraft:overworld" and so on. */
	static String name(ResourceKey<?> key) {
		return key.identifier().toString();
	}

	/** The dimension with this name. Throws a RuntimeException if the name isn't valid. */
	static ResourceKey<Level> dimension(String name) {
		return ResourceKey.create(Registries.DIMENSION, Identifier.parse(name));
	}

	static Optional<ChunkStatus> chunkStatus(String name) {
		return BuiltInRegistries.CHUNK_STATUS.getOptional(Identifier.withDefaultNamespace(name));
	}

	static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String name) {
		return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("farground", name));
	}

	/** Who may use /farground on a dedicated server. */
	static Predicate<CommandSourceStack> operators() {
		return Commands.hasPermission(McCompat.GAMEMASTERS);
	}

	static String string(CompoundTag tag, String key, String fallback) {
		return tag.getStringOr(key, fallback);
	}

	// ---- Positions ----

	static int x(ChunkPos pos) { return pos.x(); }
	static int z(ChunkPos pos) { return pos.z(); }
	static long pack(int cx, int cz) { return ChunkPos.pack(cx, cz); }

	record Spawn(ResourceKey<Level> dim, int chunkX, int chunkZ) {}

	static Spawn spawn(MinecraftServer server) {
		var spawn = server.overworld().getRespawnData();
		return new Spawn(spawn.dimension(), spawn.pos().getX() >> 4, spawn.pos().getZ() >> 4);
	}

	// ---- Chunks ----

	/** Loading-only ticket (no ticking). Times out on its own as a safety net. */
	private static final TicketType TICKET = new TicketType(20 * 60, TicketType.FLAG_LOADING);
	private static final int FULL_LEVEL = ChunkLevel.byStatus(FullChunkStatus.FULL);

	static void addTicket(ServerChunkCache chunks, ChunkPos pos, int ticketLevel) {
		chunks.addTicket(new Ticket(TICKET, ticketLevel), pos);
	}

	static void removeTicket(ServerChunkCache chunks, ChunkPos pos, int ticketLevel) {
		chunks.removeTicketWithRadius(TICKET, pos, FULL_LEVEL - ticketLevel);
	}

	/** The chunk's holder if it is loaded or loading, else null. */
	static ChunkHolder holder(ServerLevel level, int cx, int cz) {
		return level.getChunkSource().chunkMap.getUpdatingChunkIfPresent(ChunkPos.pack(cx, cz));
	}

	/** Tells Minecraft the chunk has nothing new to save. */
	static void markSaved(ChunkAccess chunk) {
		chunk.tryMarkSaved();
	}

	/** Makes sure Minecraft saves the chunk when it unloads. */
	static void markUnsaved(ChunkAccess chunk) {
		chunk.markUnsaved();
	}

	static int minSectionY(ChunkAccess chunk) {
		return chunk.getMinSectionY();
	}

	static LevelChunkSection copy(LevelChunkSection section) {
		return section.copy();
	}

	/** Does full sky light fall straight down through this block? */
	static boolean lightFallsThrough(BlockState state) {
		return state.propagatesSkylightDown();
	}

	/** How much the block dims light that enters it. */
	static int lightDampening(BlockState state) {
		return state.getLightDampening();
	}

	/** While waiting on the server thread: 26.x keeps working on chunks by itself, so nothing to do. */
	static void workOnChunks(MinecraftServer server) {}

	/**
	 * ServerChunkCache.getChunkFutureMainThread: the non-blocking request. The public
	 * getChunkFuture() blocks the server thread until the chunk is done when called from it;
	 * this is the private method it wraps, which only schedules the work.
	 *
	 * Called through a method handle instead of an access widener. Widening it meant Loom had to
	 * rewrite the Minecraft jar on every fresh build, which on-access antivirus scanners (seen
	 * with Bitdefender) block by holding the new jar open. A handle costs about the same as a
	 * direct call. Minecraft 26.x runs with its real names on both loaders, so the name holds.
	 */
	private static final MethodHandle CHUNK_FUTURE;
	static {
		try {
			Method m = ServerChunkCache.class.getDeclaredMethod("getChunkFutureMainThread",
					int.class, int.class, ChunkStatus.class, boolean.class);
			m.setAccessible(true);
			CHUNK_FUTURE = MethodHandles.lookup().unreflect(m);
		} catch (ReflectiveOperationException | RuntimeException e) {
			throw new IllegalStateException("Farground needs ServerChunkCache.getChunkFutureMainThread(int, int, ChunkStatus, boolean),"
					+ " which this Minecraft version doesn't have. Farground needs an update for it.", e);
		}
	}

	@SuppressWarnings("unchecked")
	static CompletableFuture<ChunkResult<ChunkAccess>> chunkFuture(ServerChunkCache chunks, int cx, int cz, ChunkStatus target) {
		try {
			return (CompletableFuture<ChunkResult<ChunkAccess>>) CHUNK_FUTURE.invokeExact(chunks, cx, cz, target, true);
		} catch (RuntimeException | Error e) {
			throw e;
		} catch (Throwable t) {
			throw new RuntimeException(t); // it declares no checked exceptions
		}
	}
}
