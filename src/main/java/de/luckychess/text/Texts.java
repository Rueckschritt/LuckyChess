package de.luckychess.text;

import de.luckychess.chess.Piece;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Alle Texte der Mod laufen über Übersetzungsschlüssel ({@code luckychess.*}).
 * Der Server schickt nur Schlüssel + Argumente, jeder Client übersetzt sie in
 * seine eingestellte Spielsprache (assets/luckychess/lang/*.json).
 */
public final class Texts {
	private Texts() {
	}

	/** Übersetzbarer Text {@code luckychess.<key>}. */
	public static MutableComponent t(String key, Object... args) {
		return Component.translatable("luckychess." + key, args);
	}

	/** "Weiß" / "Schwarz" bzw. "White" / "Black". */
	public static MutableComponent color(boolean white) {
		return t(white ? "color.white" : "color.black");
	}

	/** Name eines Figurtyps, z. B. "Springer" / "Knight". */
	public static MutableComponent piece(int type) {
		return t("piece." + switch (type) {
			case Piece.PAWN -> "pawn";
			case Piece.KNIGHT -> "knight";
			case Piece.BISHOP -> "bishop";
			case Piece.ROOK -> "rook";
			case Piece.QUEEN -> "queen";
			case Piece.KING -> "king";
			default -> "unknown";
		});
	}

	/** Spielername oder "(frei)" / "(open)". */
	public static Component playerOrFree(boolean taken, String name) {
		return taken ? Component.literal(name) : t("menu.free");
	}
}
