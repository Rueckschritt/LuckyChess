package de.luckychess.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import de.luckychess.chess.Piece;
import de.luckychess.client.model.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Gemeinsames Zeichnen einer Figur (großes Brett und Mini-Brett). */
public final class PieceRendering {
	private PieceRendering() {}

	/** Farbe (ARGB) der weißen Figuren – leicht elfenbeinfarben. */
	public static final int WHITE_COLOR = 0xFFF2EBDD;
	/** Farbe (ARGB) der schwarzen Figuren – sehr dunkles Grau. */
	public static final int BLACK_COLOR = 0xFF2E2D33;

	public static final RenderType SOLID = RenderTypes.entitySolid(ModelLayers.PIECE_TEXTURE);
	public static final RenderType TRANSLUCENT = RenderTypes.entityTranslucent(ModelLayers.PIECE_TEXTURE);

	/**
	 * Zeichnet eine Figur am aktuellen Ursprung des PoseStacks.
	 *
	 * @param scale 1 = Modell in Originalgröße (16 Modell-Pixel = 1 Block)
	 * @param yaw   Blickrichtung wie bei Minecraft (0 = Süden)
	 */
	public static void submit(ModelPart[] models, int piece, float scale, float yaw, PoseStack pose,
							  SubmitNodeCollector collector, int light) {
		int type = Piece.type(piece);
		if (type < 1 || type > 6 || models[type] == null) return;
		pose.pushPose();
		pose.rotateDegrees(Axis.YP, -yaw);
		pose.scale(scale, scale, scale);
		collector.submitModelPart(models[type], pose, SOLID, light, OverlayTexture.NO_OVERLAY, null,
				Piece.isWhite(piece) ? WHITE_COLOR : BLACK_COLOR, 0);
		pose.popPose();
	}
}
