package de.luckychess.bot;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import de.luckychess.LuckyChess;
import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.Move;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.chess.ai.ChessEngine;

/**
 * Rechnet die Bot-Züge in eigenen Hintergrund-Threads, damit der Server nie hängt.
 * Mehrere Bot-Spiele gleichzeitig teilen sich einen kleinen Thread-Pool; jeder Thread
 * hat seine eigene Engine. Jede Suche hat ein hartes Zeitlimit (siehe {@link BotLevel}).
 */
public final class BotThinker {
	private BotThinker() {}

	private static final int THREADS = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 1));
	private static final AtomicInteger COUNTER = new AtomicInteger();
	private static final ThreadFactory FACTORY = r -> {
		Thread t = new Thread(r, "LuckyChess-Bot-" + COUNTER.incrementAndGet());
		t.setDaemon(true); // hält den Server beim Beenden nicht auf
		t.setPriority(Thread.NORM_PRIORITY - 1);
		return t;
	};
	private static final ExecutorService POOL = Executors.newFixedThreadPool(THREADS, FACTORY);
	private static final ThreadLocal<ChessEngine> ENGINE = ThreadLocal.withInitial(ChessEngine::new);
	private static final Random RANDOM = new Random();

	/** Startet die Suche. Das Ergebnis ist null, wenn es keinen Zug gibt oder abgebrochen wurde. */
	public static CompletableFuture<Move> think(ChessBoard position, List<String> history, BotLevel level, AtomicBoolean cancel) {
		ChessBoard copy = position.copy();
		List<String> hist = List.copyOf(history);
		long seed;
		synchronized (RANDOM) {
			seed = RANDOM.nextLong();
		}
		return CompletableFuture.supplyAsync(() -> {
			if (cancel.get()) return null;
			try {
				ChessEngine.Result r = ENGINE.get().chooseMove(copy, hist, level, 0, new Random(seed), cancel);
				return r == null ? null : r.move();
			} catch (RuntimeException e) {
				LuckyChess.LOGGER.error("Bot-Suche fehlgeschlagen", e);
				// Notfall: irgendein legaler Zug, damit das Spiel weitergeht
				List<Move> legal = copy.legalMoves();
				return legal.isEmpty() ? null : legal.get(0);
			}
		}, POOL);
	}

	/** Schnelle Einschätzung (nur Server-Thread) – z. B. für Remis-Angebote. */
	private static ChessEngine quickEngine;

	public static int quickScore(ChessBoard position, boolean forWhite) {
		if (quickEngine == null) quickEngine = new ChessEngine();
		return quickEngine.quickScore(position, forWhite);
	}
}
