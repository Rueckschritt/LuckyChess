package de.luckychess.chess.ai;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.Move;

/**
 * Eigene kleine Schach-Engine für die Monster-Bots (komplett selbst geschrieben,
 * keine fremde Engine).
 * <p>
 * Technik: Negamax mit Alpha-Beta, iterative Vertiefung, Ruhesuche
 * (Schlagabtausch zu Ende rechnen), Transpositionstabelle, Zugsortierung
 * (Hash-Zug, MVV-LVA, Killer-Züge, History), Nullzug und späte Zug-Reduktion.
 * Bewertung: Material + Figurenposition (Mittel-/Endspiel gemischt),
 * Bauernstruktur, Läuferpaar, Türme auf offenen Linien, Königssicherheit.
 * <p>
 * Eine Instanz ist NICHT thread-sicher – jeder Rechen-Thread benutzt seine eigene.
 */
public final class ChessEngine {
	public static final int MATE = 30000;
	private static final int INF = 32000;
	private static final int MAX_PLY = 100;

	private static final int PAWN = 1, KNIGHT = 2, BISHOP = 3, ROOK = 4, QUEEN = 5, KING = 6, BLACK = 8;

	// ---------------------------------------------------------------------
	// Vorberechnete Tabellen
	// ---------------------------------------------------------------------

	private static final int[][] KNIGHT_TARGETS = new int[64][];
	private static final int[][] KING_TARGETS = new int[64][];
	/** Strahlen je Feld und Richtung: 0-3 gerade (Turm), 4-7 schräg (Läufer). */
	private static final int[][][] RAYS = new int[64][8][];
	private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

	private static final long[][] Z_PIECE = new long[16][64];
	private static final long Z_SIDE;
	private static final long[] Z_CASTLE = new long[16];
	private static final long[] Z_EP = new long[8];

	static {
		int[][] kn = {{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}};
		for (int s = 0; s < 64; s++) {
			int f = s & 7, r = s >> 3;
			KNIGHT_TARGETS[s] = steps(f, r, kn);
			KING_TARGETS[s] = steps(f, r, DIRS);
			for (int d = 0; d < 8; d++) {
				int[] tmp = new int[7];
				int n = 0, cf = f + DIRS[d][0], cr = r + DIRS[d][1];
				while (cf >= 0 && cf < 8 && cr >= 0 && cr < 8) {
					tmp[n++] = cr * 8 + cf;
					cf += DIRS[d][0];
					cr += DIRS[d][1];
				}
				RAYS[s][d] = java.util.Arrays.copyOf(tmp, n);
			}
		}
		Random z = new Random(0x4C75636B79L); // fester Startwert: gleiche Schlüssel bei jedem Start
		for (int p = 0; p < 16; p++) for (int s = 0; s < 64; s++) Z_PIECE[p][s] = z.nextLong();
		Z_SIDE = z.nextLong();
		for (int i = 0; i < 16; i++) Z_CASTLE[i] = z.nextLong();
		for (int i = 0; i < 8; i++) Z_EP[i] = z.nextLong();
	}

	private static int[] steps(int f, int r, int[][] deltas) {
		int[] tmp = new int[8];
		int n = 0;
		for (int[] d : deltas) {
			int cf = f + d[0], cr = r + d[1];
			if (cf >= 0 && cf < 8 && cr >= 0 && cr < 8) tmp[n++] = cr * 8 + cf;
		}
		return java.util.Arrays.copyOf(tmp, n);
	}

	// ---------------------------------------------------------------------
	// Bewertungstabellen (Sicht von Weiß, Zeile 1 = Reihe 8 – so wie man das Brett sieht)
	// angelehnt an die bekannte "Simplified Evaluation Function"
	// ---------------------------------------------------------------------

	private static final int[] MG_VALUE = {0, 100, 320, 330, 500, 950, 0};
	private static final int[] EG_VALUE = {0, 120, 300, 320, 530, 980, 0};
	private static final int[] PHASE_WEIGHT = {0, 0, 1, 1, 2, 4, 0};

