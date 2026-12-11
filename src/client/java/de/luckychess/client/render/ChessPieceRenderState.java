package de.luckychess.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Daten, die der Renderer pro Bild von der Figur braucht. */
public class ChessPieceRenderState extends EntityRenderState {
	public int piece;
	public float yaw;
	/** Diese Figur ist vom eigenen Spieler ausgewählt -> gelbe Umrandung. */
	public boolean selected;
}
