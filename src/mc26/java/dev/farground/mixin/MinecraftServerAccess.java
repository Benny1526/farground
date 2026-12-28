package dev.farground.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets DedicatedServerMixin restart the server's empty-time counter. */
@Mixin(MinecraftServer.class)
public interface MinecraftServerAccess {
	@Accessor("emptyTicks")
	void farground$setEmptyTicks(int ticks);
}
