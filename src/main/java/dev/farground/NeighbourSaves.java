package dev.farground;

import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;

/**
 * Trees and other decorations spill into the chunks next to the one being decorated, but Minecraft
 * doesn't mark those chunks as changed. Normally that doesn't matter, because they were never saved
 * in between. Farground tells Minecraft not to save far terrain-only chunks (Generator.skipSaving),
 * so if one of those is still loaded when its neighbour is decorated, it has to be marked again, or
 * the parts of the trees inside it would be lost.
 */
public final class NeighbourSaves {
	private NeighbourSaves() {}

	/** Called on a world-gen thread right after the chunk was decorated. */
	public static void decorated(WorldGenLevel level, ChunkAccess chunk) {
		int cx = GameCompat.x(chunk.getPos()), cz = GameCompat.z(chunk.getPos());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				// Chunks that are already fully loaded take no decorations here, and must only be
				// marked on the server thread, so leave those alone.
				if (level.getChunk(cx + dx, cz + dz) instanceof ProtoChunk c && !(c instanceof ImposterProtoChunk)) {
					GameCompat.markUnsaved(c);
				}
			}
		}
	}
}
