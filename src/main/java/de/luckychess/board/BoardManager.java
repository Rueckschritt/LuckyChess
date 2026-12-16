package de.luckychess.board;

import de.luckychess.text.Texts;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.chess.Piece;
import de.luckychess.bot.BotChat;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.entity.BotMonsterEntity;
import de.luckychess.entity.ChessPieceEntity;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import de.luckychess.registry.ModRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Server-Logik für die großen Beton-Schachbretter: Erkennen, Figuren erzeugen,
 * Klicks auswerten, Züge animieren, Zerstörung erkennen.
 */
public final class BoardManager {
	private BoardManager() {}

	/** Maximale Entfernung zum Brett für Aktionen aus Menüs. */
	private static final double MAX_DISTANCE = 20;

	/** Spieler in diesem Umkreis bekommen den Brett-Zustand für die Feld-Markierungen. */
	private static final double WATCH_RANGE = 64;

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(BoardManager::tick);

		// Rechtsklick auf einen Block eines Brettes
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
			BigBoard board = BoardStorage.get(serverLevel).boardAt(hit.getBlockPos());
			if (board == null) return InteractionResult.PASS;
			if (hand == InteractionHand.MAIN_HAND) onSquareClicked(sp, serverLevel, board, board.squareAt(hit.getBlockPos()));
			// SUCCESS verhindert, dass versehentlich Blöcke auf das Brett gesetzt werden
			return InteractionResult.SUCCESS;
		});

		// Block abgebaut -> Brett sofort entfernen
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel) {
				BigBoard board = BoardStorage.get(serverLevel).boardAt(pos);
				if (board != null) destroy(serverLevel, board);
			}
		});
	}

	// ======================================================================
	// Erkennen eines neuen Brettes
	// ======================================================================

	/**
	 * Wird nach jedem gesetzten Block aufgerufen (siehe BlockItemMixin). Sucht ein
	 * vollständiges 8x8-Schachmuster, in dem der neue Block liegt.
	 */
	public static void onBlockPlaced(ServerLevel level, BlockPos placed, Player placer) {
		if (BoardMaterial.of(level.getBlockState(placed).getBlock()) == null) return;
		BoardStorage storage = BoardStorage.get(level);
		if (storage.boardAt(placed) != null) return;

		int y = placed.getY();
		for (int ox = 0; ox < 8; ox++) {
			for (int oz = 0; oz < 8; oz++) {
				int minX = placed.getX() - ox, minZ = placed.getZ() - oz;
				if (!isCheckerboard(level, minX, y, minZ)) continue;
				boolean overlap = false;
				for (BigBoard b : storage.boards()) overlap |= b.overlaps(minX, y, minZ);
				if (overlap) continue;
				createBoard(level, storage, minX, y, minZ, placer);
				return;
			}
		}
	}

	/** Sind die 8x8 Blöcke ab (minX, y, minZ) abwechselnd aus zwei Farben desselben Materials? */
	private static boolean isCheckerboard(ServerLevel level, int minX, int y, int minZ) {
		Block first = level.getBlockState(new BlockPos(minX, y, minZ)).getBlock();
		Block second = level.getBlockState(new BlockPos(minX + 1, y, minZ)).getBlock();
		if (!BoardMaterial.canPair(first, second)) return false;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				BlockState s = level.getBlockState(m.set(minX + i, y, minZ + j));
				if (!s.is((i + j) % 2 == 0 ? first : second)) return false;
			}
		}
		return true;
	}

	private static void createBoard(ServerLevel level, BoardStorage storage, int minX, int y, int minZ, Player placer) {
		// Weiß kommt auf die Seite, die dem Spieler am nächsten liegt, der den letzten Block
		// gesetzt hat. Das Feld links vorne aus Sicht von Weiß ist a1, und dessen Farbe gilt
		// als "dunkel" – egal welche es ist. Nur beim klassischen Brett aus schwarzem und
		// weißem Beton bleibt es bei den zwei Seiten, bei denen a1 wirklich schwarz ist.
		BigBoard best = null;
		double bestDist = Double.MAX_VALUE;
		for (Direction rank : Direction.Plane.HORIZONTAL) {
			Direction file = rank.getClockWise();
			int ax = (file.getStepX() > 0 || rank.getStepX() > 0) ? minX : minX + 7;
			int az = (file.getStepZ() > 0 || rank.getStepZ() > 0) ? minZ : minZ + 7;
			BlockPos a1 = new BlockPos(ax, y, az);
			Block dark = level.getBlockState(a1).getBlock();
			Block light = level.getBlockState(a1.relative(file)).getBlock();
			if (dark == Blocks.CONCRETE.white() && light == Blocks.CONCRETE.black()) continue;
			BigBoard candidate = new BigBoard(a1, file, rank, dark, light, new ChessGame());
			// Mitte der weißen Grundlinie, einen Block außerhalb
			Vec3 whiteSide = Vec3.atCenterOf(a1).add(file.getStepX() * 3.5 - rank.getStepX(), 0, file.getStepZ() * 3.5 - rank.getStepZ());
			double d = placer == null ? 0 : placer.position().distanceToSqr(whiteSide);
			if (d < bestDist) {
				bestDist = d;
				best = candidate;
			}
		}
		if (best == null) return;
		storage.add(best);
		reconcile(level, best);
		updateWatchers(level, best);

		// Effekte: Partikel über dem ganzen Brett und ein Sound
		Vec3 c = best.center();
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y + 0.2, c.z, 120, 2.6, 0.3, 2.6, 0.0);
		level.sendParticles(ParticleTypes.ENCHANT, c.x, c.y + 1.0, c.z, 200, 3.0, 0.8, 3.0, 0.5);
		level.playSound(null, c.x, c.y, c.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
		level.playSound(null, c.x, c.y, c.z, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.8f, 1.2f);
		ChessService.chat(level, best.game(), c, ChessService.prefix()
				.append(Texts.t("chat.board_detected")
						.withStyle(ChatFormatting.GREEN)));
	}

	/** Entfernt ein Brett samt Figuren (Block abgebaut). */
	public static void destroy(ServerLevel level, BigBoard board) {
		if (board.isRemoved()) return;
		board.markRemoved();
		BoardStorage.get(level).remove(board);
		for (UUID id : board.watchers) {
			ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
			if (p != null) ServerPlayNetworking.send(p, new Payloads.BigBoardRemove(board.origin()));
		}
		board.watchers.clear();
		board.brain.cancel();
		if (board.monster != null && !board.monster.isRemoved()) board.monster.leave(0);
		board.monster = null;
		for (int sq = 0; sq < 64; sq++) {
			ChessPieceEntity e = board.pieces[sq];
			if (e != null && !e.isRemoved()) {
				level.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 0.6, e.getZ(), 8, 0.2, 0.4, 0.2, 0.02);
				e.discard();
			}
			board.pieces[sq] = null;
		}
		Vec3 c = board.center();
		level.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0f, 0.8f);
		ChessService.chat(level, board.game(), c, ChessService.prefix()
				.append(Texts.t("chat.board_destroyed").withStyle(ChatFormatting.RED)));
	}

	// ======================================================================
	// Figuren-Entities mit dem Spielstand abgleichen
	// ======================================================================

	/**
	 * Sorgt dafür, dass auf jedem Feld genau die richtige Figur steht: fehlende
	 * werden erzeugt, falsche entfernt. Laufende Animationen bleiben unberührt.
	 */
	public static void reconcile(ServerLevel level, BigBoard board) {
		if (board.isRemoved() || !board.isLoaded(level)) return;
		reconcileMonster(level, board);
		ChessBoard pos = board.game().board();
		for (int sq = 0; sq < 64; sq++) {
			ChessPieceEntity e = board.pieces[sq];
			if (e != null && (e.isRemoved() || e.isDying() || e.square() != sq)) {
				if (!e.isRemoved() && !e.isDying()) e.discard();
				board.pieces[sq] = null;
				e = null;
			}
			int want = pos.get(sq);
			if (want == Piece.EMPTY) {
				if (e != null) {
					e.discard();
					board.pieces[sq] = null;
				}
				continue;
			}
			if (e != null && e.targetPiece() == want) continue;
			if (e != null) e.discard();

			ChessPieceEntity n = ModRegistry.CHESS_PIECE.create(level, EntitySpawnReason.TRIGGERED);
			if (n == null) continue;
			Vec3 spot = board.pieceSpot(sq);
			float yaw = board.yawFor(Piece.isWhite(want));
			n.snapTo(spot.x, spot.y, spot.z, yaw, 0f);
			n.setYHeadRot(yaw);
			n.setPiece(want);
			n.link(board, sq);
			level.addFreshEntity(n);
			board.pieces[sq] = n;
		}
	}

	/**
	 * Das Monster steht nur während eines laufenden Bot-Spiels hinter dem Brett.
	 * Nach Spielende winkt es noch kurz und verschwindet dann.
	 */
	private static void reconcileMonster(ServerLevel level, BigBoard board) {
		ChessGame game = board.game();
		BotLevel bot = game.bot();
		boolean want = bot != null && game.phase() == ChessGame.Phase.RUNNING;
		BotMonsterEntity mon = board.monster;
		if (mon != null && (mon.isRemoved() || mon.isLeaving())) {
			board.monster = mon = null;
		}
		if (mon != null && (!want || mon.kind() != bot)) {
			mon.leave(game.phase() == ChessGame.Phase.ENDED ? 60 : 0);
			board.monster = mon = null;
		}
		if (!want) return;
		Vec3 spot = board.monsterSpot(game.botWhite());
		float yaw = board.yawFor(game.botWhite());
		if (mon != null) {
			if (mon.position().distanceToSqr(spot) > 0.01) {
				mon.snapTo(spot.x, spot.y, spot.z, yaw, 0f);
			}
			return;
		}
		BotMonsterEntity n = ModRegistry.BOT_MONSTER.create(level, EntitySpawnReason.TRIGGERED);
		if (n == null) return;
		n.snapTo(spot.x, spot.y, spot.z, yaw, 0f);
		n.setYHeadRot(yaw);
		n.setKind(bot);
		n.link(board);
		level.addFreshEntity(n);
		board.monster = n;
		level.sendParticles(ParticleTypes.POOF, spot.x, spot.y + 1, spot.z, 25, 0.4, 0.8, 0.4, 0.02);
	}

	/** "Gegen Bot spielen" am großen Brett. */
	public static void onStartBot(ServerPlayer player, BoardRef ref, BotLevel bot, int color) {
		ServerLevel level = (ServerLevel) player.level();
		BigBoard board = findForPlayer(player, ref);
		if (board == null) return;
		if (ChessService.startBotGame(player, level, board.game(), bot, color, board.center())) {
			board.selected.clear();
			board.pendingPromotion.clear();
			BoardStorage.get(level).setDirty();
			reconcile(level, board);
			markChanged(board);
		}
	}

	// ======================================================================
	// Klicks
	// ======================================================================

	/** Rechtsklick auf eine Figur. */
	public static void onPieceClicked(ServerPlayer player, ChessPieceEntity piece) {
		BigBoard board = piece.board();
		if (board == null || board.isRemoved() || piece.isDying() || piece.square() < 0) return;
		onSquareClicked(player, (ServerLevel) player.level(), board, piece.square());
	}

	/** Rechtsklick auf ein Feld (Block oder Figur darauf). */
	public static void onSquareClicked(ServerPlayer player, ServerLevel level, BigBoard board, int sq) {
		ChessGame game = board.game();
		UUID id = player.getUUID();
		BoardRef ref = new BoardRef(board.origin(), false);

		// Schleichen, nicht im Team oder kein laufendes Spiel -> Team-Menü
		if (player.isShiftKeyDown() || !game.isPlayer(id) || game.phase() != ChessGame.Phase.RUNNING) {
			ChessService.openMenu(player, ref, game);
			return;
		}
		if (board.pendingPromotion.containsKey(id)) {
			ServerPlayNetworking.send(player, new Payloads.OpenPromotion(ref, game.board().whiteToMove()));
			return;
		}
		if (!game.isTurnOf(id)) {
			ChessService.actionbar(player, Texts.t("msg.wait_turn", ChessGame.colorName(game.board().whiteToMove())), ChatFormatting.RED);
			return;
		}
		if (sq < 0) return;

		boolean whiteTurn = game.board().whiteToMove();
		Integer sel = board.selected.get(id);

		// Eigene Figur angeklickt -> auswählen (nochmal klicken = abwählen)
		if (board.hasOwnPiece(sq, whiteTurn)) {
			if (sel != null && sel == sq) {
				board.selected.remove(id);
				syncTo(board, player);
				ChessService.actionbar(player, Texts.t("msg.deselected"), ChatFormatting.GRAY);
				return;
			}
			List<Move> moves = game.board().legalMovesFrom(sq);
			if (moves.isEmpty()) {
				ChessService.actionbar(player, Texts.t("msg.cannot_move", Texts.piece(Piece.type(game.board().get(sq))), Move.name(sq)), ChatFormatting.RED);
				if (board.selected.remove(id) != null) syncTo(board, player);
				return;
			}
			board.selected.put(id, sq);
			syncTo(board, player);
			Vec3 s = board.pieceSpot(sq);
			level.playSound(null, s.x, s.y, s.z, SoundEvents.UI_BUTTON_CLICK, SoundSource.PLAYERS, 0.4f, 1.6f);
			ChessService.actionbar(player, Texts.t("msg.selected", Texts.piece(Piece.type(game.board().get(sq))), Move.name(sq)), ChatFormatting.GREEN);
			return;
		}
		if (sel == null) {
			ChessService.actionbar(player, Texts.t("msg.select_first"), ChatFormatting.YELLOW);
			return;
		}
		if (game.board().findLegal(sel, sq, 0) == null) {
			ChessService.actionbar(player, Texts.t("error.illegal_move"), ChatFormatting.RED);
			Vec3 s = board.pieceSpot(sq);
			level.playSound(null, s.x, s.y, s.z, SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.5f, 1.0f);
			return;
		}
		if (game.board().isPromotion(sel, sq)) {
			board.pendingPromotion.put(id, new int[]{sel, sq});
			ServerPlayNetworking.send(player, new Payloads.OpenPromotion(ref, whiteTurn));
			return;
		}
		executeMove(player.getUUID(), player, level, board, sel, sq, 0);
	}

	/** Auswahl aus dem Umwandlungs-Menü. */
	public static void onPromotionChosen(ServerPlayer player, BoardRef ref, int pieceType) {
		ServerLevel level = (ServerLevel) player.level();
		BigBoard board = findForPlayer(player, ref);
		if (board == null) return;
		int[] pending = board.pendingPromotion.remove(player.getUUID());
		if (pending == null) return;
		executeMove(player.getUUID(), player, level, board, pending[0], pending[1], pieceType);
	}

	/** Knopf im Team-Menü. */
	public static void onMenuAction(ServerPlayer player, BoardRef ref, int action) {
		ServerLevel level = (ServerLevel) player.level();
		BigBoard board = findForPlayer(player, ref);
		if (board == null) return;
		if (ChessService.handleMenuAction(player, level, board.game(), action, board.center())) {
			board.selected.clear();
			board.pendingPromotion.clear();
			BoardStorage.get(level).setDirty();
			reconcile(level, board);
			markChanged(board);
		}
	}

	private static BigBoard findForPlayer(ServerPlayer player, BoardRef ref) {
		if (ref.mini()) return null;
		BigBoard board = BoardStorage.get((ServerLevel) player.level()).byOrigin(ref.pos());
		if (board == null || board.isRemoved()) return null;
		if (player.position().distanceToSqr(board.center()) > MAX_DISTANCE * MAX_DISTANCE) {
			ChessService.actionbar(player, Texts.t("msg.too_far"), ChatFormatting.RED);
			return null;
		}
		return board;
	}

	/** Zug ausführen (der Server prüft ihn in {@link ChessGame#tryMove}) und animieren. */
	private static void executeMove(UUID mover, ServerPlayer player, ServerLevel level, BigBoard board, int from, int to, int promotion) {
		ChessGame game = board.game();
		ChessGame.MoveOutcome out = game.tryMove(mover, from, to, promotion);
		if (!out.ok()) {
			if (player != null) ChessService.actionbar(player, out.error(), ChatFormatting.RED);
			return;
		}
		Move m = out.move();
		// Sprüche kommen vom Monster (falls da), sonst aus der Brettmitte
		Vec3 voice = board.monster != null ? board.monster.position().add(0, 1.5, 0) : board.center();
		board.selected.clear();
		board.pendingPromotion.clear();

		// Geschlagene Figur verschwindet, wenn die ziehende Figur ankommt
		if (out.capturedSquare() >= 0) {
			ChessPieceEntity victim = board.pieces[out.capturedSquare()];
			if (victim != null) victim.capture(ChessPieceEntity.MOVE_TICKS - 3);
			board.pieces[out.capturedSquare()] = null;
		}
		animate(board, m.from(), m.to(), game.board().get(m.to()));
		int[] rook = ChessBoard.castleRookSquares(m);
		if (rook != null) animate(board, rook[0], rook[1], game.board().get(rook[1]));

		BoardStorage.get(level).setDirty();
		reconcile(level, board);
		markChanged(board);
		ChessService.afterMove(level, game, out, voice);
	}

	/** Bot am Zug: Ergebnis aus dem Rechen-Thread abholen und ziehen. */
	private static void botTick(ServerLevel level, BigBoard board, long time) {
		ChessGame game = board.game();
		Move m = board.brain.tick(game, time);
		if (board.monster != null) board.monster.setThinking(board.brain.isThinking());
		if (m == null) return;
		BotLevel bot = game.bot();
		if (bot == null) return;
		executeMove(ChessGame.botId(bot), null, level, board, m.from(), m.to(), m.promotion());
	}

	private static void animate(BigBoard board, int from, int to, int newPiece) {
		ChessPieceEntity e = board.pieces[from];
		board.pieces[from] = null;
		if (e == null || e.isRemoved()) return;
		board.pieces[to] = e;
		e.moveTo(to, board.pieceSpot(to), newPiece);
	}

	// ======================================================================
	// Tick
	// ======================================================================

	private static void tick(ServerLevel level) {
		BoardStorage storage = BoardStorage.get(level);
		if (storage.boards().isEmpty()) return;
		long time = level.getGameTime();
		for (BigBoard board : new ArrayList<>(storage.boards())) {
			if (!board.isLoaded(level)) continue;
			// Jede Sekunde prüfen, ob noch alle Blöcke da sind (Explosionen, Kolben, …)
			if (time % 20 == 0 && !board.isIntact(level)) {
				destroy(level, board);
				continue;
			}
			// Nur zur Sicherheit (z. B. /kill): Figuren selten abgleichen – bei Zügen passiert es sofort
			if (time % 40 == 0) reconcile(level, board);
			if (time % 20 == 5) updateWatchers(level, board);
			if (board.game().bot() != null) botTick(level, board, time);
			flush(level, board);
		}
	}

	// ======================================================================
	// Zustand an die Clients (für die Feld-Markierungen)
	// ======================================================================

	/** Spielstand geändert: wird am Ende des Ticks einmal an alle Beobachter geschickt. */
	static void markChanged(BigBoard board) {
		board.syncDirty = true;
	}

	private static Payloads.BigBoardSync syncPacket(BigBoard board, CompoundTag gameTag, UUID viewer) {
		Integer sel = board.selected.get(viewer);
		return new Payloads.BigBoardSync(board.origin(), board.fileDir().get3DDataValue(), board.rankDir().get3DDataValue(),
				gameTag, sel == null ? -1 : sel);
	}

	/** Schickt einem Spieler sofort den Zustand (z. B. nach Änderung seiner Auswahl). */
	private static void syncTo(BigBoard board, ServerPlayer player) {
		if (!board.watchers.contains(player.getUUID())) return;
		ServerPlayNetworking.send(player, syncPacket(board, board.game().toTag(), player.getUUID()));
	}

	private static void flush(ServerLevel level, BigBoard board) {
		if (!board.syncDirty) return;
		board.syncDirty = false;
		CompoundTag tag = board.game().toTag();
		for (UUID id : board.watchers) {
			ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
			if (p != null) ServerPlayNetworking.send(p, syncPacket(board, tag, id));
		}
	}

	/** Wer ist in der Nähe? Neue Beobachter bekommen den Zustand, weggegangene ein "entfernen". */
	private static void updateWatchers(ServerLevel level, BigBoard board) {
		Vec3 c = board.center();
		Set<UUID> near = new HashSet<>();
		CompoundTag tag = null;
		for (ServerPlayer p : level.players()) {
			if (p.position().distanceToSqr(c) > WATCH_RANGE * WATCH_RANGE) continue;
			near.add(p.getUUID());
			if (board.watchers.add(p.getUUID())) {
				if (tag == null) tag = board.game().toTag();
				ServerPlayNetworking.send(p, syncPacket(board, tag, p.getUUID()));
			}
		}
		for (Iterator<UUID> it = board.watchers.iterator(); it.hasNext(); ) {
			UUID id = it.next();
			if (near.contains(id)) continue;
			it.remove();
			board.selected.remove(id);
			ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
			if (p != null) ServerPlayNetworking.send(p, new Payloads.BigBoardRemove(board.origin()));
		}
	}
}
