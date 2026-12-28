package dev.farground.mixin;

import dev.farground.NeighbourSaves;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After a chunk gets its trees and other decorations, its neighbours need saving (see NeighbourSaves). */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
	@Inject(method = "applyBiomeDecoration", at = @At("RETURN"))
	private void farground$saveNeighbours(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, CallbackInfo ci) {
		NeighbourSaves.decorated(level, chunk);
	}
}
