package net.thecivia.nebe.mixin;

import net.minecraft.client.Minecraft;
import net.thecivia.nebe.CiviaNebe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void civianebe$tick(CallbackInfo ci) {
		CiviaNebe.tick((Minecraft) (Object) this);
	}
}
