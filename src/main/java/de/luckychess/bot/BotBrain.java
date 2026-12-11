package de.luckychess.bot;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.chess.ai.BotLevel;

/**
 * Der "Kopf" eines Bots an einem Brett (nur Server, wird nicht gespeichert).
 * Startet die Suche, sobald der Bot am Zug ist, und liefert den Zug, wenn er
 * fertig ist – frühestens nach einer kurzen Denkpause, damit man das Monster
 * nachdenken sieht.
 */
public final class BotBrain {
	/** Mindestens so lange "denkt" das Monster sichtbar nach (Ticks). */
	private static final int MIN_THINK_TICKS = 16;

	private CompletableFuture<Move> future;
	private AtomicBoolean cancel;
	/** Für welche Stellung gerechnet wird (verwirft alte Ergebnisse). */
	private String forKey;
	private long readyAt;

	/** Rechnet der Bot gerade? */
	public boolean isThinking() {
		return future != null;
	}

	/**
	 * Jeden Tick auf dem Server aufrufen.
	 *
	 * @return der zu spielende Zug, sobald er fertig ist, sonst null
	 */
	public Move tick(ChessGame game, long gameTime) {
		BotLevel level = game.bot();
		if (level == null || !game.isBotTurn()) {
			cancel();
			return null;
		}
		String key = game.board().toFen() + "#" + game.moves().size();
		if (future == null || !key.equals(forKey)) {
			cancel();
			cancel = new AtomicBoolean();
			forKey = key;
			readyAt = gameTime + MIN_THINK_TICKS + ThreadLocalRandom.current().nextInt(14);
			future = BotThinker.think(game.board(), game.history(), level, cancel);
			return null;
		}
		if (!future.isDone() || gameTime < readyAt) return null;
		Move m = future.getNow(null);
		future = null;
		cancel = null;
		return m;
	}

	/** Laufende Suche abbrechen (Spiel vorbei, Brett weg, …). */
	public void cancel() {
		if (cancel != null) cancel.set(true);
		if (future != null) future.cancel(false);
		future = null;
		cancel = null;
		forKey = null;
	}
}
