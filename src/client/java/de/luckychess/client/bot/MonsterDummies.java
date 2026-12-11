package de.luckychess.client.bot;

import java.util.EnumMap;
import java.util.Map;

import de.luckychess.chess.ai.BotLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Unsichtbare "Modell-Puppen" der echten Monster (nur Client, nie in der Welt).
 * Damit zeichnen wir das Monster am Brett und den Kopf in der Auswahl mit dem
 * Original-Modell aus dem Spiel – ohne fremde Grafiken in der Mod.
 */
public final class MonsterDummies {
	private MonsterDummies() {}

	private static final Map<BotLevel, LivingEntity> CACHE = new EnumMap<>(BotLevel.class);
	private static Level cachedLevel;

	public static LivingEntity get(BotLevel level) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return null;
		if (mc.level != cachedLevel) {
			CACHE.clear();
			cachedLevel = mc.level;
		}
		LivingEntity e = CACHE.get(level);
		if (e == null) {
			e = create(mc.level, level);
			if (e != null) CACHE.put(level, e);
		}
		return e;
	}

	private static LivingEntity create(Level world, BotLevel level) {
		EntityType<? extends LivingEntity> type = switch (level) {
			case ZOMBIE -> EntityTypes.ZOMBIE;
			case SKELETON -> EntityTypes.SKELETON;
			case CREEPER -> EntityTypes.CREEPER;
			case ENDERMAN -> EntityTypes.ENDERMAN;
			case WITHER -> EntityTypes.WITHER;
		};
		LivingEntity e = type.create(world, EntitySpawnReason.LOAD);
		if (e == null) return null;
		e.setId(-1000 - level.ordinal()); // eigene IDs, kollidieren nie mit echten Entities
		if (e != null && level == BotLevel.SKELETON) e.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
		return e;
	}

	/** Puppe ausrichten (Körper, Kopf, Blick nach unten) und an eine Stelle setzen. */
	public static void pose(LivingEntity d, double x, double y, double z, float bodyYaw, float headYaw, float pitch, int tick) {
		d.setPos(x, y, z);
		d.setOldPosAndRot();
		d.setYRot(bodyYaw);
		d.yRotO = bodyYaw;
		d.yBodyRot = bodyYaw;
		d.yBodyRotO = bodyYaw;
		d.yHeadRot = headYaw;
		d.yHeadRotO = headYaw;
		d.setXRot(pitch);
		d.xRotO = pitch;
		d.tickCount = tick;
	}

	/** Render-Zustand der Puppe über den echten Monster-Renderer. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static EntityRenderState extract(LivingEntity d, float partialTick) {
		EntityRenderer r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(d);
		return r.createRenderState(d, partialTick);
	}
}
