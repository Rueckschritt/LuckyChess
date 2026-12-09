package de.luckychess.chess;

/**
 * Ein Zug. Felder sind 0..63 mit {@code index = rank * 8 + file} (a1 = 0, h8 = 63).
 *
 * @param from      Startfeld
 * @param to        Zielfeld
 * @param promotion Figurtyp bei Bauernumwandlung, sonst 0
 * @param flags     Sonderzug-Markierungen (siehe Konstanten)
 */
public record Move(int from, int to, int promotion, int flags) {
	public static final int NORMAL = 0;
	public static final int DOUBLE_PUSH = 1;
	public static final int EN_PASSANT = 2;
	public static final int CASTLE_KING = 4;
	public static final int CASTLE_QUEEN = 8;

	public boolean isCastle() {
		return (flags & (CASTLE_KING | CASTLE_QUEEN)) != 0;
	}

	public boolean isEnPassant() {
		return (flags & EN_PASSANT) != 0;
	}

	public static int file(int sq) {
		return sq & 7;
	}

	public static int rank(int sq) {
		return sq >> 3;
	}

	public static int square(int file, int rank) {
		return rank * 8 + file;
	}

	/** Feldname wie "e4". */
	public static String name(int sq) {
		return "" + (char) ('a' + file(sq)) + (char) ('1' + rank(sq));
	}

	@Override
	public String toString() {
		return name(from) + name(to) + (promotion != 0 ? Character.toLowerCase(Piece.fenChar(promotion)) : "");
	}
}
