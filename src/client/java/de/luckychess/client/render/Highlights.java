package de.luckychess.client.render;

import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.chess.Piece;

/**
 * Welche Felder wie markiert werden – gemeinsam für großes Brett, Mini-Brett (3D)
 * und 2D-Ansicht, damit alle gleich aussehen.
 */
public final class Highlights {
	private Highlights() {}

	public static final int NONE = 0;
	public static final int LAST = 1;
	public static final int HOVER = 2;
	public static final int CHECK = 3;
	public static final int MOVE = 4;
	public static final int CAPTURE = 5;
	public static final int SELECTED = 6;

	/** Grundfarben (RGB) je Art. */
	public static int rgb(int kind) {
		return switch (kind) {
			case LAST -> 0x3D8BFF;     // blau
			case HOVER -> 0xFFFFFF;    // weiß
			case CHECK -> 0xFF2020;    // kräftig rot
			case MOVE -> 0x3DDC5A;     // grün
			case CAPTURE -> 0xFF4A2E;  // rot-orange
			case SELECTED -> 0xFFD633; // gelb
			default -> 0;
		};
	}

	/**
	 * Markierungen für einen Spielstand.
	 *
	 * @param selected gewählte eigene Figur oder -1
	 * @param hovered  Feld unter der Maus oder -1
	 */
	public static int[] compute(ChessGame game, int selected, int hovered, int[] out) {
		java.util.Arrays.fill(out, NONE);
		ChessBoard board = game.board();
		if (game.lastFrom() >= 0) out[game.lastFrom()] = LAST;
		if (game.lastTo() >= 0) out[game.lastTo()] = LAST;
		if (hovered >= 0) out[hovered] = HOVER;
		if (game.phase() == ChessGame.Phase.RUNNING && board.inCheck(board.whiteToMove())) {
			int k = board.kingSquare(board.whiteToMove());
			if (k >= 0) out[k] = CHECK;
		}
		if (selected >= 0 && game.phase() == ChessGame.Phase.RUNNING) {
			int p = board.get(selected);
			if (p != Piece.EMPTY && Piece.isWhite(p) == board.whiteToMove()) {
				out[selected] = SELECTED;
				for (Move m : board.legalMovesFrom(selected)) {
					boolean capture = board.get(m.to()) != Piece.EMPTY || m.isEnPassant();
					out[m.to()] = capture ? CAPTURE : MOVE;
				}
			}
		}
		return out;
	}
}
