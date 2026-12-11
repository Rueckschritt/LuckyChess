package de.luckychess.entity;

import de.luckychess.board.BigBoard;
import de.luckychess.bot.BotMonsters;
import de.luckychess.chess.ai.BotLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Das Monster, gegen das man am großen Brett spielt.
 * <p>
 * Das ist KEIN echtes Monster, sondern eine harmlose Anzeige-Entity (wie die
 * Figuren): keine KI, kein Angriff, kein Brennen in der Sonne, keine Explosion,
 * kein Verschwinden, nicht schiebbar, unverwundbar und nicht gespeichert. Der
 * Client zeichnet sie mit dem Modell des echten Monsters.
 */
public class BotMonsterEntity extends Entity {
	private static final EntityDataAccessor<Byte> KIND = SynchedEntityData.defineId(BotMonsterEntity.class, EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<Boolean> THINKING = SynchedEntityData.defineId(BotMonsterEntity.class, EntityDataSerializers.BOOLEAN);

	// --- nur Server ---
	private BigBoard board;
	private int leaveIn = -1;

	public BotMonsterEntity(EntityType<? extends BotMonsterEntity> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(KIND, (byte) 0);
		builder.define(THINKING, false);
	}

	public BotLevel kind() {
		BotLevel l = BotLevel.byIndex(this.entityData.get(KIND));
		return l == null ? BotLevel.ZOMBIE : l;
	}

	public void setKind(BotLevel level) {
		this.entityData.set(KIND, (byte) level.ordinal());
		setCustomName(BotMonsters.title(level).withStyle(BotMonsters.color(level)));
		setCustomNameVisible(true);
	}

	public boolean isThinking() {
		return this.entityData.get(THINKING);
	}

	public void setThinking(boolean thinking) {
		if (isThinking() != thinking) this.entityData.set(THINKING, thinking);
	}

	public void link(BigBoard board) {
		this.board = board;
	}

	public BigBoard board() {
		return board;
	}

	/** Verschwindet nach {@code ticks} Ticks mit einer Rauchwolke. */
	public void leave(int ticks) {
		if (leaveIn < 0 || ticks < leaveIn) leaveIn = ticks;
		setThinking(false);
	}

	public boolean isLeaving() {
		return leaveIn >= 0;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (KIND.equals(accessor)) refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		if (this.entityData == null) return super.getDimensions(pose);
		BotLevel k = kind();
		return EntityDimensions.fixed(BotMonsters.width(k), BotMonsters.height(k));
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel serverLevel)) return;
		if (board == null || board.isRemoved()) {
			poof(serverLevel);
			return;
		}
		if (leaveIn >= 0 && leaveIn-- == 0) {
			poof(serverLevel);
			return;
		}
		// Nachdenken: Partikel über dem Kopf
		if (isThinking() && tickCount % 6 == 0) {
			double top = getY() + getBbHeight() + 0.35;
			serverLevel.sendParticles(BotMonsters.thinkParticle(kind()), getX(), top, getZ(), 4, 0.25, 0.15, 0.25, 0.4);
		}
	}

	private void poof(ServerLevel level) {
		level.sendParticles(ParticleTypes.POOF, getX(), getY() + getBbHeight() / 2, getZ(), 20, 0.3, getBbHeight() / 3, 0.3, 0.02);
		discard();
	}

	// --- harmlos und unzerstörbar ------------------------------------------

	@Override
	public boolean isPickable() {
		return false;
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
	}

	@Override
	public void push(double x, double y, double z) {
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