	private static final int[] PAWN_MG = {
			0, 0, 0, 0, 0, 0, 0, 0,
			50, 50, 50, 50, 50, 50, 50, 50,
			10, 10, 20, 30, 30, 20, 10, 10,
			5, 5, 10, 25, 25, 10, 5, 5,
			0, 0, 0, 20, 20, 0, 0, 0,
			5, -5, -10, 0, 0, -10, -5, 5,
			5, 10, 10, -20, -20, 10, 10, 5,
			0, 0, 0, 0, 0, 0, 0, 0};
	private static final int[] PAWN_EG = {
			0, 0, 0, 0, 0, 0, 0, 0,
			80, 80, 80, 80, 80, 80, 80, 80,
			50, 50, 50, 50, 50, 50, 50, 50,
			30, 30, 30, 30, 30, 30, 30, 30,
			15, 15, 15, 15, 15, 15, 15, 15,
			5, 5, 5, 5, 5, 5, 5, 5,
			0, 0, 0, 0, 0, 0, 0, 0,
			0, 0, 0, 0, 0, 0, 0, 0};
	private static final int[] KNIGHT_PST = {
			-50, -40, -30, -30, -30, -30, -40, -50,
			-40, -20, 0, 0, 0, 0, -20, -40,
			-30, 0, 10, 15, 15, 10, 0, -30,
			-30, 5, 15, 20, 20, 15, 5, -30,
			-30, 0, 15, 20, 20, 15, 0, -30,
			-30, 5, 10, 15, 15, 10, 5, -30,
			-40, -20, 0, 5, 5, 0, -20, -40,
			-50, -40, -30, -30, -30, -30, -40, -50};
	private static final int[] BISHOP_PST = {
			-20, -10, -10, -10, -10, -10, -10, -20,
			-10, 0, 0, 0, 0, 0, 0, -10,
			-10, 0, 5, 10, 10, 5, 0, -10,
			-10, 5, 5, 10, 10, 5, 5, -10,
			-10, 0, 10, 10, 10, 10, 0, -10,
			-10, 10, 10, 10, 10, 10, 10, -10,
			-10, 5, 0, 0, 0, 0, 5, -10,
			-20, -10, -10, -10, -10, -10, -10, -20};
	private static final int[] ROOK_PST = {
			0, 0, 0, 0, 0, 0, 0, 0,
			5, 10, 10, 10, 10, 10, 10, 5,
			-5, 0, 0, 0, 0, 0, 0, -5,
			-5, 0, 0, 0, 0, 0, 0, -5,
			-5, 0, 0, 0, 0, 0, 0, -5,
			-5, 0, 0, 0, 0, 0, 0, -5,
			-5, 0, 0, 0, 0, 0, 0, -5,
			0, 0, 0, 5, 5, 0, 0, 0};
	private static final int[] QUEEN_PST = {
			-20, -10, -10, -5, -5, -10, -10, -20,
			-10, 0, 0, 0, 0, 0, 0, -10,
			-10, 0, 5, 5, 5, 5, 0, -10,
			-5, 0, 5, 5, 5, 5, 0, -5,
			0, 0, 5, 5, 5, 5, 0, -5,
			-10, 5, 5, 5, 5, 5, 0, -10,
			-10, 0, 5, 0, 0, 0, 0, -10,
			-20, -10, -10, -5, -5, -10, -10, -20};
	private static final int[] KING_MG = {
			-30, -40, -40, -50, -50, -40, -40, -30,
			-30, -40, -40, -50, -50, -40, -40, -30,
			-30, -40, -40, -50, -50, -40, -40, -30,
			-30, -40, -40, -50, -50, -40, -40, -30,
			-20, -30, -30, -40, -40, -30, -30, -20,
			-10, -20, -20, -20, -20, -20, -20, -10,
			20, 20, 0, 0, 0, 0, 20, 20,
			20, 30, 10, 0, 0, 10, 30, 20};
	private static final int[] KING_EG = {
			-50, -40, -30, -20, -20, -30, -40, -50,
			-30, -20, -10, 0, 0, -10, -20, -30,
			-30, -10, 20, 30, 30, 20, -10, -30,
			-30, -10, 30, 40, 40, 30, -10, -30,
			-30, -10, 30, 40, 40, 30, -10, -30,
			-30, -10, 20, 30, 30, 20, -10, -30,
			-30, -30, 0, 0, 0, 0, -30, -30,
			-50, -30, -30, -30, -30, -30, -30, -50};
	private static final int[] PASSED_BONUS = {0, 5, 10, 20, 35, 60, 100, 0};

	// ---------------------------------------------------------------------
	// Stellung
	// ---------------------------------------------------------------------

	private final int[] board = new int[64];
	private boolean whiteToMove;
	private int castling;
	private int ep = -1;
	private int halfmove;
	private long hash;
	private final int[] kings = new int[2];

	private static final int STACK = 1024;
	private final int[] undoCap = new int[STACK];
	private final int[] undoCastle = new int[STACK];
	private final int[] undoEp = new int[STACK];
	private final int[] undoHalf = new int[STACK];
	private final long[] undoHash = new long[STACK];
	private int sp;

	/** Hash-Schlüssel aller Stellungen der Partie + des aktuellen Suchpfads (Wiederholungen). */
	private final long[] hist = new long[STACK + 512];
	private int histLen;

	// ---------------------------------------------------------------------
	// Suche
	// ---------------------------------------------------------------------

	private final int[][] moveBuf = new int[MAX_PLY + 8][256];
	private final int[][] scoreBuf = new int[MAX_PLY + 8][256];
	private final int[][] killers = new int[MAX_PLY + 8][2];
	private final int[][] historyHeur = new int[16][64];

	private static final int TT_BITS = 18;
	private static final int TT_MASK = (1 << TT_BITS) - 1;
	private static final int TT_EXACT = 1, TT_LOWER = 2, TT_UPPER = 3;
	private final long[] ttKey = new long[1 << TT_BITS];
	private final int[] ttMove = new int[1 << TT_BITS];
	private final int[] ttScore = new int[1 << TT_BITS];
	private final byte[] ttDepth = new byte[1 << TT_BITS];
	private final byte[] ttFlag = new byte[1 << TT_BITS];

	private long deadline;
	private long nodes;
	private boolean stop;
	private AtomicBoolean cancel;
	private boolean useQuiescence = true;

	/** Ergebnis einer Suche (für Tests und Statistik). */
	public record Result(Move move, int score, int depth, long nodes, long millis) {
	}

	// ---------------------------------------------------------------------
	// Öffentliche Schnittstelle
	// ---------------------------------------------------------------------

