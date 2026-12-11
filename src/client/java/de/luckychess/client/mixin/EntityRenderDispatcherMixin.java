package de.luckychess.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import de.luckychess.client.view.MiniBoardView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;

/**
 * Blendet in der Mini-Brett-Draufsicht den eigenen Spieler aus, damit Kopf und
 * Körper das Brett nicht verdecken. Andere Spieler bleiben sichtbar.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private <E extends Entity> void luckychess$hideSelf(E entity, Frustum frustum, double camX, double camY, double camZ,
														float partialTicks, CallbackInfoReturnable<Boolean> cir) {
		if (MiniBoardView.isActive() && entity == Minecraft.getInstance().player) cir.setReturnValue(false);
	}
}
