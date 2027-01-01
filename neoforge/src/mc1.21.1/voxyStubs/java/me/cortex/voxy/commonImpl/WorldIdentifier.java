package me.cortex.voxy.commonImpl;

import me.cortex.voxy.common.world.WorldEngine;
import net.minecraft.world.level.Level;

/** Stand-in, see WorldEngine. */
public class WorldIdentifier {
	public static WorldIdentifier of(Level level) {
		throw new AssertionError();
	}

	public WorldEngine getOrCreateEngine() {
		throw new AssertionError();
	}

	public String getWorldId() {
		throw new AssertionError();
	}
}
