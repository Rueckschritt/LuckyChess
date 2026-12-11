package de.luckychess.block;

import de.luckychess.text.Texts;
import de.luckychess.board.ChessService;
import de.luckychess.bot.BotBrain;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.chess.ai.BotLevel;
import net.minecraft.world.level.Level;
import de.luckychess.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Speichert das Spiel des Mini-Schachbretts (mit der Welt gespeichert) und
 * schickt Änderungen an alle Clients in der Nähe.
 */
public class MiniChessboardBlockEntity extends BlockEntity {
	/** Maximale Entfernung für Aktionen am Mini-Brett. */
	public static final double MAX_DISTANCE = 8;

	private ChessGame game = new ChessGame();
	/** Rechnet die Züge des Bot-Gegners (nur Server). */
	private final BotBrain brain = new BotBrain();

	public MiniChessboardBlockEntity(BlockPos pos, BlockState state) {
		super(ModRegistry.MINI_CHESSBOARD_BE, pos, state);
	}

	public ChessGame game() {
		return game;
	}

	public Vec3 center() {
		return Vec3.atCenterOf(getBlockPos());
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.store("game", CompoundTag.CODEC, game.toTag());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		game = ChessGame.fromTag(input.read("game", CompoundTag.CODEC).orElseGet(CompoundTag::new));
	}

	// --- Synchronisation zum Client -----------------------------------------

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		tag.put("game", game.toTag());
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	/** Speichern + an alle Clients schicken. */
	public void sync() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}
	}

	/** Ist der Spieler nah genug für Aktionen? */
	public boolean inReach(ServerPlayer player) {
		return player.position().distanceToSqr(center()) <= MAX_DISTANCE * MAX_DISTANCE;
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		brain.cancel();
	}

	/** Server-Tick: nur im Bot-Spiel passiert etwas. */
	public static void serverTick(Level level, BlockPos pos, BlockState state, MiniChessboardBlockEntity be) {
		if (be.game.bot() == null || !(level instanceof ServerLevel serverLevel)) return;
		Move m = be.brain.tick(be.game, level.getGameTime());
		if (m == null) return;
		ChessGame.MoveOutcome out = be.game.tryMove(ChessGame.botId(be.game.bot()), m.from(), m.to(), m.promotion());
		if (!out.ok()) return;
		be.sync();
		ChessService.afterMove(serverLevel, be.game, out, be.center());
	}

	// --- Aktionen (nur Server) ----------------------------------------------

	public void onStartBot(ServerPlayer player, BotLevel bot, int color) {
		if (!inReach(player)) return;
		if (ChessService.startBotGame(player, (ServerLevel) level, game, bot, color, center())) sync();
	}

	public void onMenuAction(ServerPlayer player, int action) {
		if (!inReach(player)) return;
		if (ChessService.handleMenuAction(player, (ServerLevel) level, game, action, center())) sync();
	}

	public void onMove(ServerPlayer player, int from, int to, int promotion) {
		if (!inReach(player)) {
			ChessService.actionbar(player, Texts.t("msg.too_far_mini"), ChatFormatting.RED);
			return;
		}
		ChessGame.MoveOutcome out = game.tryMove(player.getUUID(), from, to, promotion);
		if (!out.ok()) {
			ChessService.actionbar(player, out.error(), ChatFormatting.RED);
			sync(); // Client auf den echten Stand zurücksetzen
			return;
		}
		sync();
		ChessService.afterMove((ServerLevel) level, game, out, center());
	}
}
