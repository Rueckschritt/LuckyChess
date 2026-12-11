package de.luckychess.chess.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.Move;

/** Tests der Bot-KI – laufen ohne Minecraft ({@code gradlew test}). */
class ChessEngineTest {
	/** Mittelspiel-Stellungen mit vielen Möglichkeiten. */
	private static final String[] POSITIONS = {
			"r1bq1rk1/pp2bppp/2n1pn2/3p4/2PP4/2N1PN2/PP1B1PPP/R2QKB1R w KQ - 0 8",
			"r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
			"r2q1rk1/pb1nbppp/1p2pn2/2pp4/2PP4/1PN1PN2/PB2BPPP/R2Q1RK1 b - - 3 10",
	};

	@Test
	void moveGenerationMatchesKnownPerftNumbers() {
		ChessEngine e = new ChessEngine();
		assertEquals(197281, e.perft(ChessBoard.start(), 4));
		assertEquals(97862, e.perft(ChessBoard.fromFen(POSITIONS[1]), 3));
		assertEquals(674624, e.perft(ChessBoard.fromFen("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1"), 5));
		assertEquals(422333, e.perft(ChessBoard.fromFen("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1"), 4));
	}

	@Test
	void everyBotOnlyPlaysLegalMoves() {
		Random rnd = new Random(42);
		ChessEngine e = new ChessEngine();
		for (BotLevel level : BotLevel.values()) {
			for (int i = 0; i < 25; i++) {
				ChessBoard b = randomPosition(rnd, 4 + rnd.nextInt(40));
				if (b.legalMoves().isEmpty()) continue;
				ChessEngine.Result r = e.chooseMove(b, List.of(), level, 40, rnd, null);
				assertNotNull(r, "kein Zug in " + b.toFen());
				Move m = r.move();
				assertTrue(b.legalMoves().contains(m), level + " spielt illegal " + m + " in " + b.toFen());
			}
		}
	}

	@Test
	void finishedPositionsHaveNoMove() {
		ChessEngine e = new ChessEngine();
		// Schachmatt (Schäfermatt) und Patt
		assertEquals(null, e.chooseMove(ChessBoard.fromFen("r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4"),
				List.of(), BotLevel.WITHER, 100, new Random(1), null));
		assertEquals(null, e.chooseMove(ChessBoard.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"),
				List.of(), BotLevel.WITHER, 100, new Random(1), null));
	}

	@Test
	void botsFindMateInOneAndPromote() {
		ChessEngine e = new ChessEngine();
		for (BotLevel level : new BotLevel[]{BotLevel.CREEPER, BotLevel.ENDERMAN, BotLevel.WITHER}) {
			ChessEngine.Result r = e.chooseMove(ChessBoard.fromFen("6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1"), List.of(), level, 300, new Random(1), null);
			assertEquals("d1d8", r.move().toString(), level + " übersieht Matt in 1");
		}
		ChessEngine.Result r = e.chooseMove(ChessBoard.fromFen("8/4P1k1/8/8/8/8/8/4K3 w - - 0 1"), List.of(), BotLevel.WITHER, 300, new Random(1), null);
		assertEquals("e7e8q", r.move().toString());
	}

	@Test
	void manyBotVersusBotGamesWithoutCrash() {
		Random rnd = new Random(7);
		BotLevel[] all = BotLevel.values();
		int games = 40;
		for (int g = 0; g < games; g++) {
			BotLevel w = all[rnd.nextInt(all.length)], b = all[rnd.nextInt(all.length)];
			play(w, b, 15, 15, 300, rnd); // wirft bei illegalen Zügen oder Fehlern
		}
	}

	@Test
	void witherAlmostAlwaysBeatsZombie() {
		Random rnd = new Random(11);
		int wins = 0, losses = 0;
		for (int g = 0; g < 10; g++) {
			boolean witherWhite = g % 2 == 0;
			int res = witherWhite ? play(BotLevel.WITHER, BotLevel.ZOMBIE, 120, 120, 400, rnd)
					: -play(BotLevel.ZOMBIE, BotLevel.WITHER, 120, 120, 400, rnd);
			if (res > 0) wins++;
			if (res < 0) losses++;
		}
		assertEquals(0, losses, "Zombie hat den Wither geschlagen");
		assertTrue(wins >= 9, "Wither gewinnt nur " + wins + " von 10");
	}

