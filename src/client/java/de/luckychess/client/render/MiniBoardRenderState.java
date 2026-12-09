package de.luckychess.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.Vec3;

/** Daten für ein Bild des Mini-Schachbretts. */
public class MiniBoardRenderState extends BlockEntityRenderState {
	public final int[] pieces = new int[64];
	/** Mittelpunkt jedes Feldes relativ zur Block-Ecke. */
	public final Vec3[] centers = new Vec3[64];
	public float whiteYaw;
	/** Farbige Markierung je Feld (ARGB, 0 = keine). */
	public final int[] highlight = new int[64];
}
