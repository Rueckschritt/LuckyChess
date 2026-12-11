package de.luckychess.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import de.luckychess.bot.BotMonsters;
import de.luckychess.client.bot.MonsterDummies;
import de.luckychess.entity.BotMonsterEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * Zeichnet das Monster am Brett mit dem Original-Modell (über eine Puppe, siehe
 * {@link MonsterDummies}). Es schaut aufs Brett; beim Nachdenken wiegt es den Kopf.
 */
public class BotMonsterRenderer extends EntityRenderer<BotMonsterEntity, BotMonsterRenderState> {
	public BotMonsterRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.shadowRadius = 0.8f;
	}

	@Override
	public BotMonsterRenderState createRenderState() {
		return new BotMonsterRenderState();
	}

	@Override
	@SuppressWarnings("rawtypes")
	public void extractRenderState(BotMonsterEntity entity, BotMonsterRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.inner = null;
		state.innerRenderer = null;
		LivingEntity dummy = MonsterDummies.get(entity.kind());
		if (dummy == null) return;
		float yaw = entity.getYRot(partialTick);
		float t = entity.tickCount + partialTick;
		float headYaw = yaw, pitch = 28f;
		if (entity.isThinking()) {
			// grübeln: Kopf langsam hin und her, mal nach unten aufs Brett
			headYaw += Mth.sin(t * 0.12f) * 28f;
			pitch = 22f + Mth.sin(t * 0.27f) * 12f;
		}
		MonsterDummies.pose(dummy, entity.getX(), entity.getY(), entity.getZ(), yaw, headYaw, pitch, entity.tickCount);
		state.inner = MonsterDummies.extract(dummy, partialTick);
		state.scale = BotMonsters.scale(entity.kind());
		EntityRenderer r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(dummy);
		state.innerRenderer = r;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void submit(BotMonsterRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.inner != null && state.innerRenderer != null) {
			pose.pushPose();
			pose.scale(state.scale, state.scale, state.scale);
			state.innerRenderer.submit(state.inner, pose, collector, camera);
			pose.popPose();
		}
		super.submit(state, pose, collector, camera); // Namensschild
	}
}
