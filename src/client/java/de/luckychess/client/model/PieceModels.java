package de.luckychess.client.model;

import java.util.EnumSet;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;

/**
 * AUTOMATISCH ERZEUGT von tools/convert_models.py – nicht von Hand ändern!
 * <p>
 * Entity-Modelle der Schachfiguren, umgewandelt aus den Blockbench-Dateien.
 * Einheiten sind Pixel (1/16 Block), Y zeigt nach oben, die Figur steht mittig
 * auf (0, 0, 0) und "schaut" nach +Z (Süden). Verdeckte Flächen sind weggelassen.
 */
public final class PieceModels {
	private PieceModels() {}

	/** Texturgröße: alle Boxen benutzen dieselbe einfarbige Textur. */
	public static final int TEX_SIZE = 64;

	/** Höhe der Figur "pawn" in Pixeln. */
	public static final int HEIGHT_PAWN = 25;

	/** Höhe der Figur "rook" in Pixeln. */
	public static final int HEIGHT_ROOK = 27;

	/** Höhe der Figur "bishop" in Pixeln. */
	public static final int HEIGHT_BISHOP = 34;

	/** Höhe der Figur "knight" in Pixeln. */
	public static final int HEIGHT_KNIGHT = 29;

	/** Höhe der Figur "queen" in Pixeln. */
	public static final int HEIGHT_QUEEN = 33;

	/** Höhe der Figur "king" in Pixeln. */
	public static final int HEIGHT_KING = 41;

