package dev.farground.mixin;

import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.concurrent.CompletableFuture;

/** The non-blocking chunk request (the public getChunkFuture() blocks when called from the server thread). */
@Mixin(ServerChunkCache.class)
public interface ServerChunkCacheAccess {
	@Invoker("getChunkFutureMainThread")
	CompletableFuture<ChunkResult<ChunkAccess>> farground$chunkFuture(int x, int z, ChunkStatus status, boolean create);
}
