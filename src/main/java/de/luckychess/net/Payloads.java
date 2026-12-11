package de.luckychess.net;

import de.luckychess.LuckyChess;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Alle Netzwerk-Pakete der Mod. */
public final class Payloads {
	private Payloads() {}

	// Aktionen aus dem Team-Menü
	public static final int ACTION_JOIN_WHITE = 0;
	public static final int ACTION_JOIN_BLACK = 1;
	public static final int ACTION_LEAVE = 2;
	public static final int ACTION_RESIGN = 3;
	public static final int ACTION_RESTART = 4;
	public static final int ACTION_OFFER_DRAW = 5;

	// ===== Server -> Client ================================================

	/** Öffnet das Team-Menü mit dem aktuellen Spielstand. */
	public record OpenMenu(BoardRef ref, CompoundTag game) implements CustomPacketPayload {
		public static final Type<OpenMenu> TYPE = new Type<>(LuckyChess.id("open_menu"));
		public static final StreamCodec<ByteBuf, OpenMenu> CODEC = StreamCodec.composite(
				BoardRef.STREAM_CODEC, OpenMenu::ref, ByteBufCodecs.COMPOUND_TAG, OpenMenu::game, OpenMenu::new);

		@Override
		public Type<OpenMenu> type() {
			return TYPE;
		}
	}

	/** Öffnet die Auswahl für die Bauernumwandlung (großes Brett). */
	public record OpenPromotion(BoardRef ref, boolean white) implements CustomPacketPayload {
		public static final Type<OpenPromotion> TYPE = new Type<>(LuckyChess.id("open_promotion"));
		public static final StreamCodec<ByteBuf, OpenPromotion> CODEC = StreamCodec.composite(
				BoardRef.STREAM_CODEC, OpenPromotion::ref, ByteBufCodecs.BOOL, OpenPromotion::white, OpenPromotion::new);

		@Override
		public Type<OpenPromotion> type() {
			return TYPE;
		}
	}

	/** Schaltet beim Client die Draufsicht auf ein Mini-Schachbrett ein. */
	public record OpenMiniView(BlockPos pos) implements CustomPacketPayload {
		public static final Type<OpenMiniView> TYPE = new Type<>(LuckyChess.id("open_mini_view"));
		public static final StreamCodec<ByteBuf, OpenMiniView> CODEC = StreamCodec.composite(
				BlockPos.STREAM_CODEC, OpenMiniView::pos, OpenMiniView::new);

		@Override
		public Type<OpenMiniView> type() {
			return TYPE;
		}
	}

	/**
	 * Zustand eines großen Brettes für Spieler in der Nähe: Lage, Spielstand und die
	 * eigene Auswahl des Empfängers. Daraus zeichnet der Client die Feld-Markierungen
	 * (keine Partikel). Wird nur bei Änderungen geschickt.
	 */
	public record BigBoardSync(BlockPos origin, int fileDir, int rankDir, CompoundTag game, int selected) implements CustomPacketPayload {
		public static final Type<BigBoardSync> TYPE = new Type<>(LuckyChess.id("big_board_sync"));
		public static final StreamCodec<ByteBuf, BigBoardSync> CODEC = StreamCodec.composite(
				BlockPos.STREAM_CODEC, BigBoardSync::origin,
				ByteBufCodecs.VAR_INT, BigBoardSync::fileDir,
				ByteBufCodecs.VAR_INT, BigBoardSync::rankDir,
				ByteBufCodecs.COMPOUND_TAG, BigBoardSync::game,
				ByteBufCodecs.VAR_INT, BigBoardSync::selected,
				BigBoardSync::new);

		@Override
		public Type<BigBoardSync> type() {
			return TYPE;
		}
	}

	/** Großes Brett ist weg oder der Spieler ist zu weit entfernt. */
	public record BigBoardRemove(BlockPos origin) implements CustomPacketPayload {
		public static final Type<BigBoardRemove> TYPE = new Type<>(LuckyChess.id("big_board_remove"));
		public static final StreamCodec<ByteBuf, BigBoardRemove> CODEC = StreamCodec.composite(
				BlockPos.STREAM_CODEC, BigBoardRemove::origin, BigBoardRemove::new);

		@Override
		public Type<BigBoardRemove> type() {
			return TYPE;
		}
	}

	/** Welche Monster der Spieler schon besiegt hat (Bit je Stufe) – für Haken/Krone in der Auswahl. */
	public record BotWins(int mask) implements CustomPacketPayload {
		public static final Type<BotWins> TYPE = new Type<>(LuckyChess.id("bot_wins"));
		public static final StreamCodec<ByteBuf, BotWins> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, BotWins::mask, BotWins::new);

		@Override
		public Type<BotWins> type() {
			return TYPE;
		}
	}

	// ===== Client -> Server ================================================

	/** Farbwahl beim Bot-Spiel. */
	public static final int COLOR_WHITE = 0;
	public static final int COLOR_BLACK = 1;
	public static final int COLOR_RANDOM = 2;

	/** "Gegen Bot spielen": Monster-Stufe 0..4 und eigene Farbe (COLOR_*). */
	public record StartBotGame(BoardRef ref, int level, int color) implements CustomPacketPayload {
		public static final Type<StartBotGame> TYPE = new Type<>(LuckyChess.id("start_bot_game"));
		public static final StreamCodec<ByteBuf, StartBotGame> CODEC = StreamCodec.composite(
				BoardRef.STREAM_CODEC, StartBotGame::ref,
				ByteBufCodecs.VAR_INT, StartBotGame::level,
				ByteBufCodecs.VAR_INT, StartBotGame::color,
				StartBotGame::new);

		@Override
		public Type<StartBotGame> type() {
			return TYPE;
		}
	}

	/** Knopf im Team-Menü gedrückt (siehe ACTION_*). */
	public record MenuAction(BoardRef ref, int action) implements CustomPacketPayload {
		public static final Type<MenuAction> TYPE = new Type<>(LuckyChess.id("menu_action"));
		public static final StreamCodec<ByteBuf, MenuAction> CODEC = StreamCodec.composite(
				BoardRef.STREAM_CODEC, MenuAction::ref, ByteBufCodecs.VAR_INT, MenuAction::action, MenuAction::new);

		@Override
		public Type<MenuAction> type() {
			return TYPE;
		}
	}

	/** Gewählte Figur für die Bauernumwandlung auf dem großen Brett. */
	public record Promote(BoardRef ref, int pieceType) implements CustomPacketPayload {
		public static final Type<Promote> TYPE = new Type<>(LuckyChess.id("promote"));
		public static final StreamCodec<ByteBuf, Promote> CODEC = StreamCodec.composite(
				BoardRef.STREAM_CODEC, Promote::ref, ByteBufCodecs.VAR_INT, Promote::pieceType, Promote::new);

		@Override
		public Type<Promote> type() {
			return TYPE;
		}
	}

	/** Zug auf dem Mini-Schachbrett (wird vom Server vollständig geprüft). */
	public record MiniMove(BlockPos pos, int from, int to, int promotion) implements CustomPacketPayload {
		public static final Type<MiniMove> TYPE = new Type<>(LuckyChess.id("mini_move"));
		public static final StreamCodec<ByteBuf, MiniMove> CODEC = StreamCodec.composite(
				BlockPos.STREAM_CODEC, MiniMove::pos,
				ByteBufCodecs.VAR_INT, MiniMove::from,
				ByteBufCodecs.VAR_INT, MiniMove::to,
				ByteBufCodecs.VAR_INT, MiniMove::promotion,
				MiniMove::new);

		@Override
		public Type<MiniMove> type() {
			return TYPE;
		}
	}
}
