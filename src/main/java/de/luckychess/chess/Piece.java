package de.luckychess.chess;

/**
 * Kodierung der Figuren als kleine Zahl (passt in ein Byte):
 * <ul>
 *   <li>0 = leeres Feld</li>
 *   <li>1..6 = Figurtyp (Bauer, Springer, Läufer, Turm, Dame, König)</li>
 *   <li>+8 = schwarze Figur</li>
 * </ul>
 */
public final class Piece {
	private Piece() {}

	public static final int EMPTY = 0;
	public static final int PAWN = 1;
	public static final int KNIGHT = 2;
	public static final int BISHOP = 3;
	public static final int ROOK = 4;
	public static final int QUEEN = 5;
	public static final int KING = 6;

	/** Bit für schwarze Figuren. */
	public static final int BLACK = 8;

	public static int type(int piece) {
		return piece & 7;
	}

	public static boolean isWhite(int piece) {
		return piece != EMPTY && (piece & BLACK) == 0;
	}

	public static boolean isBlack(int piece) {
		return piece != EMPTY && (piece & BLACK) != 0;
	}

	public static int make(int type, boolean white) {
		return white ? type : type | BLACK;
	}

	/** Üblicher Materialwert eines Figurtyps (König 0). */
	public static int value(int type) {
		return switch (type) {
			case PAWN -> 1;
			case KNIGHT, BISHOP -> 3;
			case ROOK -> 5;
			case QUEEN -> 9;
			default -> 0;
		};
	}

	/** FEN-Buchstabe (Großbuchstabe = Weiß). */
	public static char fenChar(int piece) {
		char c = switch (type(piece)) {
			case PAWN -> 'p';
			case KNIGHT -> 'n';
			case BISHOP -> 'b';
			case ROOK -> 'r';
			case QUEEN -> 'q';
			case KING -> 'k';
			default -> '?';
		};
		return isWhite(piece) ? Character.toUpperCase(c) : c;
	}

	public static int fromFenChar(char c) {
		int t = switch (Character.toLowerCase(c)) {
			case 'p' -> PAWN;
			case 'n' -> KNIGHT;
			case 'b' -> BISHOP;
			case 'r' -> ROOK;
			case 'q' -> QUEEN;
			case 'k' -> KING;
			default -> EMPTY;
		};
		return t == EMPTY ? EMPTY : make(t, Character.isUpperCase(c));
	}
}