	/**
	 * Sucht einen Zug für die Seite am Zug.
	 *
	 * @param position    aktuelle Stellung (wird nicht verändert)
	 * @param historyKeys bisherige Stellungen der Partie als FEN-Schlüssel (für Wiederholungen), darf leer sein
	 * @param level       Spielstärke
	 * @param timeMs      Zeitlimit (≤ 0: das der Stufe)
	 * @param rnd         Zufall (für Fehler der schwachen Stufen)
	 * @param cancel      wird true, wenn das Ergebnis nicht mehr gebraucht wird (darf null sein)
	 * @return Zug oder null, wenn es keinen legalen Zug gibt
	 */
	public Result chooseMove(ChessBoard position, List<String> historyKeys, BotLevel level, long timeMs,
							 Random rnd, AtomicBoolean cancel) {
		long start = System.nanoTime();
		long limit = timeMs > 0 ? timeMs : level.timeMs();
		this.deadline = start + limit * 1_000_000L - 15_000_000L; // etwas Puffer für das Drumherum
		this.cancel = cancel;
		this.stop = false;
		this.nodes = 0;
		this.useQuiescence = level.quiescence();

		histLen = 0;
		if (historyKeys != null) {
			for (String key : historyKeys) {
				if (histLen >= hist.length - 600) break;
				load(ChessBoard.fromFen(key));
				hist[histLen++] = hash;
			}
		}
		load(position);
		hist[histLen++] = hash;
		sp = 0;
		for (int[] k : killers) {
			k[0] = 0;
			k[1] = 0;
		}
		for (int[] h : historyHeur) java.util.Arrays.fill(h, 0);

		// Wurzelzüge (nur legale)
		int[] root = new int[256];
		int n = 0;
		int total = gen(moveBuf[0], false);
		for (int i = 0; i < total; i++) {
			int m = moveBuf[0][i];
			if (make(m)) {
				unmake(m);
				root[n++] = m;
			}
		}
		if (n == 0) return null;
		long ms = (System.nanoTime() - start) / 1_000_000L;
		if (n == 1) return new Result(toMove(root[0]), 0, 0, nodes, ms);

		// Schwache Stufen: manchmal ein ganz zufälliger Zug
		if (level.randomChance() > 0 && rnd.nextDouble() < level.randomChance()) {
			return new Result(toMove(root[rnd.nextInt(n)]), 0, 0, nodes, ms);
		}

		// Fester Bewertungsfehler je Wurzelzug (für die ganze Suche gleich)
		int[] noise = new int[n];
		if (level.noise() > 0) {
			for (int i = 0; i < n; i++) noise[i] = rnd.nextInt(2 * level.noise() + 1) - level.noise();
		}
		boolean noisy = level.noise() > 0;

		int[] rootScores = new int[n];
		int bestMove = root[0];
		int bestScore = -INF;
		int doneDepth = 0;
		long softLimit = start + limit * 450_000L; // nach ~45 % keine neue Tiefe mehr anfangen
		for (int depth = 1; depth <= level.maxDepth() && depth < MAX_PLY - 4; depth++) {
			int alpha = -INF;
			int iterBest = 0, iterScore = -INF;
			boolean aborted = false;
			for (int i = 0; i < n; i++) {
				int m = root[i];
				make(m);
				int score;
				if (noisy || i == 0) {
					score = -search(depth - 1, -INF, noisy ? INF : -alpha, 1, true);
				} else {
					score = -search(depth - 1, -alpha - 1, -alpha, 1, true);
					if (!stop && score > alpha) score = -search(depth - 1, -INF, -alpha, 1, true);
				}
				unmake(m);
				if (stop) {
					aborted = true;
					break;
				}
				rootScores[i] = score;
				int judged = score + (Math.abs(score) > MATE - 200 ? 0 : noise[i]);
				if (judged > iterScore) {
					iterScore = judged;
					iterBest = m;
				}
				if (score > alpha) alpha = score;
			}
			if (aborted) {
				// Abgebrochene Tiefe: nur übernehmen, wenn der bisher beste Zug schon geschlagen wurde
				if (iterBest != 0 && iterScore > bestScore && !noisy) bestMove = iterBest;
				break;
			}
			bestMove = iterBest;
			bestScore = iterScore;
			doneDepth = depth;
			// besten Zug nach vorne (wird in der nächsten Tiefe zuerst gerechnet)
			for (int i = 0; i < n; i++) {
				if (root[i] == bestMove) {
					System.arraycopy(root, 0, root, 1, i);
					int sc = rootScores[i], nz = noise[i];
					System.arraycopy(rootScores, 0, rootScores, 1, i);
					System.arraycopy(noise, 0, noise, 1, i);
					root[0] = bestMove;
					rootScores[0] = sc;
					noise[0] = nz;
					break;
				}
			}
			if (Math.abs(bestScore) > MATE - 200 && !noisy) break; // Matt gefunden
			if (System.nanoTime() > softLimit) break;
		}
		ms = (System.nanoTime() - start) / 1_000_000L;
		return new Result(toMove(bestMove), bestScore, doneDepth, nodes, ms);
	}

	/**
	 * Schnelle Einschätzung der Stellung (Ruhesuche) aus Sicht von {@code forWhite}
	 * in Centipawns – z. B. für die Entscheidung über ein Remis-Angebot.
	 */
	public int quickScore(ChessBoard position, boolean forWhite) {
		this.deadline = System.nanoTime() + 200_000_000L;
		this.cancel = null;
		this.stop = false;
		this.useQuiescence = true;
		histLen = 0;
		sp = 0;
		load(position);
		hist[histLen++] = hash;
		int s = quiesce(-INF, INF, 0);
		return whiteToMove == forWhite ? s : -s;
	}

	/** Zählt alle Zugfolgen bis zur Tiefe (Perft) – prüft die Zuggenerierung in Tests. */
	public long perft(ChessBoard position, int depth) {
		load(position);
		sp = 0;
		histLen = 0;
		return perft(depth, 0);
	}

