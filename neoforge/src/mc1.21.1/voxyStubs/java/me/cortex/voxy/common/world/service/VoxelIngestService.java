package me.cortex.voxy.common.world.service;

import me.cortex.voxy.common.world.WorldEngine;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** Stand-in, see WorldEngine. */
public class VoxelIngestService {
	public int getTaskCount() {
		throw new AssertionError();
	}

	public static boolean rawIngest(WorldEngine engine, LevelChunkSection section, int x, int y, int z, DataLayer blockLight, DataLayer skyLight) {
		throw new AssertionError();
	}
}
