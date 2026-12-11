package de.luckychess.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Piece;
import de.luckychess.client.model.ModelLayers;
import de.luckychess.client.view.MiniBoardView;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichnet die Mini-Figuren auf dem Mini-Schachbrett und – während der
 * Draufsicht – farbige Markierungen (Auswahl, erlaubte Züge, letzter Zug, Schach).
 */
public class MiniChessboardRenderer implements BlockEntityRenderer<MiniChessboardBlockEntity, MiniBoardRenderState> {
	/** 16 Modell-Pixel Fußbreite = 92 % eines Mini-Feldes (größer als früher, besser lesbar). */
	private static final float PIECE_SCALE = (float) (MiniBoardView.SQUARE * 0.92);
	/** Umrandung der Mini-Figuren in Modell-Pixeln. */
	private static final float OUTLINE = 0.9f;

	private final ModelPart[] models;

	public MiniChessboardRenderer(BlockEntityRendererProvider.Context ctx) {
		this.models = ModelLayers.bakeAll(ctx::bakeLayer);
	}

	@Override
	public MiniBoardRenderState createRenderState() {
		return new MiniBoardRenderState();
	}

	@Override
	public void extractRenderState(MiniChessboardBlockEntity be, MiniBoardRenderState state, float partialTick, Vec3 cameraPos,
								   ModelFeatureRenderer.CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumbling);
		BlockState bs = be.getBlockState();
		ChessGame game = be.game();
		ChessBoard board = game.board();
		state.whiteYaw = MiniBoardView.rankDir(bs).toYRot();
		state.centers = MiniBoardView.squareCenters(bs);
		for (int sq = 0; sq < 64; sq++) state.pieces[sq] = board.get(sq);
		// Auswahl und Maus nur in der eigenen Draufsicht; letzter Zug und Schach sieht jeder
		boolean mine = MiniBoardView.isActive(be.getBlockPos()) && !MiniBoardView.is2D();
		Highlights.compute(game, mine ? MiniBoardView.selected : -1, mine ? MiniBoardView.hovered : -1, state.highlight);
	}

	@Override
	public void submit(MiniBoardRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.centers == null) return;
		for (int sq = 0; sq < 64; sq++) {
			Vec3 c = state.centers[sq];
			if (state.highlight[sq] != Highlights.NONE) {
				pose.pushPose();
				pose.translate(c.x, c.y + 0.001, c.z);
				BoardOverlayRenderer.submitSquare(pose, collector, state.highlight[sq], 1f, (float) MiniBoardView.SQUARE);
				pose.popPose();
			}
			int piece = state.pieces[sq];
			if (piece == Piece.EMPTY) continue;
			pose.pushPose();
			pose.translate(c.x, c.y, c.z);
			float yaw = Piece.isWhite(piece) ? state.whiteYaw : state.whiteYaw + 180f;
			PieceRendering.submit(models, piece, PIECE_SCALE, yaw, pose, collector, state.lightCoords, OUTLINE);
			pose.popPose();
		}
	}
}
