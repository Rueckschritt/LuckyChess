package de.luckychess.board;

import de.luckychess.text.Texts;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import de.luckychess.bot.BotChat;
import de.luckychess.bot.BotMonsters;
import de.luckychess.bot.BotThinker;
import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.ai.BotLevel;
import net.minecraft.util.RandomSource;
import de.luckychess.chess.ChessGame;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * Gemeinsame Server-Logik für großes und kleines Brett: Team-Menü,
 * Nachrichten und Sounds nach Zügen.
 */
public final class ChessService {
	private ChessService() {}

	/** Spieler im Umkreis, die Nachrichten zu einem Brett bekommen. */
	private static final double AUDIENCE_RADIUS = 24;

	/** Beide Spieler + alle Zuschauer in der Nähe. */
	public static List<ServerPlayer> audience(ServerLevel level, ChessGame game, Vec3 center) {
		List<ServerPlayer> out = new ArrayList<>();
		for (ServerPlayer p : level.players()) {
			if (game.isPlayer(p.getUUID()) || p.position().distanceToSqr(center) < AUDIENCE_RADIUS * AUDIENCE_RADIUS) out.add(p);
		}
		// Spieler, die gerade woanders sind, bekommen trotzdem die Nachricht
		for (UUID id : new UUID[]{game.white(), game.black()}) {
			if (id == null) continue;
			ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
			if (p != null && !out.contains(p)) out.add(p);
		}
		return out;
	}

	public static void chat(ServerLevel level, ChessGame game, Vec3 center, Component msg) {
		for (ServerPlayer p : audience(level, game, center)) p.sendSystemMessage(msg);
	}

	public static void actionbar(ServerPlayer player, Component msg, ChatFormatting color) {
		player.sendOverlayMessage(msg.copy().withStyle(color));
	}

	/** Zeigt beiden Spielern in der Actionbar, wer am Zug ist. */
	public static void announceTurn(ServerLevel level, ChessGame game) {
		if (game.phase() != ChessGame.Phase.RUNNING) return;
		for (UUID id : new UUID[]{game.white(), game.black()}) {
			if (id == null) continue;
			ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
			if (p == null) continue;
			boolean mine = game.isTurnOf(id);
			actionbar(p, mine ? Texts.t("status.your_turn", game.statusLine()) : game.statusLine(), mine ? ChatFormatting.GREEN : ChatFormatting.GRAY);
		}
	}

	public static MutableComponent prefix() {
		return Texts.t("prefix").append(" ").withStyle(ChatFormatting.GOLD);
	}

