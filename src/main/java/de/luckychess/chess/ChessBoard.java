package de.luckychess.chess;

import java.util.ArrayList;
import java.util.List;

/**
 * Reine Schachstellung inklusive aller Regeln – ohne jeden Minecraft-Code,
 * damit Server und Client dieselbe Logik benutzen.
 * <p>
 * Unterstützt: alle Figurenzüge, Schlagen, Schach, Schachmatt, Patt, Rochade
 * (kurz/lang, nicht aus/durch/in Schach), En passant, Bauernumwandlung,
 * 50-Züge-Regel und Remis durch ungenügendes Material.
 */
public final class ChessBoard {
	public static final String START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

	// Rochaderechte als Bits
	public static final int WHITE_KING_SIDE = 1;
	public static final int WHITE_QUEEN_SIDE = 2;
	public static final int BLACK_KING_SIDE = 4;
	public static final int BLACK_QUEEN_SIDE = 8;

	private static final int[][] KNIGHT_DF = {{-1, -2}, {1, -2}, {-2, -1}, {2, -1}, {-2, 1}, {2, 1}, {-1, 2}, {1, 2}};
	private static final int[][] KING_DF = {{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}};
	private static final int[][] ROOK_DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
	private static final int[][] BISHOP_DIRS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

	/** Ergebnis/Zustand der Stellung aus Sicht der Regeln. */
	public enum Status {
		ONGOING, CHECK, CHECKMATE, STALEMATE, DRAW_FIFTY_MOVES, DRAW_MATERIAL
	}

	private final int[] squares = new int[64];
	private boolean whiteToMove = true;
	private int castling = 15;
	private int enPassant = -1;
	private int halfmoveClock = 0;
	private int fullmoveNumber = 1;

	public static ChessBoard start() {
		return fromFen(START_FEN);
	}

	public ChessBoard copy() {
		ChessBoard b = new ChessBoard();
		System.arraycopy(squares, 0, b.squares, 0, 64);
		b.whiteToMove = whiteToMove;
		b.castling = castling;
		b.enPassant = enPassant;
		b.halfmoveClock = halfmoveClock;
		b.fullmoveNumber = fullmoveNumber;
		return b;
	}

	// ------------------------------------------------------------------
	// Zugriff
	// ------------------------------------------------------------------

	public int get(int sq) {
		return squares[sq];
	}

	public boolean whiteToMove() {
		return whiteToMove;
	}

	public int enPassantSquare() {
		return enPassant;
	}

	public int castlingRights() {
		return castling;
	}

	/** Halbzüge seit dem letzten Bauernzug oder Schlagen (50-Züge-Regel). */
	public int halfmoveClock() {
		return halfmoveClock;
	}

	/** Stellung ohne Zugzähler – gleiche Schlüssel = gleiche Stellung (für Wiederholungen). */
	public String positionKey() {
		String fen = toFen();
		int cut = fen.lastIndexOf(' ', fen.lastIndexOf(' ') - 1);
		return fen.substring(0, cut);
	}

	/** Feld des Königs der angegebenen Farbe (oder -1). */
	public int kingSquare(boolean white) {
		int king = Piece.make(Piece.KING, white);
		for (int i = 0; i < 64; i++) {
			if (squares[i] == king) return i;
		}
		return -1;
	}

	// ------------------------------------------------------------------
	// Angriffe
	// ------------------------------------------------------------------

	private static boolean onBoard(int f, int r) {
		return f >= 0 && f < 8 && r >= 0 && r < 8;
	}

	/** Wird Feld {@code sq} von einer Figur der Farbe {@code byWhite} angegriffen? */
	public boolean isAttacked(int sq, boolean byWhite) {
		int f = Move.file(sq), r = Move.rank(sq);

		// Bauern: ein weißer Bauer greift schräg nach oben an, also steht er eine Reihe tiefer
		int pawnRank = byWhite ? r - 1 : r + 1;
		for (int df = -1; df <= 1; df += 2) {
			if (onBoard(f + df, pawnRank) && squares[Move.square(f + df, pawnRank)] == Piece.make(Piece.PAWN, byWhite)) return true;
		}
		for (int[] d : KNIGHT_DF) {
			if (onBoard(f + d[0], r + d[1]) && squares[Move.square(f + d[0], r + d[1])] == Piece.make(Piece.KNIGHT, byWhite)) return true;
		}
		for (int[] d : KING_DF) {
			if (onBoard(f + d[0], r + d[1]) && squares[Move.square(f + d[0], r + d[1])] == Piece.make(Piece.KING, byWhite)) return true;
		}
		if (slidingAttack(f, r, ROOK_DIRS, byWhite, Piece.ROOK)) return true;
		return slidingAttack(f, r, BISHOP_DIRS, byWhite, Piece.BISHOP);
	}