	private long perft(int depth, int ply) {
		if (depth == 0) return 1;
		int n = gen(moveBuf[ply], false);
		long sum = 0;
		for (int i = 0; i < n; i++) {
			int m = moveBuf[ply][i];
			if (!make(m)) continue;
			sum += perft(depth - 1, ply + 1);
			unmake(m);
		}
		return sum;
	}

	private static Move toMove(int m) {
		return new Move(m & 63, (m >>> 6) & 63, (m >>> 12) & 7, (m >>> 15) & 15);
	}

	private static int enc(int from, int to, int promo, int flags) {
		return from | (to << 6) | (promo << 12) | (flags << 15);
	}

	private void load(ChessBoard b) {
		long h = 0;
		for (int s = 0; s < 64; s++) {
			int p = b.get(s);
			board[s] = p;
			if (p != 0) {
				h ^= Z_PIECE[p][s];
				if ((p & 7) == KING) kings[(p & BLACK) == 0 ? 0 : 1] = s;
			}
		}
		whiteToMove = b.whiteToMove();
		castling = b.castlingRights();
		ep = b.enPassantSquare();
		halfmove = b.halfmoveClock();
		h ^= Z_CASTLE[castling];
		if (ep >= 0) h ^= Z_EP[ep & 7];
		if (!whiteToMove) h ^= Z_SIDE;
		hash = h;
	}

	// ---------------------------------------------------------------------
	// Angriffe
	// ---------------------------------------------------------------------

	private boolean attacked(int s, boolean byWhite) {
		int c = byWhite ? 0 : BLACK;
		int f = s & 7;
		if (byWhite) {
			if (f > 0 && s - 9 >= 0 && board[s - 9] == PAWN) return true;
			if (f < 7 && s - 7 >= 0 && board[s - 7] == PAWN) return true;
		} else {
			if (f > 0 && s + 7 < 64 && board[s + 7] == (PAWN | BLACK)) return true;
			if (f < 7 && s + 9 < 64 && board[s + 9] == (PAWN | BLACK)) return true;
		}
		int knight = KNIGHT | c;
		for (int t : KNIGHT_TARGETS[s]) if (board[t] == knight) return true;
		int king = KING | c;
		for (int t : KING_TARGETS[s]) if (board[t] == king) return true;
		int rook = ROOK | c, bishop = BISHOP | c, queen = QUEEN | c;
		int[][] rays = RAYS[s];
		for (int d = 0; d < 8; d++) {
			int slider = d < 4 ? rook : bishop;
			for (int t : rays[d]) {
				int p = board[t];
				if (p != 0) {
					if (p == slider || p == queen) return true;
					break;
				}
			}
		}
		return false;
	}

	private boolean inCheck() {
		return attacked(kings[whiteToMove ? 0 : 1], !whiteToMove);
	}

	// ---------------------------------------------------------------------
	// Zuggenerierung (pseudo-legal, Legalität prüft make())
	// ---------------------------------------------------------------------

	private int gen(int[] out, boolean capturesOnly) {
		int n = 0;
		boolean w = whiteToMove;
		int us = w ? 0 : BLACK;
		for (int s = 0; s < 64; s++) {
			int p = board[s];
			if (p == 0 || (p & BLACK) != us) continue;
			switch (p & 7) {
				case PAWN -> {
					int dir = w ? 8 : -8;
					int rank = s >> 3;
					boolean promoRank = w ? rank == 6 : rank == 1;
					int t = s + dir;
					if (board[t] == 0) {
						if (promoRank) {
							n = addPromotions(out, n, s, t, capturesOnly);
						} else if (!capturesOnly) {
							out[n++] = enc(s, t, 0, Move.NORMAL);
							if (rank == (w ? 1 : 6) && board[t + dir] == 0) out[n++] = enc(s, t + dir, 0, Move.DOUBLE_PUSH);
						}
					}
					int f = s & 7;
					for (int df = -1; df <= 1; df += 2) {
						if (f + df < 0 || f + df > 7) continue;
						int c = t + df;
						int q = board[c];
						if (q != 0 && (q & BLACK) != us) {
							if (promoRank) n = addPromotions(out, n, s, c, false);
							else out[n++] = enc(s, c, 0, Move.NORMAL);
						} else if (c == ep && q == 0) {
							out[n++] = enc(s, c, 0, Move.EN_PASSANT);
						}
					}
				}
				case KNIGHT -> n = stepMoves(out, n, s, KNIGHT_TARGETS[s], us, capturesOnly);
				case BISHOP -> n = slideMoves(out, n, s, 4, 8, us, capturesOnly);
				case ROOK -> n = slideMoves(out, n, s, 0, 4, us, capturesOnly);
				case QUEEN -> n = slideMoves(out, n, s, 0, 8, us, capturesOnly);
				case KING -> {
					n = stepMoves(out, n, s, KING_TARGETS[s], us, capturesOnly);
					if (!capturesOnly) n = castleMoves(out, n, s, w);
				}
				default -> {
				}
			}
		}
		return n;
	}

	private static int addPromotions(int[] out, int n, int from, int to, boolean queenOnly) {
		out[n++] = enc(from, to, QUEEN, Move.NORMAL);
		if (!queenOnly) {
			out[n++] = enc(from, to, KNIGHT, Move.NORMAL);
			out[n++] = enc(from, to, ROOK, Move.NORMAL);
			out[n++] = enc(from, to, BISHOP, Move.NORMAL);
		}
		return n;
	}