	@Test
	void timeLimitIsRespected() {
		ChessEngine e = new ChessEngine();
		Random rnd = new Random(3);
		for (BotLevel level : BotLevel.values()) {
			for (String fen : POSITIONS) {
				long t0 = System.nanoTime();
				ChessEngine.Result r = e.chooseMove(ChessBoard.fromFen(fen), List.of(), level, 0, rnd, null);
				long ms = (System.nanoTime() - t0) / 1_000_000L;
				assertNotNull(r);
				assertTrue(ms <= level.timeMs() + 100, level + " brauchte " + ms + " ms (Limit " + level.timeMs() + ")");
			}
		}
	}

	@Test
	void cancelStopsTheSearchQuickly() throws Exception {
		ChessEngine e = new ChessEngine();
		AtomicBoolean cancel = new AtomicBoolean();
		Thread stopper = new Thread(() -> {
			try {
				Thread.sleep(100);
			} catch (InterruptedException ignored) {
			}
			cancel.set(true);
		});
		stopper.start();
		long t0 = System.nanoTime();
		e.chooseMove(ChessBoard.fromFen(POSITIONS[0]), List.of(), BotLevel.WITHER, 0, new Random(1), cancel);
		long ms = (System.nanoTime() - t0) / 1_000_000L;
		stopper.join();
		assertTrue(ms < 400, "Abbruch dauerte " + ms + " ms");
	}

	@Test
	void levelsAreClearlyDifferent() {
		// Jede Stufe schlägt die schwächere deutlich (kurze Bedenkzeit, damit der Test schnell bleibt)
		Random rnd = new Random(5);
		BotLevel[] all = {BotLevel.ZOMBIE, BotLevel.SKELETON, BotLevel.CREEPER};
		for (int i = 0; i + 1 < all.length; i++) {
			int score = 0;
			for (int g = 0; g < 6; g++) {
				score += g % 2 == 0 ? play(all[i + 1], all[i], 60, 60, 300, rnd) : -play(all[i], all[i + 1], 60, 60, 300, rnd);
			}
			assertTrue(score >= 4, all[i + 1] + " ist nicht deutlich stärker als " + all[i] + " (" + score + ")");
		}
	}

	// ------------------------------------------------------------------

	/** Spielt eine Partie: 1 = Weiß gewinnt, -1 = Schwarz, 0 = Remis. Prüft jeden Zug auf Legalität. */
	private static int play(BotLevel white, BotLevel black, long tw, long tb, int maxPlies, Random rnd) {
		ChessEngine ew = new ChessEngine(), eb = new ChessEngine();
		ChessBoard pos = ChessBoard.start();
		List<String> hist = new ArrayList<>();
		hist.add(pos.positionKey());
		Map<String, Integer> seen = new HashMap<>();
		seen.merge(pos.positionKey(), 1, Integer::sum);
		for (int ply = 0; ply < maxPlies; ply++) {
			boolean wt = pos.whiteToMove();
			ChessEngine.Result r = (wt ? ew : eb).chooseMove(pos, hist, wt ? white : black, wt ? tw : tb, rnd, null);
			assertNotNull(r, "kein Zug, obwohl das Spiel läuft: " + pos.toFen());
			Move m = r.move();
			assertTrue(pos.legalMoves().contains(m), "illegaler Zug " + m + " in " + pos.toFen());
			pos.applyUnchecked(m);
			if (pos.halfmoveClock() == 0) hist.clear();
			hist.add(pos.positionKey());
			if (seen.merge(pos.positionKey(), 1, Integer::sum) >= 3) return 0;
			ChessBoard.Status st = pos.status();
			if (st == ChessBoard.Status.CHECKMATE) return wt ? 1 : -1;
			if (st != ChessBoard.Status.ONGOING && st != ChessBoard.Status.CHECK) return 0;
		}
		return 0;
	}

	private static ChessBoard randomPosition(Random rnd, int plies) {
		ChessBoard b = ChessBoard.start();
		for (int i = 0; i < plies; i++) {
			List<Move> moves = b.legalMoves();
			if (moves.isEmpty()) break;
			b.applyUnchecked(moves.get(rnd.nextInt(moves.size())));
		}
		return b;
	}
}