	private boolean slidingAttack(int f, int r, int[][] dirs, boolean byWhite, int slider) {
		int queen = Piece.make(Piece.QUEEN, byWhite);
		int piece = Piece.make(slider, byWhite);
		for (int[] d : dirs) {
			int cf = f + d[0], cr = r + d[1];
			while (onBoard(cf, cr)) {
				int p = squares[Move.square(cf, cr)];
				if (p != Piece.EMPTY) {
					if (p == piece || p == queen) return true;
					break;
				}
				cf += d[0];
				cr += d[1];
			}
		}
		return false;
	}

	public boolean inCheck(boolean white) {
		int k = kingSquare(white);
		return k >= 0 && isAttacked(k, !white);
	}

	// ------------------------------------------------------------------
	// Zuggenerierung
	// ------------------------------------------------------------------

	/** Alle legalen Züge der Seite, die am Zug ist. */
	public List<Move> legalMoves() {
		List<Move> pseudo = new ArrayList<>(64);
		generatePseudoLegal(pseudo);
		List<Move> legal = new ArrayList<>(pseudo.size());
		for (Move m : pseudo) {
			ChessBoard after = copy();
			after.applyUnchecked(m);
			// Der eigene König darf nach dem Zug nicht im Schach stehen
			if (!after.inCheck(whiteToMove)) legal.add(m);
		}
		return legal;
	}

	/** Legale Züge, die auf Feld {@code from} beginnen. */
	public List<Move> legalMovesFrom(int from) {
		List<Move> out = new ArrayList<>();
		for (Move m : legalMoves()) {
			if (m.from() == from) out.add(m);
		}
		return out;
	}

	/** Sucht den passenden legalen Zug (oder null). {@code promotion} = 0 heißt "egal". */
	public Move findLegal(int from, int to, int promotion) {
		for (Move m : legalMoves()) {
			if (m.from() == from && m.to() == to) {
				if (m.promotion() == 0 || promotion == 0 || m.promotion() == promotion) {
					if (m.promotion() != 0 && promotion == 0) {
						// Umwandlung ohne Angabe: als Dame behandeln
						return new Move(m.from(), m.to(), Piece.QUEEN, m.flags());
					}
					return m;
				}
			}
		}
		return null;
	}

	/** Ist der Zug from->to eine Bauernumwandlung? */
	public boolean isPromotion(int from, int to) {
		int p = squares[from];
		if (Piece.type(p) != Piece.PAWN) return false;
		int r = Move.rank(to);
		return Piece.isWhite(p) ? r == 7 : r == 0;
	}

	private void generatePseudoLegal(List<Move> out) {
		boolean white = whiteToMove;
		for (int sq = 0; sq < 64; sq++) {
			int p = squares[sq];
			if (p == Piece.EMPTY || Piece.isWhite(p) != white) continue;
			int f = Move.file(sq), r = Move.rank(sq);
			switch (Piece.type(p)) {
				case Piece.PAWN -> pawnMoves(sq, f, r, white, out);
				case Piece.KNIGHT -> stepMoves(sq, f, r, KNIGHT_DF, white, out);
				case Piece.BISHOP -> slideMoves(sq, f, r, BISHOP_DIRS, white, out);
				case Piece.ROOK -> slideMoves(sq, f, r, ROOK_DIRS, white, out);
				case Piece.QUEEN -> {
					slideMoves(sq, f, r, BISHOP_DIRS, white, out);
					slideMoves(sq, f, r, ROOK_DIRS, white, out);
				}
				case Piece.KING -> {
					stepMoves(sq, f, r, KING_DF, white, out);
					castleMoves(sq, white, out);
				}
				default -> {
				}
			}
		}
	}

	private void addPawnMove(int from, int to, int flags, boolean white, List<Move> out) {
		int r = Move.rank(to);
		if ((white && r == 7) || (!white && r == 0)) {
			out.add(new Move(from, to, Piece.QUEEN, flags));
			out.add(new Move(from, to, Piece.ROOK, flags));
			out.add(new Move(from, to, Piece.BISHOP, flags));
			out.add(new Move(from, to, Piece.KNIGHT, flags));
		} else {
			out.add(new Move(from, to, 0, flags));
		}
	}

