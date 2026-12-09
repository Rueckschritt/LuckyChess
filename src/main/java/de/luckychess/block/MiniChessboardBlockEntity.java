package de.luckychess.block;

import de.luckychess.text.Texts;
import de.luckychess.board.ChessService;
import de.luckychess.chess.ChessGame;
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

	// --- Aktionen (nur Server) ----------------------------------------------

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
