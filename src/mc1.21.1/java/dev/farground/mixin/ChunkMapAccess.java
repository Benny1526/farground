package dev.farground.mixin;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Looks up a loaded or loading chunk. Public in 26.x, not here. */
@Mixin(ChunkMap.class)
public interface ChunkMapAccess {
	@Invoker("getUpdatingChunkIfPresent")
	ChunkHolder farground$holder(long pos);
}
