package dev.pearlcolors.mixin;

import dev.pearlcolors.client.PearlHelper;
import dev.pearlcolors.config.PearlConfig;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

	/** Makes pearls render with the glow outline. */
	@Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
	private void pearlcolors$glow(CallbackInfoReturnable<Boolean> cir) {
		Entity self = (Entity) (Object) this;
		if (PearlConfig.get().glow && PearlHelper.colorFor(self) != -1) cir.setReturnValue(true);
	}

	/** The outline uses the "team color": give pearls our color. */
	@Inject(method = "getTeamColor", at = @At("RETURN"), cancellable = true)
	private void pearlcolors$color(CallbackInfoReturnable<Integer> cir) {
		Entity self = (Entity) (Object) this;
		int c = PearlHelper.colorFor(self);
		if (c != -1) cir.setReturnValue(c);
	}
}