	private int stepMoves(int[] out, int n, int s, int[] targets, int us, boolean capturesOnly) {
		for (int t : targets) {
			int q = board[t];
			if (q == 0) {
				if (!capturesOnly) out[n++] = enc(s, t, 0, Move.NORMAL);
			} else if ((q & BLACK) != us) {
				out[n++] = enc(s, t, 0, Move.NORMAL);
			}
		}
		return n;
	}

	private int slideMoves(int[] out, int n, int s, int d0, int d1, int us, boolean capturesOnly) {
		for (int d = d0; d < d1; d++) {
			for (int t : RAYS[s][d]) {
				int q = board[t];
				if (q == 0) {
					if (!capturesOnly) out[n++] = enc(s, t, 0, Move.NORMAL);
				} else {
					if ((q & BLACK) != us) out[n++] = enc(s, t, 0, Move.NORMAL);
					break;
				}
			}
		}
		return n;
	}

	private int castleMoves(int[] out, int n, int s, boolean w) {
		int home = w ? 4 : 60;
		if (s != home) return n;
		int rook = ROOK | (w ? 0 : BLACK);
		int ks = w ? ChessBoard.WHITE_KING_SIDE : ChessBoard.BLACK_KING_SIDE;
		int qs = w ? ChessBoard.WHITE_QUEEN_SIDE : ChessBoard.BLACK_QUEEN_SIDE;
		if ((castling & (ks | qs)) == 0 || attacked(home, !w)) return n;
		if ((castling & ks) != 0 && board[home + 3] == rook && board[home + 1] == 0 && board[home + 2] == 0
				&& !attacked(home + 1, !w) && !attacked(home + 2, !w)) {
			out[n++] = enc(home, home + 2, 0, Move.CASTLE_KING);
		}
		if ((castling & qs) != 0 && board[home - 4] == rook && board[home - 1] == 0 && board[home - 2] == 0
				&& board[home - 3] == 0 && !attacked(home - 1, !w) && !attacked(home - 2, !w)) {
			out[n++] = enc(home, home - 2, 0, Move.CASTLE_QUEEN);
		}
		return n;
	}

	// ---------------------------------------------------------------------
	// Züge ausführen / zurücknehmen
	// ---------------------------------------------------------------------

	private static int rightsMask(int sq) {
		return switch (sq) {
			case 0 -> ~ChessBoard.WHITE_QUEEN_SIDE;
			case 7 -> ~ChessBoard.WHITE_KING_SIDE;
			case 4 -> ~(ChessBoard.WHITE_KING_SIDE | ChessBoard.WHITE_QUEEN_SIDE);
			case 56 -> ~ChessBoard.BLACK_QUEEN_SIDE;
			case 63 -> ~ChessBoard.BLACK_KING_SIDE;
			case 60 -> ~(ChessBoard.BLACK_KING_SIDE | ChessBoard.BLACK_QUEEN_SIDE);
			default -> ~0;
		};
	}

	/** Führt den Zug aus. Ist er illegal (eigener König im Schach), wird er sofort zurückgenommen -> false. */
	private boolean make(int m) {
		int from = m & 63, to = (m >>> 6) & 63, promo = (m >>> 12) & 7, flags = (m >>> 15) & 15;
		int piece = board[from];
		boolean w = whiteToMove;
		int capSq = (flags & Move.EN_PASSANT) != 0 ? (w ? to - 8 : to + 8) : to;
		int cap = board[capSq];
		undoCap[sp] = cap;
		undoCastle[sp] = castling;
		undoEp[sp] = ep;
		undoHalf[sp] = halfmove;
		undoHash[sp] = hash;
		sp++;

		long h = hash;
		if (cap != 0) {
			board[capSq] = 0;
			h ^= Z_PIECE[cap][capSq];
		}
		board[from] = 0;
		h ^= Z_PIECE[piece][from];
		int placed = promo != 0 ? (promo | (w ? 0 : BLACK)) : piece;
		board[to] = placed;
		h ^= Z_PIECE[placed][to];
		if ((piece & 7) == KING) kings[w ? 0 : 1] = to;
		if ((flags & (Move.CASTLE_KING | Move.CASTLE_QUEEN)) != 0) {
			int rf = (flags & Move.CASTLE_KING) != 0 ? from + 3 : from - 4;
			int rt = (flags & Move.CASTLE_KING) != 0 ? from + 1 : from - 1;
			int r = board[rf];
			board[rf] = 0;
			board[rt] = r;
			h ^= Z_PIECE[r][rf] ^ Z_PIECE[r][rt];
		}
		h ^= Z_CASTLE[castling];
		castling &= rightsMask(from) & rightsMask(to);
		h ^= Z_CASTLE[castling];
		if (ep >= 0) h ^= Z_EP[ep & 7];
		ep = (flags & Move.DOUBLE_PUSH) != 0 ? (from + to) / 2 : -1;
		if (ep >= 0) h ^= Z_EP[ep & 7];
		halfmove = ((piece & 7) == PAWN || cap != 0) ? 0 : halfmove + 1;
		whiteToMove = !w;
		h ^= Z_SIDE;
		hash = h;
		hist[histLen++] = h;
		if (attacked(kings[w ? 0 : 1], !w)) {
			unmake(m);
			return false;
		}
		return true;
	}

