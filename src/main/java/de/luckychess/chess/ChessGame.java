package de.luckychess.chess;

import java.util.UUID;

import net.minecraft.nbt.CompoundTag;

/**
 * Ein Schachspiel mit zwei Teams. Wird vom großen Beton-Brett und vom
 * Mini-Schachbrett gleichermaßen benutzt. Der Server ist die einzige Instanz,
 * die Züge ausführt; Clients bekommen nur Kopien (über {@link #toTag()}).
 */
public final class ChessGame {
	/** Phase des Spiels. */
	public enum Phase {
		/** Es fehlen noch Spieler. */
		WAITING,
		/** Beide Teams besetzt, es wird gespielt. */
		RUNNING,
		/** Spiel vorbei (Matt, Patt, Remis, Aufgabe). */
		ENDED
	}

	private ChessBoard board = ChessBoard.start();
	private Phase phase = Phase.WAITING;
	private UUID white;
	private UUID black;
	private String whiteName = "";
	private String blackName = "";
	private String result = "";
	private int lastFrom = -1;
	private int lastTo = -1;

	// ------------------------------------------------------------------
	// Zugriff
	// ------------------------------------------------------------------

	public ChessBoard board() {
		return board;
	}

	public Phase phase() {
		return phase;
	}

	public UUID white() {
		return white;
	}

	public UUID black() {
		return black;
	}

	public String whiteName() {
		return whiteName;
	}

	public String blackName() {
		return blackName;
	}

	/** Text des Ergebnisses, z. B. "Schachmatt – Weiß gewinnt!". */
	public String result() {
		return result;
	}

	public int lastFrom() {
		return lastFrom;
	}

	public int lastTo() {
		return lastTo;
	}

	public boolean isWhite(UUID id) {
		return id != null && id.equals(white);
	}

	public boolean isBlack(UUID id) {
		return id != null && id.equals(black);
	}

	public boolean isPlayer(UUID id) {
		return isWhite(id) || isBlack(id);
	}

	/** Darf dieser Spieler gerade ziehen? */
	public boolean isTurnOf(UUID id) {
		if (phase != Phase.RUNNING) return false;
		return board.whiteToMove() ? isWhite(id) : isBlack(id);
	}

	/** Darf dieser Spieler Figuren dieser Farbe bewegen (unabhängig vom Zug)? */
	public boolean controls(UUID id, boolean whitePieces) {
		return whitePieces ? isWhite(id) : isBlack(id);
	}

	public static String colorName(boolean white) {
		return white ? "Weiß" : "Schwarz";
	}

	// ------------------------------------------------------------------
	// Teams
	// ------------------------------------------------------------------

	/** Ergebnis eines Beitritts-Versuchs. */
	public enum JoinResult { JOINED, ALREADY, TAKEN, RUNNING }

	/**
	 * Spieler tritt einer Farbe bei. Pro Farbe nur ein Spieler. Ein Spieler darf
	 * beide Farben übernehmen (praktisch zum Ausprobieren alleine).
	 */
	public JoinResult join(boolean asWhite, UUID id, String name) {
		if (phase == Phase.RUNNING) return JoinResult.RUNNING;
		UUID current = asWhite ? white : black;
		if (id.equals(current)) return JoinResult.ALREADY;
		if (current != null) return JoinResult.TAKEN;
		if (asWhite) {
			white = id;
			whiteName = name;
		} else {
			black = id;
			blackName = name;
		}
		if (phase == Phase.WAITING && white != null && black != null) {
			phase = Phase.RUNNING;
		}
		return JoinResult.JOINED;
	}

	/** Spieler verlässt sein Team (nur wenn gerade nicht gespielt wird). */
	public boolean leave(UUID id) {
		if (phase == Phase.RUNNING) return false;
		boolean changed = false;
		if (isWhite(id)) {
			white = null;
			whiteName = "";
			changed = true;
		}
		if (isBlack(id)) {
			black = null;
			blackName = "";
			changed = true;
		}
		return changed;
	}

	/** Aufgeben: der Gegner gewinnt. */
	public boolean resign(UUID id) {
		if (phase != Phase.RUNNING || !isPlayer(id)) return false;
		// Spielt jemand beide Seiten, gibt die Seite auf, die gerade am Zug ist
		boolean whiteResigns = isWhite(id) && isBlack(id) ? board.whiteToMove() : isWhite(id);
		phase = Phase.ENDED;
		result = colorName(whiteResigns) + " gibt auf – " + colorName(!whiteResigns) + " gewinnt!";
		return true;
	}

	/** Neues Spiel mit denselben Teams. */
	public void restart() {
		board = ChessBoard.start();
		result = "";
		lastFrom = -1;
		lastTo = -1;
		phase = white != null && black != null ? Phase.RUNNING : Phase.WAITING;
	}

