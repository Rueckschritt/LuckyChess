package de.luckychess.bot;

import java.util.concurrent.ThreadLocalRandom;

import de.luckychess.board.ChessService;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.text.Texts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Sprüche der Monster im Chat (kurz, lustig, kindgerecht – in en_us/de_de übersetzt). */
public final class BotChat {
	private BotChat() {}

	/** Anzahl Varianten je Anlass (Schlüssel bot.<monster>.<anlass>.<n>). */
	private static final int VARIANTS = 2;

	public enum Event {
		START("start"), CHECK("check"), CAPTURE("capture"), WIN("win"), LOSE("lose"), DRAW("draw"), DECLINE("decline");

		final String key;

		Event(String key) {
			this.key = key;
		}
	}

	/** Das Monster sagt etwas (Chat an Spieler und Zuschauer) und macht sein typisches Geräusch. */
	public static void say(ServerLevel level, ChessGame game, Vec3 where, Event event) {
		BotLevel bot = game.bot();
		if (bot == null) return;
		int n = 1 + ThreadLocalRandom.current().nextInt(VARIANTS);
		Component line = Texts.t("bot.say", BotMonsters.name(bot).withStyle(BotMonsters.color(bot)),
				Texts.t("bot." + bot.id() + "." + event.key + "." + n).withStyle(ChatFormatting.WHITE));
		ChessService.chat(level, game, where, line);
		level.playSound(null, where.x, where.y, where.z, BotMonsters.voice(bot), SoundSource.HOSTILE,
				bot == BotLevel.CREEPER ? 0.6f : 0.9f, 1.0f);
	}

	/**
	 * Nach jedem Zug in einem Bot-Spiel: passender Spruch (Schach, Schlagen, Sieg,
	 * Niederlage, Remis). Zählt außerdem Siege gegen Monster für die Statistik.
	 */
	public static void afterMove(ServerLevel level, ChessGame game, ChessGame.MoveOutcome out, Vec3 where) {
		BotLevel bot = game.bot();
		if (bot == null) return;
		boolean moverWhite = !game.board().whiteToMove();
		boolean botMoved = moverWhite == game.botWhite();
		if (game.phase() == ChessGame.Phase.ENDED) {
			gameOver(level, game, where);
			return;
		}
		if (!botMoved) return;
		if (out.status() == de.luckychess.chess.ChessBoard.Status.CHECK) {
			say(level, game, where, Event.CHECK);
		} else if (out.capturedSquare() >= 0 && ThreadLocalRandom.current().nextInt(100) < 60) {
			say(level, game, where, Event.CAPTURE);
		}
	}

	/** Spiel ist vorbei (Matt, Aufgabe, Remis): Spruch + Statistik. */
	public static void gameOver(ServerLevel level, ChessGame game, Vec3 where) {
		BotLevel bot = game.bot();
		if (bot == null || game.phase() != ChessGame.Phase.ENDED) return;
		int botResult = game.outcomeFor(game.botWhite());
		say(level, game, where, botResult > 0 ? Event.WIN : botResult < 0 ? Event.LOSE : Event.DRAW);
		if (botResult < 0 && game.human() != null) BotStats.recordWin(level.getServer(), game.human(), bot);
	}
}
