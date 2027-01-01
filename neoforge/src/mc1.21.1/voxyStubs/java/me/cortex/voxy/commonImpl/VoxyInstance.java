package me.cortex.voxy.commonImpl;

import me.cortex.voxy.common.world.service.VoxelIngestService;

/** Stand-in, see WorldEngine. */
public abstract class VoxyInstance {
	public VoxelIngestService getIngestService() {
		throw new AssertionError();
	}

	public boolean isIngestEnabled(WorldIdentifier id) {
		throw new AssertionError();
	}
}