	// ------------------------------------------------------------------
	// Züge
	// ------------------------------------------------------------------

	/** Ergebnis eines Zugversuchs. */
	public record MoveOutcome(Move move, int capturedSquare, ChessBoard.Status status, String error) {
		public boolean ok() {
			return move != null;
		}

		static MoveOutcome fail(String error) {
			return new MoveOutcome(null, -1, null, error);
		}
	}

	/**
	 * Prüft und führt einen Zug für Spieler {@code id} aus. Das ist die zentrale
	 * Prüfung auf dem Server – alles, was der Client schickt, landet hier.
	 */
	public MoveOutcome tryMove(UUID id, int from, int to, int promotion) {
		if (phase == Phase.WAITING) return MoveOutcome.fail("Das Spiel hat noch nicht begonnen – es fehlen Spieler.");
		if (phase == Phase.ENDED) return MoveOutcome.fail("Das Spiel ist vorbei. Starte es im Menü neu.");
		if (from < 0 || from > 63 || to < 0 || to > 63) return MoveOutcome.fail("Ungültiges Feld.");
		if (!isTurnOf(id)) return MoveOutcome.fail(colorName(board.whiteToMove()) + " ist am Zug.");
		int piece = board.get(from);
		if (piece == Piece.EMPTY || Piece.isWhite(piece) != board.whiteToMove()) {
			return MoveOutcome.fail("Das ist nicht deine Figur.");
		}
		if (promotion != 0 && promotion != Piece.QUEEN && promotion != Piece.ROOK
				&& promotion != Piece.BISHOP && promotion != Piece.KNIGHT) {
			return MoveOutcome.fail("Ungültige Umwandlung.");
		}
		Move move = board.findLegal(from, to, promotion);
		if (move == null) return MoveOutcome.fail("Dieser Zug ist nicht erlaubt.");

		int captured = board.capturedSquare(move);
		board.applyUnchecked(move);
		lastFrom = move.from();
		lastTo = move.to();

		ChessBoard.Status status = board.status();
		boolean moverWhite = !board.whiteToMove();
		switch (status) {
			case CHECKMATE -> {
				phase = Phase.ENDED;
				result = "Schachmatt – " + colorName(moverWhite) + " gewinnt!";
			}
			case STALEMATE -> {
				phase = Phase.ENDED;
				result = "Patt – Unentschieden!";
			}
			case DRAW_FIFTY_MOVES -> {
				phase = Phase.ENDED;
				result = "Remis – 50 Züge ohne Bauernzug oder Schlagen.";
			}
			case DRAW_MATERIAL -> {
				phase = Phase.ENDED;
				result = "Remis – zu wenig Material zum Mattsetzen.";
			}
			default -> {
			}
		}
		return new MoveOutcome(move, captured, status, null);
	}

	/** Kurzer Status-Text für Menüs und Actionbar. */
	public String statusLine() {
		return switch (phase) {
			case WAITING -> "Warte auf Spieler …";
			case ENDED -> result;
			case RUNNING -> colorName(board.whiteToMove()) + " ist am Zug" + (board.inCheck(board.whiteToMove()) ? " – Schach!" : "");
		};
	}

	// ------------------------------------------------------------------
	// Speichern / Laden / Übertragen
	// ------------------------------------------------------------------

	public CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		tag.putString("fen", board.toFen());
		tag.putString("phase", phase.name());
		if (white != null) tag.putString("white", white.toString());
		if (black != null) tag.putString("black", black.toString());
		tag.putString("whiteName", whiteName);
		tag.putString("blackName", blackName);
		tag.putString("result", result);
		tag.putInt("lastFrom", lastFrom);
		tag.putInt("lastTo", lastTo);
		return tag;
	}

	public static ChessGame fromTag(CompoundTag tag) {
		ChessGame g = new ChessGame();
		g.board = ChessBoard.fromFen(tag.getStringOr("fen", ChessBoard.START_FEN));
		try {
			g.phase = Phase.valueOf(tag.getStringOr("phase", "WAITING"));
		} catch (IllegalArgumentException e) {
			g.phase = Phase.WAITING;
		}
		g.white = parseUuid(tag.getStringOr("white", ""));
		g.black = parseUuid(tag.getStringOr("black", ""));
		g.whiteName = tag.getStringOr("whiteName", "");
		g.blackName = tag.getStringOr("blackName", "");
		g.result = tag.getStringOr("result", "");
		g.lastFrom = tag.getIntOr("lastFrom", -1);
		g.lastTo = tag.getIntOr("lastTo", -1);
		return g;
	}

	private static UUID parseUuid(String s) {
		if (s == null || s.isEmpty()) return null;
		try {
			return UUID.fromString(s);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
