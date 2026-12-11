package de.luckychess.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import de.luckychess.client.view.MiniBoardView;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

/**
 * Setzt die Kamera während der Mini-Brett-Draufsicht über das Brett.
 * Der Spieler selbst bleibt stehen; nur das Bild kommt von einer anderen Stelle.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private boolean detached;

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void luckychess$topDownView(float partialTicks, CallbackInfo ci) {
		if (MiniBoardView.isActive()) {
			setRotation(MiniBoardView.yaw(), MiniBoardView.pitch());
			setPosition(MiniBoardView.cameraPos());
			// "losgelöste" Kamera: keine Hand im Bild (den eigenen Spieler blendet EntityRenderDispatcherMixin aus)
			detached = true;
		}
	}

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void luckychess$fixedFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
		if (MiniBoardView.isActive()) cir.setReturnValue(MiniBoardView.FOV);
	}
}
