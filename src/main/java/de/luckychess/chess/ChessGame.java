package de.luckychess.chess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import de.luckychess.text.Texts;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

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
	/** Art des Ergebnisses (checkmate, stalemate, fifty, material, resign) – leer, solange gespielt wird. */
	private String result = "";
	/** Bei Matt/Aufgabe: hat Weiß gewonnen? */
	private boolean winnerWhite;
	private int lastFrom = -1;
	/** Bisherige Züge in Kurznotation (e4, Nf3, …). */
	private final List<String> moves = new ArrayList<>();
	/** Geschlagene Figuren als FEN-Buchstaben in Reihenfolge (Großbuchstabe = weiße Figur). */
	private final StringBuilder captured = new StringBuilder();
	/** Offenes Remis-Angebot: 0 = keins, 1 = von Weiß, 2 = von Schwarz. */
	private int drawOffer;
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

	/** Übersetzbarer Ergebnistext, z. B. "Schachmatt – Weiß gewinnt!". */
	public Component result() {
		return switch (result) {
			case "checkmate" -> Texts.t("result.checkmate", Texts.color(winnerWhite));
			case "agreed" -> Texts.t("result.agreed");
			case "resign" -> Texts.t("result.resign", Texts.color(!winnerWhite), Texts.color(winnerWhite));
			case "stalemate" -> Texts.t("result.stalemate");
			case "fifty" -> Texts.t("result.fifty");
			case "material" -> Texts.t("result.material");
			default -> Texts.t("result.over");
		};
	}

	/** Zugliste in Kurznotation (nur lesen). */
	public List<String> moves() {
		return Collections.unmodifiableList(moves);
	}

	/** Geschlagene Figuren (Figur-Codes wie in {@link Piece}), in der Reihenfolge des Schlagens. */
	public List<Integer> capturedPieces() {
		List<Integer> out = new ArrayList<>(captured.length());
		for (int i = 0; i < captured.length(); i++) out.add(Piece.fromFenChar(captured.charAt(i)));
		return out;
	}

	/** 0 = kein Remis-Angebot, 1 = Weiß bietet an, 2 = Schwarz bietet an. */
	public int drawOffer() {
		return drawOffer;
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

	public static Component colorName(boolean white) {
		return Texts.color(white);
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
		result = "resign";
		winnerWhite = !whiteResigns;
		return true;
	}

	/** Ergebnis eines Remis-Angebots. */
	public enum DrawResult { OFFERED, ACCEPTED, ALREADY, INVALID }

	/**
	 * Spieler bietet Remis an bzw. nimmt das Angebot des Gegners an. Spielt jemand
	 * beide Farben, endet das Spiel sofort mit Remis.
	 */
	public DrawResult offerDraw(UUID id) {
		if (phase != Phase.RUNNING || !isPlayer(id)) return DrawResult.INVALID;
		int side;
		if (isWhite(id) && isBlack(id)) {
			side = 0;
		} else {
			side = isWhite(id) ? 1 : 2;
		}
		if (side == 0 || (drawOffer != 0 && drawOffer != side)) {
			phase = Phase.ENDED;
			result = "agreed";
			drawOffer = 0;
			return DrawResult.ACCEPTED;
		}
		if (drawOffer == side) return DrawResult.ALREADY;
		drawOffer = side;
		return DrawResult.OFFERED;
	}

	/** Neues Spiel mit denselben Teams. */
	public void restart() {
		board = ChessBoard.start();
		result = "";
		moves.clear();
		captured.setLength(0);
		drawOffer = 0;
		lastFrom = -1;
		lastTo = -1;
		phase = white != null && black != null ? Phase.RUNNING : Phase.WAITING;
	}

	// ------------------------------------------------------------------
	// Züge
	// ------------------------------------------------------------------

	/** Ergebnis eines Zugversuchs. */
	public record MoveOutcome(Move move, int capturedSquare, ChessBoard.Status status, Component error) {
		public boolean ok() {
			return move != null;
		}

		static MoveOutcome fail(Component error) {
			return new MoveOutcome(null, -1, null, error);
		}
	}

	/**
	 * Prüft und führt einen Zug für Spieler {@code id} aus. Das ist die zentrale
	 * Prüfung auf dem Server – alles, was der Client schickt, landet hier.
	 */
	public MoveOutcome tryMove(UUID id, int from, int to, int promotion) {
		if (phase == Phase.WAITING) return MoveOutcome.fail(Texts.t("error.not_started"));
		if (phase == Phase.ENDED) return MoveOutcome.fail(Texts.t("error.game_over"));
		if (from < 0 || from > 63 || to < 0 || to > 63) return MoveOutcome.fail(Texts.t("error.invalid_square"));
		if (!isTurnOf(id)) return MoveOutcome.fail(Texts.t("error.not_your_turn", colorName(board.whiteToMove())));
		int piece = board.get(from);
		if (piece == Piece.EMPTY || Piece.isWhite(piece) != board.whiteToMove()) {
			return MoveOutcome.fail(Texts.t("error.not_your_piece"));
		}
		if (promotion != 0 && promotion != Piece.QUEEN && promotion != Piece.ROOK
				&& promotion != Piece.BISHOP && promotion != Piece.KNIGHT) {
			return MoveOutcome.fail(Texts.t("error.invalid_promotion"));
		}
		Move move = board.findLegal(from, to, promotion);
		if (move == null) return MoveOutcome.fail(Texts.t("error.illegal_move"));

		int captured = board.capturedSquare(move);
		String san = board.toSan(move);
		int victim = captured >= 0 ? board.get(captured) : Piece.EMPTY;
		board.applyUnchecked(move);
		moves.add(san);
		if (victim != Piece.EMPTY) this.captured.append(Piece.fenChar(victim));
		drawOffer = 0; // ein Zug lehnt ein offenes Angebot ab
		lastFrom = move.from();
		lastTo = move.to();

		ChessBoard.Status status = board.status();
		boolean moverWhite = !board.whiteToMove();
		switch (status) {
			case CHECKMATE -> {
				phase = Phase.ENDED;
				result = "checkmate";
				winnerWhite = moverWhite;
			}
			case STALEMATE -> {
				phase = Phase.ENDED;
				result = "stalemate";
			}
			case DRAW_FIFTY_MOVES -> {
				phase = Phase.ENDED;
				result = "fifty";
			}
			case DRAW_MATERIAL -> {
				phase = Phase.ENDED;
				result = "material";
			}
			default -> {
			}
		}
		return new MoveOutcome(move, captured, status, null);
	}

	/** Kurzer Status-Text für Menüs und Actionbar. */
	public Component statusLine() {
		return switch (phase) {
			case WAITING -> Texts.t("status.waiting");
			case ENDED -> result();
			case RUNNING -> Texts.t(board.inCheck(board.whiteToMove()) ? "status.turn_check" : "status.turn", colorName(board.whiteToMove()));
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
		tag.putString("resultKind", result);
		tag.putBoolean("winnerWhite", winnerWhite);
		tag.putInt("lastFrom", lastFrom);
		tag.putInt("lastTo", lastTo);
		tag.putString("moves", String.join(" ", moves));
		tag.putString("captured", captured.toString());
		tag.putInt("drawOffer", drawOffer);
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
		g.result = tag.getStringOr("resultKind", "");
		g.winnerWhite = tag.getBooleanOr("winnerWhite", false);
		g.lastFrom = tag.getIntOr("lastFrom", -1);
		g.lastTo = tag.getIntOr("lastTo", -1);
		String mv = tag.getStringOr("moves", "");
		if (!mv.isBlank()) Collections.addAll(g.moves, mv.trim().split(" "));
		g.captured.append(tag.getStringOr("captured", ""));
		g.drawOffer = tag.getIntOr("drawOffer", 0);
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