	private void unmake(int m) {
		int from = m & 63, to = (m >>> 6) & 63, promo = (m >>> 12) & 7, flags = (m >>> 15) & 15;
		histLen--;
		sp--;
		whiteToMove = !whiteToMove;
		boolean w = whiteToMove;
		int placed = board[to];
		int piece = promo != 0 ? (PAWN | (w ? 0 : BLACK)) : placed;
		board[from] = piece;
		board[to] = 0;
		if ((piece & 7) == KING) kings[w ? 0 : 1] = from;
		if ((flags & (Move.CASTLE_KING | Move.CASTLE_QUEEN)) != 0) {
			int rf = (flags & Move.CASTLE_KING) != 0 ? from + 3 : from - 4;
			int rt = (flags & Move.CASTLE_KING) != 0 ? from + 1 : from - 1;
			board[rf] = board[rt];
			board[rt] = 0;
		}
		int cap = undoCap[sp];
		if (cap != 0) {
			int capSq = (flags & Move.EN_PASSANT) != 0 ? (w ? to - 8 : to + 8) : to;
			board[capSq] = cap;
		}
		castling = undoCastle[sp];
		ep = undoEp[sp];
		halfmove = undoHalf[sp];
		hash = undoHash[sp];
	}

	private void makeNull() {
		undoEp[sp] = ep;
		undoHash[sp] = hash;
		undoHalf[sp] = halfmove;
		sp++;
		long h = hash;
		if (ep >= 0) h ^= Z_EP[ep & 7];
		ep = -1;
		whiteToMove = !whiteToMove;
		h ^= Z_SIDE;
		hash = h;
		halfmove++;
		hist[histLen++] = h;
	}

	private void unmakeNull() {
		histLen--;
		sp--;
		whiteToMove = !whiteToMove;
		ep = undoEp[sp];
		hash = undoHash[sp];
		halfmove = undoHalf[sp];
	}

	// ---------------------------------------------------------------------
	// Suche
	// ---------------------------------------------------------------------

	private boolean timeUp() {
		if ((++nodes & 1023) == 0) {
			if (System.nanoTime() >= deadline || (cancel != null && cancel.get())) stop = true;
		}
		return stop;
	}

	/** Gab es diese Stellung schon (seit dem letzten Bauernzug/Schlagen)? */
	private boolean isRepetition() {
		int limit = Math.max(0, histLen - 1 - halfmove);
		for (int i = histLen - 3; i >= limit; i -= 2) {
			if (hist[i] == hash) return true;
		}
		return false;
	}

	private boolean insufficientMaterial() {
		int minors = 0;
		for (int s = 0; s < 64; s++) {
			int t = board[s] & 7;
			if (t == 0 || t == KING) continue;
			if (t == KNIGHT || t == BISHOP) {
				if (++minors > 1) return false;
			} else {
				return false;
			}
		}
		return true;
	}

	private int search(int depth, int alpha, int beta, int ply, boolean allowNull) {
		if (timeUp()) return 0;
		if (halfmove >= 100 || isRepetition() || insufficientMaterial()) return 0;
		if (ply >= MAX_PLY) return evaluate();

		boolean check = inCheck();
		if (check) depth++; // Schach: eine Stufe tiefer schauen
		if (depth <= 0) return useQuiescence ? quiesce(alpha, beta, ply) : evaluate();

		// Mattabstand begrenzen
		alpha = Math.max(alpha, -MATE + ply);
		beta = Math.min(beta, MATE - ply - 1);
		if (alpha >= beta) return alpha;

		int idx = (int) (hash & TT_MASK);
		int hashMove = 0;
		if (ttKey[idx] == hash) {
			hashMove = ttMove[idx];
			if (ttDepth[idx] >= depth) {
				int s = fromTT(ttScore[idx], ply);
				int fl = ttFlag[idx];
				if (fl == TT_EXACT || (fl == TT_LOWER && s >= beta) || (fl == TT_UPPER && s <= alpha)) return s;
			}
		}

		// Nullzug: selbst wenn ich aussetze, steht es noch zu gut -> abschneiden
		if (allowNull && !check && depth >= 3 && beta < MATE - 200 && hasPieces(whiteToMove) && evaluate() >= beta) {
			makeNull();
			int s = -search(depth - 3, -beta, -beta + 1, ply + 1, false);
			unmakeNull();
			if (stop) return 0;
			if (s >= beta) return beta;
		}

		int[] moves = moveBuf[ply];
		int[] scores = scoreBuf[ply];
		int n = gen(moves, false);
		scoreMoves(moves, scores, n, hashMove, ply);

		int legal = 0;
		int best = -INF, bestMove = 0;
		int origAlpha = alpha;
		for (int i = 0; i < n; i++) {
			pickBest(moves, scores, i, n);
			int m = moves[i];
			boolean quiet = isQuiet(m);
			if (!make(m)) continue;
			legal++;
			int s;
			if (legal == 1) {
				s = -search(depth - 1, -beta, -alpha, ply + 1, true);
			} else {
				int reduction = 0;
				if (depth >= 3 && legal > 4 && quiet && !check && !inCheck()) reduction = legal > 10 ? 2 : 1;
				s = -search(depth - 1 - reduction, -alpha - 1, -alpha, ply + 1, true);
				if (!stop && s > alpha && reduction > 0) s = -search(depth - 1, -alpha - 1, -alpha, ply + 1, true);
				if (!stop && s > alpha && s < beta) s = -search(depth - 1, -beta, -alpha, ply + 1, true);
			}
			unmake(m);
			if (stop) return 0;
			if (s > best) {
				best = s;
				bestMove = m;
			}
			if (s > alpha) {
				alpha = s;
				if (s >= beta) {
					if (quiet) {
						if (killers[ply][0] != m) {
							killers[ply][1] = killers[ply][0];
							killers[ply][0] = m;
						}
						int h = historyHeur[board[m & 63]][(m >>> 6) & 63] + depth * depth;
						historyHeur[board[m & 63]][(m >>> 6) & 63] = Math.min(h, 50_000);
					}
					store(idx, depth, toTT(best, ply), TT_LOWER, bestMove);
					return best;
				}
			}
		}
		if (legal == 0) return check ? -MATE + ply : 0;
		store(idx, depth, toTT(best, ply), alpha > origAlpha ? TT_EXACT : TT_UPPER, bestMove);
		return best;
	}

