package me.cortex.voxy.client;

import me.cortex.voxy.commonImpl.VoxyInstance;

import java.nio.file.Path;

/** Stand-in, see WorldEngine. */
public class VoxyClientInstance extends VoxyInstance {
	public Path getStorageBasePath() {
		throw new AssertionError();
	}
}