	private void pawnMoves(int sq, int f, int r, boolean white, List<Move> out) {
		int dir = white ? 1 : -1;
		int startRank = white ? 1 : 6;
		int r1 = r + dir;
		if (onBoard(f, r1) && squares[Move.square(f, r1)] == Piece.EMPTY) {
			addPawnMove(sq, Move.square(f, r1), Move.NORMAL, white, out);
			int r2 = r + 2 * dir;
			if (r == startRank && squares[Move.square(f, r2)] == Piece.EMPTY) {
				out.add(new Move(sq, Move.square(f, r2), 0, Move.DOUBLE_PUSH));
			}
		}
		for (int df = -1; df <= 1; df += 2) {
			int cf = f + df;
			if (!onBoard(cf, r1)) continue;
			int to = Move.square(cf, r1);
			int target = squares[to];
			if (target != Piece.EMPTY && Piece.isWhite(target) != white) {
				addPawnMove(sq, to, Move.NORMAL, white, out);
			} else if (to == enPassant) {
				out.add(new Move(sq, to, 0, Move.EN_PASSANT));
			}
		}
	}

	private void stepMoves(int sq, int f, int r, int[][] steps, boolean white, List<Move> out) {
		for (int[] d : steps) {
			int cf = f + d[0], cr = r + d[1];
			if (!onBoard(cf, cr)) continue;
			int to = Move.square(cf, cr);
			int target = squares[to];
			if (target == Piece.EMPTY || Piece.isWhite(target) != white) out.add(new Move(sq, to, 0, Move.NORMAL));
		}
	}

	private void slideMoves(int sq, int f, int r, int[][] dirs, boolean white, List<Move> out) {
		for (int[] d : dirs) {
			int cf = f + d[0], cr = r + d[1];
			while (onBoard(cf, cr)) {
				int to = Move.square(cf, cr);
				int target = squares[to];
				if (target == Piece.EMPTY) {
					out.add(new Move(sq, to, 0, Move.NORMAL));
				} else {
					if (Piece.isWhite(target) != white) out.add(new Move(sq, to, 0, Move.NORMAL));
					break;
				}
				cf += d[0];
				cr += d[1];
			}
		}
	}

	private void castleMoves(int sq, boolean white, List<Move> out) {
		int home = white ? 4 : 60; // e1 / e8
		if (sq != home || inCheck(white)) return;
		boolean enemy = !white;
		int rook = Piece.make(Piece.ROOK, white);
		// kurze Rochade: f und g frei, nicht angegriffen
		if ((castling & (white ? WHITE_KING_SIDE : BLACK_KING_SIDE)) != 0
				&& squares[home + 3] == rook
				&& squares[home + 1] == Piece.EMPTY && squares[home + 2] == Piece.EMPTY
				&& !isAttacked(home + 1, enemy) && !isAttacked(home + 2, enemy)) {
			out.add(new Move(sq, home + 2, 0, Move.CASTLE_KING));
		}
		// lange Rochade: b, c, d frei; c und d nicht angegriffen
		if ((castling & (white ? WHITE_QUEEN_SIDE : BLACK_QUEEN_SIDE)) != 0
				&& squares[home - 4] == rook
				&& squares[home - 1] == Piece.EMPTY && squares[home - 2] == Piece.EMPTY && squares[home - 3] == Piece.EMPTY
				&& !isAttacked(home - 1, enemy) && !isAttacked(home - 2, enemy)) {
			out.add(new Move(sq, home - 2, 0, Move.CASTLE_QUEEN));
		}
	}

	// ------------------------------------------------------------------
	// Züge ausführen
	// ------------------------------------------------------------------

	/** Feld des Turms, der bei einer Rochade bewegt wird: {von, nach} oder null. */
	public static int[] castleRookSquares(Move m) {
		if ((m.flags() & Move.CASTLE_KING) != 0) return new int[]{m.from() + 3, m.from() + 1};
		if ((m.flags() & Move.CASTLE_QUEEN) != 0) return new int[]{m.from() - 4, m.from() - 1};
		return null;
	}

