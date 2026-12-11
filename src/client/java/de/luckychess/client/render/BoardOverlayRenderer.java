package de.luckychess.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import de.luckychess.client.board.ClientBigBoards;
import de.luckychess.client.model.ModelLayers;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichnet die Feld-Markierungen der großen Bretter als leicht leuchtende,
 * halbtransparente Flächen mit Rahmen direkt auf die Betonblöcke:
 * gelb = ausgewählt, grün = erlaubter Zug, rot = Schlagen, blau = letzter Zug,
 * kräftig rot = König im Schach.
 * <p>
 * Ersetzt die früheren Partikel: Die Markierung kommt aus dem aktuellen Zustand
 * und verschwindet deshalb im selben Bild, in dem man abwählt oder zieht.
 */
public final class BoardOverlayRenderer {
	private BoardOverlayRenderer() {}

	/** Nur Bretter in diesem Umkreis um die Kamera zeichnen. */
	private static final double RANGE = 64;

	private static ModelPart tile;
	private static ModelPart frame;

	public static void render(LevelRenderContext ctx) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		var boards = ClientBigBoards.all();
		if (boards.isEmpty()) return;
		if (tile == null) {
			tile = mc.getEntityModels().bakeLayer(ModelLayers.TILE);
			frame = mc.getEntityModels().bakeLayer(ModelLayers.FRAME);
		}
		Vec3 cam = ctx.levelState().cameraRenderState.pos;
		PoseStack pose = ctx.poseStack();
		SubmitNodeCollector collector = ctx.submitNodeCollector();
		// sanftes "Atmen" der Auswahl, damit sie leicht leuchtet (kein Flackern)
		float pulse = 0.85f + 0.15f * (float) Math.sin((mc.level.getGameTime() + ctx.levelState().worldPartialTicks) * 0.15);

		for (ClientBigBoards.Entry board : boards) {
			if (board.center().distanceToSqr(cam) > RANGE * RANGE) continue;
			for (int sq = 0; sq < 64; sq++) {
				int kind = board.kinds()[sq];
				if (kind == Highlights.NONE) continue;
				BlockPos b = board.squarePos(sq);
				pose.pushPose();
				pose.translate(b.getX() + 0.5 - cam.x, b.getY() + 1.0 + 0.004 - cam.y, b.getZ() + 0.5 - cam.z);
				submitSquare(pose, collector, kind, kind == Highlights.SELECTED ? pulse : 1f, 1f);
				pose.popPose();
			}
		}
	}

	/**
	 * Eine Feld-Markierung (Fläche + Rahmen) am Ursprung, {@code size} = Kantenlänge.
	 * Wird auch vom Mini-Brett benutzt.
	 */
	public static void submitSquare(PoseStack pose, SubmitNodeCollector collector, int kind, float strength, float size) {
		if (tile == null) {
			Minecraft mc = Minecraft.getInstance();
			tile = mc.getEntityModels().bakeLayer(ModelLayers.TILE);
			frame = mc.getEntityModels().bakeLayer(ModelLayers.FRAME);
		}
		int rgb = Highlights.rgb(kind);
		int fillAlpha = switch (kind) {
			case Highlights.LAST -> 0x55;
			case Highlights.HOVER -> 0x40;
			case Highlights.MOVE -> 0x50;
			default -> 0x70;
		};
		int frameAlpha = kind == Highlights.LAST || kind == Highlights.HOVER ? 0x90 : 0xE6;
		int light = LightCoordsUtil.FULL_BRIGHT;
		pose.pushPose();
		pose.scale(size, 0.06f * size, size);
		collector.submitModelPart(tile, pose, PieceRendering.TRANSLUCENT, light, OverlayTexture.NO_OVERLAY, null,
				((int) (fillAlpha * strength) << 24) | rgb, 0);
		pose.popPose();
		pose.pushPose();
		pose.translate(0, 0.002 * size, 0);
		pose.scale(size, 0.12f * size, size);
		collector.submitModelPart(frame, pose, PieceRendering.TRANSLUCENT, light, OverlayTexture.NO_OVERLAY, null,
				((int) (frameAlpha * strength) << 24) | rgb, 0);
		pose.popPose();
	}
}
