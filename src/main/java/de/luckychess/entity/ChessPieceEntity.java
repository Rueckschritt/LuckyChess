package de.luckychess.entity;

import de.luckychess.board.BigBoard;
import de.luckychess.board.BoardManager;
import de.luckychess.chess.Piece;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Eine Schachfigur auf dem großen Beton-Brett.
 * <p>
 * Die Figur ist nur eine "Anzeige" des Spielstands: Sie wird vom Server aus dem
 * gespeicherten Spiel erzeugt, ist unverwundbar, lässt sich nicht schieben und
 * wird nicht mit der Welt gespeichert. Bewegungen werden auf dem Server Tick für
 * Tick animiert (kleiner Hüpfer), die Clients interpolieren die Position.
 */
public class ChessPieceEntity extends Entity {
	/** Figur-Code aus {@link Piece} (Typ + Farbe), wird an Clients synchronisiert. */
	private static final EntityDataAccessor<Byte> PIECE = SynchedEntityData.defineId(ChessPieceEntity.class, EntityDataSerializers.BYTE);

	/** Dauer einer Zug-Animation in Ticks. */
	public static final int MOVE_TICKS = 12;

	// --- nur auf dem Server benutzt ---------------------------------------
	private BigBoard board;
	private int square = -1;
	private Vec3 animFrom;
	private Vec3 animTo;
	private int animTick = -1;
	private int pendingPiece = -1;
	private int dieIn = -1;

	public ChessPieceEntity(EntityType<? extends ChessPieceEntity> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(PIECE, (byte) 0);
	}

	public int getPiece() {
		return this.entityData.get(PIECE);
	}

	public void setPiece(int piece) {
		this.entityData.set(PIECE, (byte) piece);
	}

	/** Figur, die diese Entity nach Ende der Animation zeigt (z. B. nach Umwandlung). */
	public int targetPiece() {
		return pendingPiece >= 0 ? pendingPiece : getPiece();
	}

	public void link(BigBoard board, int square) {
		this.board = board;
		this.square = square;
	}

	public BigBoard board() {
		return board;
	}

	public int square() {
		return square;
	}

	public boolean isDying() {
		return dieIn >= 0;
	}

	public boolean isAnimating() {
		return animTick >= 0;
	}

	/** Startet die Zug-Animation zum neuen Feld. */
	public void moveTo(int newSquare, Vec3 target, int newPiece) {
		this.square = newSquare;
		this.animFrom = position();
		this.animTo = target;
		this.animTick = 0;
		this.pendingPiece = newPiece != getPiece() ? newPiece : -1;
	}

	/** Figur wurde geschlagen: verschwindet nach {@code delay} Ticks mit Partikeln. */
	public void capture(int delay) {
		this.square = -1;
		this.dieIn = delay;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (PIECE.equals(accessor)) refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		// Trefferbox passend zur Figurgröße (Modell-Pixel * Maßstab)
		if (this.entityData == null) return super.getDimensions(pose); // während des Konstruktors
		float h = switch (Piece.type(getPiece())) {
			case Piece.PAWN -> 1.2f;
			case Piece.ROOK -> 1.3f;
			case Piece.KNIGHT -> 1.4f;
			case Piece.BISHOP, Piece.QUEEN -> 1.6f;
			case Piece.KING -> 1.9f;
			default -> 1.4f;
		};
		return EntityDimensions.fixed(0.7f, h);
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel serverLevel)) return;

		// Ohne Brett (z. B. Brett zerstört) verschwindet die Figur
		if (board == null || board.isRemoved()) {
			discard();
			return;
		}
		if (dieIn >= 0) {
			if (dieIn-- == 0) {
				serverLevel.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.6, getZ(), 12, 0.2, 0.4, 0.2, 0.02);
				discard();
			}
			return;
		}
		if (animTick >= 0) {
			animTick++;
			float t = Math.min(1f, animTick / (float) MOVE_TICKS);
			float eased = t * t * (3f - 2f * t); // weiches Anfahren und Abbremsen
			double hop = Math.sin(Math.PI * t) * 0.45;
			setPos(Mth.lerp(eased, animFrom.x, animTo.x), Mth.lerp(eased, animFrom.y, animTo.y) + hop, Mth.lerp(eased, animFrom.z, animTo.z));
			if (t >= 1f) {
				animTick = -1;
				setPos(animTo);
				if (pendingPiece >= 0) {
					setPiece(pendingPiece);
					pendingPiece = -1;
					serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 0.8, getZ(), 25, 0.25, 0.5, 0.25, 0.15);
				}
			}
		}
	}

	// --- Interaktion --------------------------------------------------------

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		if (player instanceof ServerPlayer serverPlayer && board != null) {
			BoardManager.onPieceClicked(serverPlayer, this);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean canBeCollidedWith(Entity other) {
		return false;
	}

	@Override
	public boolean skipAttackInteraction(Entity attacker) {
		// Linksklick (Angriff) wird komplett ignoriert – Figuren sind unzerstörbar
		return true;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean ignoreExplosion(Explosion explosion) {
		return true;
	}

	@Override
	public boolean canBeHitByProjectile() {
		return false;
	}

	@Override
	public ItemStack getPickResult() {
		return null;
	}

	@Override
	public void push(Entity entity) {
		// nicht schiebbar
	}

	@Override
	public void push(double x, double y, double z) {
		// nicht schiebbar
	}

	// Figuren werden nicht gespeichert (siehe EntityType.noSave) – nichts zu tun
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
