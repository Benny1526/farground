package dev.farground;

import dev.farground.mixin.ChunkMapAccess;
import dev.farground.mixin.ServerChunkCacheAccess;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/** The game calls that differ between Minecraft versions, for 1.21.1. The 26.x copy is in src/mc26. */
final class GameCompat {
	private GameCompat() {}

	// ---- Names ----

	/** "minecraft:overworld" and so on. */
	static String name(ResourceKey<?> key) {
		return key.location().toString();
	}

	/** The dimension with this name. Throws a RuntimeException if the name isn't valid. */
	static ResourceKey<Level> dimension(String name) {
		return ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(name));
	}

	static Optional<ChunkStatus> chunkStatus(String name) {
		return BuiltInRegistries.CHUNK_STATUS.getOptional(ResourceLocation.withDefaultNamespace(name));
	}

	static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String name) {
		return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("farground", name));
	}

	/** Who may use /farground on a dedicated server: operators of level 2 (gamemasters) and up. */
	static Predicate<CommandSourceStack> operators() {
		return source -> source.hasPermission(2);
	}

	static String string(CompoundTag tag, String key, String fallback) {
		return tag.contains(key, Tag.TAG_STRING) ? tag.getString(key) : fallback;
	}

	// ---- Positions ----

	static int x(ChunkPos pos) { return pos.x; }
	static int z(ChunkPos pos) { return pos.z; }
	static long pack(int cx, int cz) { return ChunkPos.asLong(cx, cz); }

	record Spawn(ResourceKey<Level> dim, int chunkX, int chunkZ) {}

	/** Before 1.21.9, the world spawn is always in the Overworld. */
	static Spawn spawn(MinecraftServer server) {
		var pos = server.overworld().getSharedSpawnPos();
		return new Spawn(Level.OVERWORLD, pos.getX() >> 4, pos.getZ() >> 4);
	}

	// ---- Chunks ----

	/** Times out on its own as a safety net. */
	private static final TicketType<ChunkPos> TICKET =
			TicketType.create("farground", Comparator.comparingLong(ChunkPos::toLong), 20 * 60);

	// Straight to the ticket manager: ServerChunkCache.addRegionTicket would also mark the chunk as
	// ticking, and Farground's tickets only load.
	static void addTicket(ServerChunkCache chunks, ChunkPos pos, int ticketLevel) {
		chunks.chunkMap.getDistanceManager().addTicket(TICKET, pos, ticketLevel, pos);
	}

	static void removeTicket(ServerChunkCache chunks, ChunkPos pos, int ticketLevel) {
		chunks.chunkMap.getDistanceManager().removeTicket(TICKET, pos, ticketLevel, pos);
	}

	/** The chunk's holder if it is loaded or loading, else null. */
	static ChunkHolder holder(ServerLevel level, int cx, int cz) {
		return ((ChunkMapAccess) level.getChunkSource().chunkMap).farground$holder(ChunkPos.asLong(cx, cz));
	}

	/** Tells Minecraft the chunk has nothing new to save. */
	static void markSaved(ChunkAccess chunk) {
		chunk.setUnsaved(false);
	}

	/** Makes sure Minecraft saves the chunk when it unloads. */
	static void markUnsaved(ChunkAccess chunk) {
		chunk.setUnsaved(true);
	}

	static int minSectionY(ChunkAccess chunk) {
		return chunk.getMinSection();
	}

	static LevelChunkSection copy(LevelChunkSection section) {
		var biomes = section.getBiomes();
		return new LevelChunkSection(section.getStates().copy(),
				biomes instanceof PalettedContainer<Holder<Biome>> b ? b.copy() : biomes);
	}

	/** Does full sky light fall straight down through this block? */
	static boolean lightFallsThrough(BlockState state) {
		return state.propagatesSkylightDown(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
	}

	/** How much the block dims light that enters it. */
	static int lightDampening(BlockState state) {
		return state.getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
	}

	/**
	 * While waiting on the server thread: lets the chunk system get on with its work. A 1.21.1 server
	 * only does that by itself while there is time left in the current tick, so not while closing.
	 */
	static void workOnChunks(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			while (level.getChunkSource().pollTask()) { }
		}
	}

	/** Schedules the work and returns without blocking the server thread. */
	static CompletableFuture<ChunkResult<ChunkAccess>> chunkFuture(ServerChunkCache chunks, int cx, int cz, ChunkStatus target) {
		return ((ServerChunkCacheAccess) chunks).farground$chunkFuture(cx, cz, target, true);
	}
}