	/** pawn: 52 Boxen. */
	public static LayerDefinition pawn() {
		CubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);
		b.addBox(-3f, 0f, -7f, 6f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 0f, -6f, 2f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 0f, -6f, 2f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 0f, -5f, 1f, 2f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 0f, -5f, 1f, 2f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 0f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 0f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 2f, -6f, 6f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 2f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 2f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 2f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 2f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 2f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 2f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 3f, -5f, 6f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 3f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 3f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 3f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 3f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 4f, -4f, 6f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 4f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 4f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 6f, -3f, 6f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-2f, 7f, -2f, 4f, 18f, 4f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-2f, 11f, -3f, 4f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 11f, -2f, 1f, 3f, 4f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(2f, 11f, -2f, 1f, 3f, 4f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-2f, 11f, 2f, 4f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 12f, -4f, 6f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 12f, -3f, 2f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(2f, 12f, -3f, 2f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 12f, -2f, 1f, 1f, 5f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 12f, -2f, 1f, 1f, 5f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 12f, 2f, 1f, 1f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(2f, 12f, 2f, 1f, 1f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-2f, 12f, 3f, 4f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-3f, 16f, -3f, 6f, 9f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 16f, -2f, 1f, 9f, 5f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(2f, 16f, -2f, 1f, 9f, 5f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-2f, 16f, 2f, 4f, 9f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 17f, -4f, 8f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 17f, -3f, 1f, 7f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 17f, -3f, 1f, 7f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 17f, 3f, 6f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 18f, -5f, 8f, 5f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 18f, -4f, 1f, 5f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 18f, -4f, 1f, 5f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 18f, 4f, 8f, 5f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 19f, -5f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(4f, 19f, -5f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-5f, 19f, 4f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 19f, 4f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("piece", b, PartPose.ZERO);
		return LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);
	}

	/** rook: 63 Boxen. */
	public static LayerDefinition rook() {
		CubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);
		b.addBox(-4f, 0f, -8f, 8f, 2f, 16f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-8f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(7f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 2f, -7f, 8f, 3f, 14f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 5f, -6f, 6f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 6f, -5f, 6f, 3f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 6f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 6f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 6f, -3f, 1f, 3f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 6f, -3f, 1f, 3f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 9f, -4f, 6f, 15f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 9f, -3f, 1f, 15f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 9f, -3f, 1f, 15f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 16f, -6f, 10f, 3f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 16f, -5f, 1f, 3f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 16f, -5f, 1f, 3f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 16f, -4f, 2f, 8f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.WEST));
		b.addBox(3f, 16f, -4f, 2f, 8f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.EAST));
		b.addBox(-5f, 16f, -3f, 1f, 3f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 16f, -3f, 1f, 3f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 16f, 3f, 1f, 3f, 3f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(3f, 16f, 3f, 1f, 3f, 3f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-3f, 16f, 4f, 6f, 3f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-6f, 17f, -6f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(5f, 17f, -6f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 17f, 5f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 17f, 5f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 19f, -5f, 10f, 5f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 19f, -3f, 1f, 5f, 8f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 19f, -3f, 1f, 5f, 8f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 19f, 3f, 1f, 5f, 2f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(3f, 19f, 3f, 1f, 5f, 2f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(-3f, 19f, 4f, 6f, 5f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(-6f, 20f, -6f, 12f, 4f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 20f, -5f, 1f, 4f, 11f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 20f, -5f, 1f, 4f, 11f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 20f, 5f, 10f, 4f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-6f, 24f, -6f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 24f, -6f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(1f, 24f, -6f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(4f, 24f, -6f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 24f, -3f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(4f, 24f, -3f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 24f, 1f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(4f, 24f, 1f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 24f, 4f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 24f, 4f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(1f, 24f, 4f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(4f, 24f, 4f, 2f, 3f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("piece", b, PartPose.ZERO);
		return LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);
	}

	/** bishop: 93 Boxen. */
	public static LayerDefinition bishop() {
		CubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);
		b.addBox(-4f, 0f, -8f, 8f, 2f, 16f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-8f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(7f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 2f, -7f, 8f, 3f, 14f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 5f, -6f, 6f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 6f, -5f, 6f, 2f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 6f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 6f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 6f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 6f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 8f, -3f, 6f, 14f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 11f, -4f, 8f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 11f, -3f, 1f, 2f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 11f, -3f, 1f, 2f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 11f, 3f, 6f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 14f, -4f, 8f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 14f, -3f, 1f, 2f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 14f, -3f, 1f, 2f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 14f, 3f, 6f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 18f, -4f, 8f, 4f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 18f, -3f, 1f, 13f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 18f, -3f, 1f, 5f, 7f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 18f, 3f, 6f, 4f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-5f, 19f, -5f, 10f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 19f, -4f, 1f, 11f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 19f, -4f, 1f, 5f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 19f, 4f, 8f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-6f, 20f, -6f, 12f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 20f, -5f, 1f, 9f, 11f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 20f, -5f, 1f, 5f, 11f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 20f, 5f, 10f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-7f, 21f, -7f, 14f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-7f, 21f, -6f, 1f, 5f, 13f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 21f, -6f, 1f, 4f, 13f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 21f, 6f, 12f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-7f, 22f, -7f, 8f, 4f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(4f, 22f, -7f, 3f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 22f, -6f, 7f, 7f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(3f, 22f, -6f, 3f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(-5f, 22f, -5f, 6f, 8f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(3f, 22f, -5f, 2f, 1f, 1f, EnumSet.of(Direction.UP, Direction.WEST));
		b.addBox(-4f, 22f, -4f, 5f, 9f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(3f, 22f, -4f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.WEST));
		b.addBox(-3f, 22f, -3f, 4f, 4f, 10f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 22f, 4f, 1f, 4f, 3f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(3f, 22f, 4f, 1f, 1f, 2f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(-5f, 22f, 5f, 1f, 4f, 2f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(4f, 22f, 5f, 1f, 1f, 2f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(-6f, 22f, 6f, 1f, 4f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(5f, 22f, 6f, 1f, 2f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 23f, -7f, 2f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(1f, 23f, -6f, 1f, 6f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(4f, 23f, -6f, 2f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(4f, 23f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.WEST));
		b.addBox(4f, 23f, 5f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(1f, 24f, -7f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(6f, 24f, -7f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(5f, 24f, -6f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(2f, 24f, -5f, 1f, 5f, 11f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(1f, 24f, 6f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(2f, 25f, -7f, 1f, 1f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(6f, 25f, -6f, 1f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(3f, 25f, -5f, 1f, 5f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(2f, 25f, 6f, 1f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(2f, 26f, -6f, 3f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(4f, 26f, -5f, 1f, 4f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 26f, -3f, 4f, 3f, 9f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 26f, 4f, 1f, 3f, 2f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(-5f, 26f, 5f, 1f, 3f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(3f, 26f, 5f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(5f, 27f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(4f, 27f, 5f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(1f, 29f, -5f, 2f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH));
		b.addBox(-3f, 29f, -3f, 4f, 1f, 8f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 29f, 4f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(1f, 30f, -4f, 3f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 30f, -3f, 4f, 1f, 7f, EnumSet.of(Direction.UP, Direction.SOUTH));
		b.addBox(-2f, 31f, -2f, 4f, 2f, 4f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-1f, 33f, -1f, 2f, 1f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("piece", b, PartPose.ZERO);
		return LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);
	}

	/** knight: 88 Boxen. */
	public static LayerDefinition knight() {
		CubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);
		b.addBox(-4f, 0f, -8f, 8f, 2f, 16f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-8f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(7f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 2f, -7f, 8f, 3f, 14f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 5f, -6f, 6f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 6f, -5f, 6f, 11f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 6f, -4f, 1f, 11f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 6f, -4f, 1f, 11f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 6f, -3f, 1f, 9f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 6f, -3f, 1f, 9f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 9f, -6f, 6f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 9f, -5f, 2f, 6f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 9f, -5f, 2f, 6f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-5f, 9f, -4f, 1f, 6f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.WEST));
		b.addBox(4f, 9f, -4f, 1f, 6f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.EAST));
		b.addBox(-6f, 9f, -3f, 1f, 3f, 6f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 9f, -3f, 1f, 3f, 6f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 9f, 3f, 1f, 6f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 9f, 3f, 1f, 6f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 9f, 4f, 1f, 19f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 9f, 4f, 1f, 19f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 9f, 5f, 6f, 19f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 10f, -6f, 1f, 5f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 10f, -6f, 1f, 5f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 10f, -4f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(5f, 10f, -4f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 10f, 3f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 10f, 3f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 10f, 5f, 1f, 18f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 10f, 5f, 1f, 18f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 10f, 6f, 6f, 15f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 11f, -6f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(4f, 11f, -6f, 1f, 3f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 11f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(5f, 11f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 11f, 4f, 1f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 11f, 4f, 1f, 1f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 11f, 5f, 1f, 4f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 11f, 5f, 1f, 4f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 11f, 6f, 1f, 14f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 11f, 6f, 1f, 14f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 12f, 6f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 12f, 6f, 1f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 12f, 7f, 6f, 9f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 15f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 15f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-3f, 17f, -4f, 6f, 1f, 9f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 17f, -3f, 1f, 1f, 7f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 17f, -3f, 1f, 1f, 7f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-2f, 18f, -4f, 4f, 1f, 9f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 18f, -3f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(2f, 18f, -3f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 18f, -2f, 1f, 10f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 18f, -2f, 1f, 10f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-2f, 19f, -3f, 4f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 19f, -2f, 1f, 10f, 7f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(2f, 19f, -2f, 1f, 10f, 7f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-2f, 20f, -2f, 4f, 9f, 7f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH));
		b.addBox(-5f, 21f, -4f, 10f, 5f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 21f, -2f, 1f, 4f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 21f, -2f, 1f, 4f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-2f, 21f, 7f, 4f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 22f, -6f, 10f, 3f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 23f, -7f, 8f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 25f, -6f, 8f, 1f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 25f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(4f, 25f, -5f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-5f, 25f, -2f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 25f, -2f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 26f, -6f, 6f, 1f, 4f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 26f, -5f, 1f, 1f, 3f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 26f, -5f, 1f, 1f, 3f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 27f, -4f, 8f, 1f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 28f, -3f, 6f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("piece", b, PartPose.ZERO);
		return LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);
	}

	/** queen: 61 Boxen. */
	public static LayerDefinition queen() {
		CubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);
		b.addBox(-4f, 0f, -8f, 8f, 2f, 16f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-8f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(7f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 2f, -7f, 8f, 3f, 14f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 5f, -6f, 6f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 6f, -5f, 6f, 2f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 6f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 6f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 6f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 6f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 8f, -4f, 6f, 22f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 8f, -3f, 1f, 22f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 8f, -3f, 1f, 22f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 12f, -5f, 10f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 12f, -4f, 2f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.WEST));
		b.addBox(3f, 12f, -4f, 2f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.EAST));
		b.addBox(-5f, 12f, -3f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 12f, -3f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 12f, 3f, 1f, 2f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(3f, 12f, 3f, 1f, 2f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-3f, 12f, 4f, 6f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 14f, -4f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 14f, -4f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 14f, 3f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 14f, 3f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 18f, -4f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 18f, -4f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 18f, 3f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 18f, 3f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 19f, -5f, 10f, 10f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 19f, -4f, 1f, 10f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 19f, -4f, 1f, 10f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 19f, 4f, 8f, 10f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-5f, 20f, -6f, 10f, 8f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 20f, -5f, 1f, 8f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 20f, -5f, 1f, 8f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 20f, 5f, 10f, 8f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 21f, -6f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(5f, 21f, -6f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 21f, 5f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 21f, 5f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 25f, -7f, 14f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-7f, 25f, -6f, 1f, 2f, 13f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 25f, -6f, 1f, 2f, 13f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 25f, 6f, 12f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-2f, 30f, -2f, 4f, 2f, 4f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-1f, 32f, -1f, 2f, 1f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("piece", b, PartPose.ZERO);
		return LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);
	}

	/** king: 63 Boxen. */
	public static LayerDefinition king() {
		CubeListBuilder b = CubeListBuilder.create().texOffs(0, 0);
		b.addBox(-4f, 0f, -8f, 8f, 2f, 16f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 0f, -7f, 2f, 2f, 14f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 0f, -6f, 1f, 2f, 12f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-8f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(7f, 0f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 2f, -7f, 8f, 3f, 14f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 2f, -6f, 2f, 3f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 2f, -4f, 1f, 3f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 5f, -6f, 6f, 1f, 12f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 5f, -5f, 1f, 1f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 5f, -4f, 1f, 1f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 5f, -3f, 1f, 1f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 6f, -5f, 6f, 2f, 10f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 6f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 6f, -4f, 1f, 2f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 6f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 6f, -3f, 1f, 2f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-3f, 8f, -4f, 6f, 24f, 8f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-4f, 8f, -3f, 1f, 24f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 8f, -3f, 1f, 24f, 6f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 14f, -5f, 10f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 14f, -4f, 2f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.WEST));
		b.addBox(3f, 14f, -4f, 2f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.EAST));
		b.addBox(-5f, 14f, -3f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 14f, -3f, 1f, 2f, 8f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 14f, 3f, 1f, 2f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(3f, 14f, 3f, 1f, 2f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-3f, 14f, 4f, 6f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-4f, 16f, -4f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 16f, -4f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 16f, 3f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 16f, 3f, 1f, 1f, 1f, EnumSet.of(Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 20f, -4f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(3f, 20f, -4f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-4f, 20f, 3f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(3f, 20f, 3f, 1f, 12f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 21f, -5f, 10f, 10f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-5f, 21f, -4f, 1f, 10f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(4f, 21f, -4f, 1f, 10f, 9f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-4f, 21f, 4f, 8f, 10f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-5f, 22f, -6f, 10f, 8f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 22f, -5f, 1f, 8f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 22f, -5f, 1f, 8f, 10f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		b.addBox(-5f, 22f, 5f, 10f, 8f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-6f, 23f, -6f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST));
		b.addBox(5f, 23f, -6f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST));
		b.addBox(-6f, 23f, 5f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(5f, 23f, 5f, 1f, 7f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-7f, 27f, -7f, 14f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST));
		b.addBox(-7f, 27f, -6f, 1f, 2f, 13f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST));
		b.addBox(6f, 27f, -6f, 1f, 2f, 13f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST));
		b.addBox(-6f, 27f, 6f, 12f, 2f, 1f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.SOUTH));
		b.addBox(-2f, 32f, -2f, 4f, 1f, 4f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-1f, 33f, -1f, 2f, 8f, 2f, EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
		b.addBox(-3f, 37f, -1f, 2f, 2f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST));
		b.addBox(1f, 37f, -1f, 2f, 2f, 2f, EnumSet.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST));
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("piece", b, PartPose.ZERO);
		return LayerDefinition.create(mesh, TEX_SIZE, TEX_SIZE);
	}

}
