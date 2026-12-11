package de.luckychess.client.render;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Zustand des Monsters: der eigene (Name) + der des echten Monster-Renderers. */
public class BotMonsterRenderState extends EntityRenderState {
	public EntityRenderState inner;
	/** Vergrößerung des Monsters (siehe BotMonsters.scale). */
	public float scale = 1f;
	@SuppressWarnings("rawtypes")
	public EntityRenderer innerRenderer;
}
