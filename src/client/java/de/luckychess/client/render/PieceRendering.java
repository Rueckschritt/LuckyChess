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
import net.minecraft.util.LightCoordsUtil;

/** Gemeinsames Zeichnen einer Figur (großes Brett und Mini-Brett). */
public final class PieceRendering {
	private PieceRendering() {}

	/** Farbe (ARGB) der weißen Figuren – helles Elfenbein. */
	public static final int WHITE_COLOR = 0xFFF7F0E2;
	/** Farbe (ARGB) der schwarzen Figuren – sehr dunkles Grau. */
	public static final int BLACK_COLOR = 0xFF26252B;
	/** Umrandung: dunkel bei Weiß, hell bei Schwarz. */
	public static final int WHITE_OUTLINE = 0xFF141316;
	public static final int BLACK_OUTLINE = 0xFFD9D4C8;

	public static final RenderType SOLID = RenderTypes.entitySolid(ModelLayers.PIECE_TEXTURE);
	public static final RenderType TRANSLUCENT = RenderTypes.entityTranslucent(ModelLayers.PIECE_TEXTURE);

	/** Höhe der Modelle in Modell-Pixeln (für eine gleichmäßige Umrandung oben). */
	private static final float[] HEIGHT = {1, 25, 29, 34, 27, 33, 41};

	/**
	 * Zeichnet eine Figur am aktuellen Ursprung des PoseStacks.
	 *
	 * @param scale   1 = Modell in Originalgröße (16 Modell-Pixel = 1 Block)
	 * @param yaw     Blickrichtung wie bei Minecraft (0 = Süden)
	 * @param outline Dicke der Umrandung in Modell-Pixeln (0 = keine)
	 */
	public static void submit(ModelPart[] models, int piece, float scale, float yaw, PoseStack pose,
							  SubmitNodeCollector collector, int light, float outline) {
		submit(models, piece, scale, yaw, pose, collector, light, outline, 0);
	}

	/** Wie oben, mit eigener Farbe der Umrandung (0 = Standard), z. B. gelb für die gewählte Figur. */
	public static void submit(ModelPart[] models, int piece, float scale, float yaw, PoseStack pose,
							  SubmitNodeCollector collector, int light, float outline, int outlineColor) {
		int type = Piece.type(piece);
		if (type < 1 || type > 6 || models[type] == null) return;
		boolean white = Piece.isWhite(piece);
		pose.pushPose();
		pose.rotateDegrees(Axis.YP, -yaw);
		pose.scale(scale, scale, scale);
		collector.submitModelPart(models[type], pose, SOLID, light, OverlayTexture.NO_OVERLAY, null,
				white ? WHITE_COLOR : BLACK_COLOR, 0);
		if (outline > 0) {
			// "Umgedrehte Hülle": dieselbe Figur etwas größer und gespiegelt. Durch das
			// Spiegeln zeigt die Grafikkarte nur die Innenseiten – sichtbar bleibt ein
			// schmaler Rand um die Figur. Die Modelle sind symmetrisch (Läufer entlang Z,
			// alle anderen entlang X), daher passt die gespiegelte Hülle genau.
			float h = 1f + outline / 8f;
			float v = 1f + outline / HEIGHT[type];
			if (type == Piece.BISHOP) pose.scale(h, v, -h);
			else pose.scale(-h, v, h);
			collector.submitModelPart(models[type], pose, SOLID, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null,
					outlineColor != 0 ? outlineColor : white ? WHITE_OUTLINE : BLACK_OUTLINE, 0);
		}
		pose.popPose();
	}
}
