package de.luckychess.client.gui;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import de.luckychess.chess.ai.BotLevel;
import de.luckychess.client.bot.MonsterDummies;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;

/** Monster-Köpfe in Menüs – gezeichnet mit dem Original-Modell, auf den Kopf gezoomt. */
public final class MonsterIcons {
	private MonsterIcons() {}

	/**
	 * Zeichnet den Kopf des Monsters in ein Quadrat.
	 *
	 * @param turn leichte Drehung in Grad (z. B. Wackeln beim Nachdenken)
	 */
	public static void head(GuiGraphicsExtractor g, BotLevel level, int x, int y, int size, float turn) {
		LivingEntity d = MonsterDummies.get(level);
		if (d == null) return;
		MonsterDummies.pose(d, d.getX(), d.getY(), d.getZ(), 0f, 0f, 0f, 0);
		EntityRenderState s = MonsterDummies.extract(d, 1f);
		s.shadowPieces.clear();
		s.lightCoords = LightCoordsUtil.FULL_BRIGHT;
		if (s instanceof LivingEntityRenderState l) {
			l.bodyRot = 180f + 22f + turn;
			l.yRot = 0f;
			l.xRot = 0f;
		}
		float headSize = level == BotLevel.WITHER ? 0.85f : 0.62f;
		float scale = size / headSize;
		float center = headCenter(level, d);
		Quaternionf cam = new Quaternionf().rotateX(8f * (float) Math.PI / 180f);
		Quaternionf rot = new Quaternionf().rotateZ((float) Math.PI).mul(cam);
		g.entity(s, scale, new Vector3f(0f, center, 0f), rot, cam, x, y, x + size, y + size);
	}

	/** Höhe der Kopfmitte über den Füßen (Blöcke). */
	private static float headCenter(BotLevel level, LivingEntity d) {
		return switch (level) {
			case ZOMBIE, SKELETON -> 1.75f;
			case CREEPER -> 1.4f;
			case ENDERMAN -> 2.65f;
			case WITHER -> 2.95f;
		};
	}

	/** Kleine goldene Krone (Pixel-Grafik) – für besiegte Monster. */
	public static void crown(GuiGraphicsExtractor g, int x, int y) {
		int gold = 0xFFFFC21A, dark = 0xFFB07800;
		g.fill(x, y + 2, x + 1, y + 6, gold);
		g.fill(x + 3, y, x + 4, y + 6, gold);
		g.fill(x + 6, y + 2, x + 7, y + 6, gold);
		g.fill(x, y + 4, x + 7, y + 7, gold);
		g.fill(x, y + 6, x + 7, y + 7, dark);
		g.fill(x + 3, y + 4, x + 4, y + 5, 0xFFE03030);
	}
}
