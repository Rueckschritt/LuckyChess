package de.luckychess.client.model;

import de.luckychess.LuckyChess;
import de.luckychess.chess.Piece;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

/** Modell-Layer der Figuren (Minecraft-Entity-Modelle) und ihre Registrierung. */
public final class ModelLayers {
	private ModelLayers() {}

	public static final ModelLayerLocation PAWN = layer("pawn");
	public static final ModelLayerLocation KNIGHT = layer("knight");
	public static final ModelLayerLocation BISHOP = layer("bishop");
	public static final ModelLayerLocation ROOK = layer("rook");
	public static final ModelLayerLocation QUEEN = layer("queen");
	public static final ModelLayerLocation KING = layer("king");
	/** Flache Platte für Feld-Markierungen auf dem Mini-Brett. */
	public static final ModelLayerLocation TILE = layer("tile");
	/** Rahmen am Feldrand (für die leuchtenden Feld-Markierungen). */
	public static final ModelLayerLocation FRAME = layer("frame");

	/** Einfarbige Textur der Figuren; die Farbe (Weiß/Schwarz) kommt per Tönung dazu. */
	public static final Identifier PIECE_TEXTURE = LuckyChess.id("textures/entity/chess_piece.png");

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(LuckyChess.id(name), "main");
	}

	public static void register() {
		ModelLayerRegistry.registerModelLayer(PAWN, PieceModels::pawn);
		ModelLayerRegistry.registerModelLayer(KNIGHT, PieceModels::knight);
		ModelLayerRegistry.registerModelLayer(BISHOP, PieceModels::bishop);
		ModelLayerRegistry.registerModelLayer(ROOK, PieceModels::rook);
		ModelLayerRegistry.registerModelLayer(QUEEN, PieceModels::queen);
		ModelLayerRegistry.registerModelLayer(KING, PieceModels::king);
		ModelLayerRegistry.registerModelLayer(TILE, ModelLayers::tile);
		ModelLayerRegistry.registerModelLayer(FRAME, ModelLayers::frame);
	}

	private static LayerDefinition tile() {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("tile", CubeListBuilder.create().texOffs(0, 0).addBox(-8f, 0f, -8f, 16f, 1f, 16f), PartPose.ZERO);
		return LayerDefinition.create(mesh, PieceModels.TEX_SIZE, PieceModels.TEX_SIZE);
	}

	private static LayerDefinition frame() {
		MeshDefinition mesh = new MeshDefinition();
		float w = 1.5f; // Rahmenbreite in Pixeln (bei 16 Pixeln pro Feld)
		mesh.getRoot().addOrReplaceChild("frame", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-8f, 0f, -8f, 16f, 1f, w)
				.addBox(-8f, 0f, 8f - w, 16f, 1f, w)
				.addBox(-8f, 0f, -8f + w, w, 1f, 16f - 2 * w)
				.addBox(8f - w, 0f, -8f + w, w, 1f, 16f - 2 * w), PartPose.ZERO);
		return LayerDefinition.create(mesh, PieceModels.TEX_SIZE, PieceModels.TEX_SIZE);
	}

	/** Alle gebackenen Figurenmodelle, Index = Figurtyp (1..6). */
	public static ModelPart[] bakeAll(Function<ModelLayerLocation, ModelPart> baker) {
		ModelPart[] parts = new ModelPart[7];
		parts[Piece.PAWN] = baker.apply(PAWN);
		parts[Piece.KNIGHT] = baker.apply(KNIGHT);
		parts[Piece.BISHOP] = baker.apply(BISHOP);
		parts[Piece.ROOK] = baker.apply(ROOK);
		parts[Piece.QUEEN] = baker.apply(QUEEN);
		parts[Piece.KING] = baker.apply(KING);
		return parts;
	}
}
