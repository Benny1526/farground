package dev.farground.mixin;

import dev.farground.Farground;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps a dedicated server running while nobody is online as long as Farground still has land to
 * fill (see Generator.keepServerAwake). Minecraft pauses an empty server after
 * pause-when-empty-seconds; reporting 0 here turns that off for the moment. The empty-time
 * counter restarts, so once Farground is done the server waits the full time, saves and pauses
 * exactly as it normally would.
 */
@Mixin(DedicatedServer.class)
public abstract class DedicatedServerMixin {
	@Inject(method = "pauseWhenEmptySeconds", at = @At("HEAD"), cancellable = true)
	private void farground$stayAwake(CallbackInfoReturnable<Integer> cir) {
		if (Farground.keepServerAwake()) {
			((MinecraftServerAccess) (Object) this).farground$setEmptyTicks(0);
			cir.setReturnValue(0);
		}
	}
}