	private int quiesce(int alpha, int beta, int ply) {
		if (timeUp()) return 0;
		int stand = evaluate();
		if (ply >= MAX_PLY) return stand;
		if (stand >= beta) return stand;
		if (stand > alpha) alpha = stand;
		int[] moves = moveBuf[ply];
		int[] scores = scoreBuf[ply];
		int n = gen(moves, true);
		scoreMoves(moves, scores, n, 0, ply);
		int best = stand;
		for (int i = 0; i < n; i++) {
			pickBest(moves, scores, i, n);
			int m = moves[i];
			// Hoffnungslose Schläge überspringen (selbst die Figur reicht nicht für alpha)
			int victim = board[(m >>> 6) & 63] & 7;
			if ((m >>> 12 & 7) == 0 && stand + MG_VALUE[victim] + 200 < alpha && victim != 0) continue;
			if (!make(m)) continue;
			int s = -quiesce(-beta, -alpha, ply + 1);
			unmake(m);
			if (stop) return 0;
			if (s > best) best = s;
			if (s > alpha) {
				alpha = s;
				if (s >= beta) return s;
			}
		}
		return best;
	}

	private boolean isQuiet(int m) {
		int to = (m >>> 6) & 63;
		int flags = (m >>> 15) & 15;
		return board[to] == 0 && (flags & Move.EN_PASSANT) == 0 && ((m >>> 12) & 7) == 0;
	}

	private void scoreMoves(int[] moves, int[] scores, int n, int hashMove, int ply) {
		for (int i = 0; i < n; i++) {
			int m = moves[i];
			if (m == hashMove) {
				scores[i] = 2_000_000;
				continue;
			}
			int from = m & 63, to = (m >>> 6) & 63, promo = (m >>> 12) & 7;
			int victim = board[to] & 7;
			if ((((m >>> 15) & 15) & Move.EN_PASSANT) != 0) victim = PAWN;
			if (victim != 0 || promo != 0) {
				// MVV-LVA: wertvolles Opfer, billiger Angreifer zuerst
				scores[i] = 1_000_000 + MG_VALUE[victim] * 10 - (board[from] & 7) + (promo == QUEEN ? 900_000 : 0);
			} else if (m == killers[ply][0]) {
				scores[i] = 900_000;
			} else if (m == killers[ply][1]) {
				scores[i] = 800_000;
			} else {
				scores[i] = historyHeur[board[from]][to];
			}
		}
	}

	private static void pickBest(int[] moves, int[] scores, int from, int n) {
		int bi = from;
		for (int j = from + 1; j < n; j++) if (scores[j] > scores[bi]) bi = j;
		if (bi != from) {
			int t = moves[from];
			moves[from] = moves[bi];
			moves[bi] = t;
			t = scores[from];
			scores[from] = scores[bi];
			scores[bi] = t;
		}
	}

	private boolean hasPieces(boolean white) {
		int us = white ? 0 : BLACK;
		for (int s = 0; s < 64; s++) {
			int p = board[s];
			if (p != 0 && (p & BLACK) == us && (p & 7) != PAWN && (p & 7) != KING) return true;
		}
		return false;
	}

	private void store(int idx, int depth, int score, int flag, int move) {
		if (stop) return;
		if (ttKey[idx] != hash || depth >= ttDepth[idx] || flag == TT_EXACT) {
			ttKey[idx] = hash;
			ttDepth[idx] = (byte) Math.min(depth, 127);
			ttScore[idx] = score;
			ttFlag[idx] = (byte) flag;
			ttMove[idx] = move;
		}
	}

	private static int toTT(int s, int ply) {
		if (s > MATE - 200) return s + ply;
		if (s < -MATE + 200) return s - ply;
		return s;
	}

	private static int fromTT(int s, int ply) {
		if (s > MATE - 200) return s - ply;
		if (s < -MATE + 200) return s + ply;
		return s;
	}

	// ---------------------------------------------------------------------
	// Bewertung (aus Sicht der Seite am Zug)
	// ---------------------------------------------------------------------

	private final int[] pawnCount = new int[16];
	private final int[] whitePawnMin = new int[8];
	private final int[] whitePawnMax = new int[8];
	private final int[] blackPawnMin = new int[8];
	private final int[] blackPawnMax = new int[8];

	private static int pst(int[] table, int s, boolean white) {
		int f = s & 7, r = s >> 3;
		return table[(white ? 7 - r : r) * 8 + f];
	}

