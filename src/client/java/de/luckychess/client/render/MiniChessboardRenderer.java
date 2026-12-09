package de.luckychess.client.render;

import java.util.Arrays;

import com.mojang.blaze3d.vertex.PoseStack;

import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.chess.Piece;
import de.luckychess.client.model.ModelLayers;
import de.luckychess.client.view.MiniBoardView;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichnet die Mini-Figuren auf dem Mini-Schachbrett und – während der
 * Draufsicht – farbige Markierungen (Auswahl, erlaubte Züge, letzter Zug, Schach).
 */
public class MiniChessboardRenderer implements BlockEntityRenderer<MiniChessboardBlockEntity, MiniBoardRenderState> {
	/** 16 Modell-Pixel Fußbreite = 80 % eines Mini-Feldes. */
	private static final float PIECE_SCALE = (float) (MiniBoardView.SQUARE * 0.8);

	private static final int COLOR_SELECTED = 0x90FFDD33;
	private static final int COLOR_MOVE = 0x8033FF55;
	private static final int COLOR_CAPTURE = 0x90FF4433;
	private static final int COLOR_LAST = 0x50FFFF66;
	private static final int COLOR_CHECK = 0xA0FF2020;
	private static final int COLOR_HOVER = 0x50FFFFFF;

	private final ModelPart[] models;
	private final ModelPart tile;

	public MiniChessboardRenderer(BlockEntityRendererProvider.Context ctx) {
		this.models = ModelLayers.bakeAll(ctx::bakeLayer);
		this.tile = ctx.bakeLayer(ModelLayers.TILE);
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
		Arrays.fill(state.highlight, 0);
		for (int sq = 0; sq < 64; sq++) {
			state.pieces[sq] = board.get(sq);
			state.centers[sq] = MiniBoardView.squareCenterLocal(bs, sq);
		}
		// letzter Zug und Schach sieht jeder
		if (game.lastFrom() >= 0) state.highlight[game.lastFrom()] = COLOR_LAST;
		if (game.lastTo() >= 0) state.highlight[game.lastTo()] = COLOR_LAST;
		if (game.phase() != ChessGame.Phase.WAITING && board.inCheck(board.whiteToMove())) {
			int k = board.kingSquare(board.whiteToMove());
			if (k >= 0) state.highlight[k] = COLOR_CHECK;
		}
		// Auswahl nur in der eigenen Draufsicht
		if (MiniBoardView.isActive(be.getBlockPos())) {
			if (MiniBoardView.hovered >= 0) state.highlight[MiniBoardView.hovered] = COLOR_HOVER;
			if (MiniBoardView.selected >= 0) {
				state.highlight[MiniBoardView.selected] = COLOR_SELECTED;
				for (Move m : MiniBoardView.selectedMoves) {
					boolean capture = board.get(m.to()) != Piece.EMPTY || m.isEnPassant();
					state.highlight[m.to()] = capture ? COLOR_CAPTURE : COLOR_MOVE;
				}
			}
		}
	}

	@Override
	public void submit(MiniBoardRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		for (int sq = 0; sq < 64; sq++) {
			Vec3 c = state.centers[sq];
			if (c == null) continue;
			if (state.highlight[sq] != 0) {
				pose.pushPose();
				pose.translate(c.x, c.y + 0.002, c.z);
				pose.scale((float) MiniBoardView.SQUARE * 0.98f, 0.15f, (float) MiniBoardView.SQUARE * 0.98f);
				collector.submitModelPart(tile, pose, PieceRendering.TRANSLUCENT, state.lightCoords, OverlayTexture.NO_OVERLAY,
						null, state.highlight[sq], 0);
				pose.popPose();
			}
			int piece = state.pieces[sq];
			if (piece == Piece.EMPTY) continue;
			pose.pushPose();
			pose.translate(c.x, c.y, c.z);
			float yaw = Piece.isWhite(piece) ? state.whiteYaw : state.whiteYaw + 180f;
			PieceRendering.submit(models, piece, PIECE_SCALE, yaw, pose, collector, state.lightCoords);
			pose.popPose();
		}
	}
}