	/** Feld der Figur, die durch den Zug geschlagen wird (oder -1). Vor dem Zug aufrufen! */
	public int capturedSquare(Move m) {
		if (m.isEnPassant()) return Move.square(Move.file(m.to()), Move.rank(m.from()));
		return squares[m.to()] != Piece.EMPTY ? m.to() : -1;
	}

	/** Führt einen (als legal bekannten) Zug aus. */
	public void applyUnchecked(Move m) {
		int piece = squares[m.from()];
		boolean white = Piece.isWhite(piece);
		boolean capture = squares[m.to()] != Piece.EMPTY || m.isEnPassant();

		squares[m.to()] = m.promotion() != 0 ? Piece.make(m.promotion(), white) : piece;
		squares[m.from()] = Piece.EMPTY;

		if (m.isEnPassant()) {
			squares[Move.square(Move.file(m.to()), Move.rank(m.from()))] = Piece.EMPTY;
		}
		int[] rook = castleRookSquares(m);
		if (rook != null) {
			squares[rook[1]] = squares[rook[0]];
			squares[rook[0]] = Piece.EMPTY;
		}

		// Rochaderechte aktualisieren (König/Turm bewegt oder Turm geschlagen)
		castling &= rightsMask(m.from()) & rightsMask(m.to());

		enPassant = (m.flags() & Move.DOUBLE_PUSH) != 0 ? (m.from() + m.to()) / 2 : -1;
		halfmoveClock = (Piece.type(piece) == Piece.PAWN || capture) ? 0 : halfmoveClock + 1;
		if (!white) fullmoveNumber++;
		whiteToMove = !whiteToMove;
	}

	private static int rightsMask(int sq) {
		return switch (sq) {
			case 0 -> ~WHITE_QUEEN_SIDE;   // a1
			case 7 -> ~WHITE_KING_SIDE;    // h1
			case 4 -> ~(WHITE_KING_SIDE | WHITE_QUEEN_SIDE); // e1
			case 56 -> ~BLACK_QUEEN_SIDE;  // a8
			case 63 -> ~BLACK_KING_SIDE;   // h8
			case 60 -> ~(BLACK_KING_SIDE | BLACK_QUEEN_SIDE); // e8
			default -> ~0;
		};
	}

	// ------------------------------------------------------------------
	// Spielstatus
	// ------------------------------------------------------------------

	public Status status() {
		boolean hasMoves = !legalMoves().isEmpty();
		boolean check = inCheck(whiteToMove);
		if (!hasMoves) return check ? Status.CHECKMATE : Status.STALEMATE;
		if (halfmoveClock >= 100) return Status.DRAW_FIFTY_MOVES;
		if (insufficientMaterial()) return Status.DRAW_MATERIAL;
		return check ? Status.CHECK : Status.ONGOING;
	}

	/** König gegen König, König+Läufer/Springer gegen König. */
	private boolean insufficientMaterial() {
		int minors = 0;
		for (int p : squares) {
			int t = Piece.type(p);
			if (p == Piece.EMPTY || t == Piece.KING) continue;
			if (t == Piece.BISHOP || t == Piece.KNIGHT) {
				minors++;
			} else {
				return false;
			}
		}
		return minors <= 1;
	}

	// ------------------------------------------------------------------
	// FEN (zum Speichern und Übertragen)
	// ------------------------------------------------------------------

	public String toFen() {
		StringBuilder sb = new StringBuilder();
		for (int r = 7; r >= 0; r--) {
			int empty = 0;
			for (int f = 0; f < 8; f++) {
				int p = squares[Move.square(f, r)];
				if (p == Piece.EMPTY) {
					empty++;
				} else {
					if (empty > 0) sb.append(empty);
					empty = 0;
					sb.append(Piece.fenChar(p));
				}
			}
			if (empty > 0) sb.append(empty);
			if (r > 0) sb.append('/');
		}
		sb.append(whiteToMove ? " w " : " b ");
		String c = ((castling & WHITE_KING_SIDE) != 0 ? "K" : "") + ((castling & WHITE_QUEEN_SIDE) != 0 ? "Q" : "")
				+ ((castling & BLACK_KING_SIDE) != 0 ? "k" : "") + ((castling & BLACK_QUEEN_SIDE) != 0 ? "q" : "");
		sb.append(c.isEmpty() ? "-" : c);
		sb.append(' ').append(enPassant >= 0 ? Move.name(enPassant) : "-");
		sb.append(' ').append(halfmoveClock).append(' ').append(fullmoveNumber);
		return sb.toString();
	}