	private int evaluate() {
		java.util.Arrays.fill(pawnCount, 0);
		java.util.Arrays.fill(whitePawnMin, 8);
		java.util.Arrays.fill(whitePawnMax, -1);
		java.util.Arrays.fill(blackPawnMin, 8);
		java.util.Arrays.fill(blackPawnMax, -1);
		int mg = 0, eg = 0, phase = 0;
		int whiteBishops = 0, blackBishops = 0;
		int whiteMaterial = 0, blackMaterial = 0;
		for (int s = 0; s < 64; s++) {
			int p = board[s];
			if (p == 0) continue;
			int t = p & 7;
			boolean w = (p & BLACK) == 0;
			int sign = w ? 1 : -1;
			int f = s & 7, r = s >> 3;
			int m, e;
			switch (t) {
				case PAWN -> {
					m = pst(PAWN_MG, s, w);
					e = pst(PAWN_EG, s, w);
					if (w) {
						pawnCount[f]++;
						whitePawnMin[f] = Math.min(whitePawnMin[f], r);
						whitePawnMax[f] = Math.max(whitePawnMax[f], r);
					} else {
						pawnCount[8 + f]++;
						blackPawnMin[f] = Math.min(blackPawnMin[f], r);
						blackPawnMax[f] = Math.max(blackPawnMax[f], r);
					}
				}
				case KNIGHT -> m = e = pst(KNIGHT_PST, s, w);
				case BISHOP -> {
					m = e = pst(BISHOP_PST, s, w);
					if (w) whiteBishops++;
					else blackBishops++;
				}
				case ROOK -> m = e = pst(ROOK_PST, s, w);
				case QUEEN -> m = e = pst(QUEEN_PST, s, w);
				case KING -> {
					m = pst(KING_MG, s, w);
					e = pst(KING_EG, s, w);
				}
				default -> m = e = 0;
			}
			mg += sign * (MG_VALUE[t] + m);
			eg += sign * (EG_VALUE[t] + e);
			phase += PHASE_WEIGHT[t];
			if (t != KING && t != PAWN) {
				if (w) whiteMaterial += MG_VALUE[t];
				else blackMaterial += MG_VALUE[t];
			}
		}
		// Läuferpaar
		if (whiteBishops >= 2) {
			mg += 30;
			eg += 45;
		}
		if (blackBishops >= 2) {
			mg -= 30;
			eg -= 45;
		}

		// Bauernstruktur und Türme
		for (int s = 0; s < 64; s++) {
			int p = board[s];
			int t = p & 7;
			if (t != PAWN && t != ROOK) continue;
			boolean w = (p & BLACK) == 0;
			int sign = w ? 1 : -1;
			int f = s & 7, r = s >> 3;
			int own = w ? pawnCount[f] : pawnCount[8 + f];
			int theirs = w ? pawnCount[8 + f] : pawnCount[f];
			if (t == ROOK) {
				if (own == 0) {
					mg += sign * (theirs == 0 ? 20 : 10);
					eg += sign * (theirs == 0 ? 10 : 5);
				}
				continue;
			}
			if (own > 1) {
				mg -= sign * 12;
				eg -= sign * 18;
			}
			boolean left = f > 0 && (w ? pawnCount[f - 1] : pawnCount[8 + f - 1]) > 0;
			boolean right = f < 7 && (w ? pawnCount[f + 1] : pawnCount[8 + f + 1]) > 0;
			if (!left && !right) {
				mg -= sign * 12;
				eg -= sign * 15;
			}
			// Freibauer: kein gegnerischer Bauer davor auf derselben oder einer Nachbarlinie
			boolean passed = true;
			for (int ff = Math.max(0, f - 1); ff <= Math.min(7, f + 1) && passed; ff++) {
				if (w ? blackPawnMax[ff] > r : blackPawnMin[ff] < r) passed = false;
			}
			if (passed) {
				int adv = w ? r : 7 - r;
				mg += sign * PASSED_BONUS[adv] / 2;
				eg += sign * PASSED_BONUS[adv];
			}
		}

		// Königssicherheit im Mittelspiel: Bauern vor dem König
		mg += kingShield(true) - kingShield(false);

		// Endspiel mit großem Vorteil: gegnerischen König an den Rand treiben, eigenen heranführen
		int diff = whiteMaterial - blackMaterial;
		if (Math.abs(diff) >= 300) {
			boolean strongWhite = diff > 0;
			int weakKing = kings[strongWhite ? 1 : 0], strongKing = kings[strongWhite ? 0 : 1];
			int wf = weakKing & 7, wr = weakKing >> 3;
			int centerDist = Math.max(3 - wf, wf - 4) + Math.max(3 - wr, wr - 4);
			int kingDist = Math.abs(wf - (strongKing & 7)) + Math.abs(wr - (strongKing >> 3));
			int mop = centerDist * 12 + (14 - kingDist) * 5;
			eg += strongWhite ? mop : -mop;
		}

		if (phase > 24) phase = 24;
		int score = (mg * phase + eg * (24 - phase)) / 24;
		score += whiteToMove ? 10 : -10; // wer am Zug ist, hat einen kleinen Vorteil
		return whiteToMove ? score : -score;
	}

	private int kingShield(boolean white) {
		int k = kings[white ? 0 : 1];
		int f = k & 7, r = k >> 3;
		if (white ? r > 1 : r < 6) return -15; // König hat die Grundreihe verlassen
		int pawn = white ? PAWN : PAWN | BLACK;
		int dir = white ? 8 : -8;
		int bonus = 0;
		for (int df = -1; df <= 1; df++) {
			int ff = f + df;
			if (ff < 0 || ff > 7) continue;
			int s1 = k + dir + df;
			if (s1 >= 0 && s1 < 64 && board[s1] == pawn) bonus += 12;
			else if (s1 + dir >= 0 && s1 + dir < 64 && board[s1 + dir] == pawn) bonus += 6;
			else bonus -= 10;
		}
		return bonus;
	}
}
