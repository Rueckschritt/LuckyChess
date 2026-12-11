package de.luckychess.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import de.luckychess.client.board.ClientBigBoards;
import de.luckychess.client.model.ModelLayers;
import de.luckychess.entity.ChessPieceEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Zeichnet die großen Figuren auf dem Beton-Brett. */
public class ChessPieceRenderer extends EntityRenderer<ChessPieceEntity, ChessPieceRenderState> {
	/** Maßstab: 16 Modell-Pixel Fußbreite = 0,75 Blöcke. */
	public static final float SCALE = 0.75f;

	private static final int SELECTED_OUTLINE = 0xFF000000 | Highlights.rgb(Highlights.SELECTED);

	private final ModelPart[] models;

	public ChessPieceRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.models = ModelLayers.bakeAll(ctx::bakeLayer);
		this.shadowRadius = 0.35f;
	}

	@Override
	public ChessPieceRenderState createRenderState() {
		return new ChessPieceRenderState();
	}

	@Override
	public void extractRenderState(ChessPieceEntity entity, ChessPieceRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.piece = entity.getPiece();
		state.yaw = entity.getYRot(partialTick);
		// Gewählte Figur hervorheben: das gelbe Feld darunter verdeckt sie ja selbst
		state.selected = false;
		ClientBigBoards.Entry board = ClientBigBoards.nearest(entity.position(), 8);
		if (board != null && board.selected() >= 0) state.selected = board.squareOfPiece(entity.position()) == board.selected();
	}

	@Override
	public void submit(ChessPieceRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.selected) {
			PieceRendering.submit(models, state.piece, SCALE, state.yaw, pose, collector, state.lightCoords, 1.3f, SELECTED_OUTLINE);
		} else {
			PieceRendering.submit(models, state.piece, SCALE, state.yaw, pose, collector, state.lightCoords, 0.6f);
		}
		super.submit(state, pose, collector, camera);
	}
}