	/**
	 * Zug in algebraischer Kurznotation (SAN), z. B. "e4", "Nxf7+", "O-O", "e8=Q#".
	 * Muss VOR dem Ausführen des Zuges aufgerufen werden. Die Buchstaben sind die
	 * internationalen (englischen) – so wie auf chess.com und lichess.
	 */
	public String toSan(Move m) {
		StringBuilder sb = new StringBuilder();
		int piece = get(m.from());
		int type = Piece.type(piece);
		if (m.isCastle()) {
			sb.append(Move.file(m.to()) > Move.file(m.from()) ? "O-O" : "O-O-O");
		} else {
			boolean capture = get(m.to()) != Piece.EMPTY || m.isEnPassant();
			if (type == Piece.PAWN) {
				if (capture) sb.append((char) ('a' + Move.file(m.from())));
			} else {
				sb.append(Character.toUpperCase(Piece.fenChar(Piece.make(type, true))));
				// Mehrdeutigkeit auflösen: gleiche Figurenart kann dasselbe Feld erreichen
				boolean ambiguous = false, sameFile = false, sameRank = false;
				for (Move o : legalMoves()) {
					if (o.to() != m.to() || o.from() == m.from() || Piece.type(get(o.from())) != type) continue;
					ambiguous = true;
					if (Move.file(o.from()) == Move.file(m.from())) sameFile = true;
					if (Move.rank(o.from()) == Move.rank(m.from())) sameRank = true;
				}
				if (ambiguous) {
					if (!sameFile) sb.append((char) ('a' + Move.file(m.from())));
					else if (!sameRank) sb.append((char) ('1' + Move.rank(m.from())));
					else sb.append(Move.name(m.from()));
				}
			}
			if (capture) sb.append('x');
			sb.append(Move.name(m.to()));
			if (m.promotion() != 0) {
				sb.append('=').append(Character.toUpperCase(Piece.fenChar(Piece.make(m.promotion(), true))));
			}
		}
		ChessBoard after = copy();
		after.applyUnchecked(m);
		Status st = after.status();
		if (st == Status.CHECKMATE) sb.append('#');
		else if (after.inCheck(after.whiteToMove())) sb.append('+');
		return sb.toString();
	}

	/** Materialbilanz aus Sicht von Weiß (Bauer 1, Springer/Läufer 3, Turm 5, Dame 9). */
	public int materialBalance() {
		int sum = 0;
		for (int sq = 0; sq < 64; sq++) {
			int p = squares[sq];
			if (p == Piece.EMPTY) continue;
			sum += Piece.isWhite(p) ? Piece.value(Piece.type(p)) : -Piece.value(Piece.type(p));
		}
		return sum;
	}

	public static ChessBoard fromFen(String fen) {
		ChessBoard b = new ChessBoard();
		try {
			String[] parts = fen.trim().split("\\s+");
			String[] rows = parts[0].split("/");
			for (int i = 0; i < 8; i++) {
				int r = 7 - i, f = 0;
				for (char c : rows[i].toCharArray()) {
					if (Character.isDigit(c)) {
						f += c - '0';
					} else {
						b.squares[Move.square(f, r)] = Piece.fromFenChar(c);
						f++;
					}
				}
			}
			b.whiteToMove = parts.length < 2 || parts[1].equals("w");
			b.castling = 0;
			if (parts.length > 2) {
				for (char c : parts[2].toCharArray()) {
					switch (c) {
						case 'K' -> b.castling |= WHITE_KING_SIDE;
						case 'Q' -> b.castling |= WHITE_QUEEN_SIDE;
						case 'k' -> b.castling |= BLACK_KING_SIDE;
						case 'q' -> b.castling |= BLACK_QUEEN_SIDE;
						default -> {
						}
					}
				}
			}
			if (parts.length > 3 && !parts[3].equals("-")) {
				b.enPassant = Move.square(parts[3].charAt(0) - 'a', parts[3].charAt(1) - '1');
			}
			if (parts.length > 4) b.halfmoveClock = Integer.parseInt(parts[4]);
			if (parts.length > 5) b.fullmoveNumber = Integer.parseInt(parts[5]);
		} catch (RuntimeException e) {
			// Kaputte Daten: lieber mit der Grundstellung weitermachen als abstürzen
			return fromFen(START_FEN);
		}
		return b;
	}
}
