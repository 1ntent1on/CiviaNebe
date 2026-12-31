package net.thecivia.nebe.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.thecivia.nebe.Mlha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vysoké číslo priority: běží až po úpravách mlhy z ostatních modů. */
@Mixin(value = FogRenderer.class, priority = 5000)
public abstract class FogRendererMixin {
	@Inject(method = "setupFog", at = @At("RETURN"))
	private void civianebe$mlha(Camera kamera, int dohled, DeltaTracker cas, float tma, ClientLevel svet, boolean dalsi, CallbackInfoReturnable<FogData> cir) {
		Mlha.oprav(cir.getReturnValue(), kamera, svet, cas.getGameTimeDeltaPartialTick(false));
	}
}
