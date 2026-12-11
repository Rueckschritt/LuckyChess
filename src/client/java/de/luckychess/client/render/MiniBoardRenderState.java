package de.luckychess.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.Vec3;

/** Daten für ein Bild des Mini-Schachbretts. */
public class MiniBoardRenderState extends BlockEntityRenderState {
	public final int[] pieces = new int[64];
	/** Mittelpunkt jedes Feldes relativ zur Block-Ecke. */
	public Vec3[] centers;
	public float whiteYaw;
	/** Markierung je Feld (siehe {@link Highlights}). */
	public final int[] highlight = new int[64];
}