	/** Nachrichten und Sounds nach einem erfolgreichen Zug. */
	public static void afterMove(ServerLevel level, ChessGame game, ChessGame.MoveOutcome out, Vec3 center) {
		boolean capture = out.capturedSquare() >= 0;
		level.playSound(null, center.x, center.y, center.z,
				capture ? SoundEvents.ARMOR_STAND_BREAK : SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0f, capture ? 1.0f : 1.3f);

		if (game.phase() == ChessGame.Phase.ENDED) {
			chat(level, game, center, prefix().append(game.result().copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
			BotChat.afterMove(level, game, out, center);
			level.playSound(null, center.x, center.y, center.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.0f, 1.0f);
			for (UUID id : new UUID[]{game.white(), game.black()}) {
				ServerPlayer p = id == null ? null : level.getServer().getPlayerList().getPlayer(id);
				if (p != null) actionbar(p, game.result(), ChatFormatting.GOLD);
			}
			return;
		}
		if (out.status() == ChessBoard.Status.CHECK) {
			chat(level, game, center, prefix().append(Texts.t("chat.check").append(" ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
					.append(Texts.t("chat.in_check", ChessGame.colorName(game.board().whiteToMove())).withStyle(ChatFormatting.RED)));
			level.playSound(null, center.x, center.y, center.z, SoundEvents.NOTE_BLOCK_BELL, SoundSource.BLOCKS, 1.0f, 1.2f);
		}
		BotChat.afterMove(level, game, out, center);
		announceTurn(level, game);
	}

	/** So viel schlechter (Centipawns) muss der Bot stehen, damit er Remis annimmt. */
	private static final int DRAW_ACCEPT_MARGIN = 200;

	/**
	 * "Gegen Bot spielen" (großes und kleines Brett).
	 *
	 * @param color Payloads.COLOR_WHITE / COLOR_BLACK / COLOR_RANDOM
	 * @return true, wenn ein neues Spiel gestartet wurde
	 */
	public static boolean startBotGame(ServerPlayer player, ServerLevel level, ChessGame game, BotLevel bot, int color, Vec3 center) {
		boolean white = switch (color) {
			case Payloads.COLOR_WHITE -> true;
			case Payloads.COLOR_BLACK -> false;
			default -> RandomSource.create().nextBoolean();
		};
		switch (game.startBotGame(player.getUUID(), player.getPlainTextName(), bot, white)) {
			case STARTED -> {
				chat(level, game, center, prefix().append(Texts.t("chat.bot_game", player.getPlainTextName(),
						BotMonsters.title(bot).withStyle(BotMonsters.color(bot)), ChessGame.colorName(white)).withStyle(ChatFormatting.YELLOW)));
				level.playSound(null, center.x, center.y, center.z, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.0f);
				BotChat.say(level, game, center, BotChat.Event.START);
				announceTurn(level, game);
				return true;
			}
			case RUNNING -> actionbar(player, Texts.t("msg.running"), ChatFormatting.RED);
			case TAKEN -> actionbar(player, Texts.t("msg.bot_taken"), ChatFormatting.RED);
		}
		return false;
	}

	/** Schickt das Team-Menü an einen Spieler. */
	public static void openMenu(ServerPlayer player, BoardRef ref, ChessGame game) {
		ServerPlayNetworking.send(player, new Payloads.OpenMenu(ref, game.toTag()));
	}

	/**
	 * Führt einen Knopf aus dem Team-Menü aus.
	 *
	 * @return true, wenn sich das Spiel verändert hat
	 */
	public static boolean handleMenuAction(ServerPlayer player, ServerLevel level, ChessGame game, int action, Vec3 center) {
		UUID id = player.getUUID();
		String name = player.getPlainTextName();
		switch (action) {
			case Payloads.ACTION_JOIN_WHITE, Payloads.ACTION_JOIN_BLACK -> {
				boolean white = action == Payloads.ACTION_JOIN_WHITE;
				switch (game.join(white, id, name)) {
					case JOINED -> {
						chat(level, game, center, prefix().append(Texts.t("chat.joined", name, ChessGame.colorName(white))
								.withStyle(ChatFormatting.YELLOW)));
						if (game.phase() == ChessGame.Phase.RUNNING) {
							chat(level, game, center, prefix().append(Texts.t("chat.start")
									.withStyle(ChatFormatting.GREEN)));
							level.playSound(null, center.x, center.y, center.z, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.0f);
							announceTurn(level, game);
						} else {
							actionbar(player, Texts.t("msg.wait_opponent"), ChatFormatting.YELLOW);
						}
						return true;
					}
					case ALREADY -> actionbar(player, Texts.t("msg.already", ChessGame.colorName(white)), ChatFormatting.GRAY);
					case TAKEN -> actionbar(player, Texts.t("msg.taken", ChessGame.colorName(white)), ChatFormatting.RED);
					case RUNNING -> actionbar(player, Texts.t("msg.running"), ChatFormatting.RED);
				}
				return false;
			}
			case Payloads.ACTION_LEAVE -> {
				if (game.leave(id)) {
					chat(level, game, center, prefix().append(Texts.t("chat.left", name).withStyle(ChatFormatting.GRAY)));
					return true;
				}
				return false;
			}
			case Payloads.ACTION_RESIGN -> {
				if (game.resign(id)) {
					chat(level, game, center, prefix().append(game.result().copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
					level.playSound(null, center.x, center.y, center.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.0f, 0.8f);
					BotChat.gameOver(level, game, center);
					return true;
				}
				return false;
			}
			case Payloads.ACTION_OFFER_DRAW -> {
				switch (game.offerDraw(id)) {
					case OFFERED -> {
						chat(level, game, center, prefix().append(Texts.t("chat.draw_offered", name).withStyle(ChatFormatting.AQUA)));
						BotLevel bot = game.bot();
						if (bot != null) {
							// Der Bot nimmt nur an, wenn er deutlich schlechter steht
							int score = BotThinker.quickScore(game.board(), game.botWhite());
							if (game.answerDrawAsBot(score <= -DRAW_ACCEPT_MARGIN)) {
								chat(level, game, center, prefix().append(game.result().copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
								level.playSound(null, center.x, center.y, center.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.0f, 1.0f);
								BotChat.gameOver(level, game, center);
							} else {
								chat(level, game, center, prefix().append(Texts.t("chat.bot_declines", BotMonsters.name(bot)).withStyle(ChatFormatting.GRAY)));
								BotChat.say(level, game, center, BotChat.Event.DECLINE);
							}
						}
						return true;
					}
					case ACCEPTED -> {
						chat(level, game, center, prefix().append(game.result().copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
						level.playSound(null, center.x, center.y, center.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.0f, 1.0f);
						return true;
					}
					case ALREADY -> actionbar(player, Texts.t("msg.draw_already"), ChatFormatting.GRAY);
					case INVALID -> actionbar(player, Texts.t("msg.draw_invalid"), ChatFormatting.RED);
				}
				return false;
			}
			case Payloads.ACTION_RESTART -> {
				// Neu starten dürfen die beiden Spieler – oder jeder, solange niemand spielt
				boolean nobody = game.white() == null && game.black() == null;
				if (!game.isPlayer(id) && !nobody) {
					actionbar(player, Texts.t("msg.restart_denied"), ChatFormatting.RED);
					return false;
				}
				game.restart();
				chat(level, game, center, prefix().append(Texts.t("chat.restarted", name).withStyle(ChatFormatting.YELLOW)));
				level.playSound(null, center.x, center.y, center.z, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.4f);
				if (game.bot() != null && game.phase() == ChessGame.Phase.RUNNING) BotChat.say(level, game, center, BotChat.Event.START);
				announceTurn(level, game);
				return true;
			}
			default -> {
				return false;
			}
		}
	}
}
