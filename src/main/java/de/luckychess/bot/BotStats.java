package de.luckychess.bot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import de.luckychess.LuckyChess;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.net.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Merkt sich pro Spieler, welche Monster er schon besiegt hat (Bit je Stufe).
 * Datei {@code data/luckychess_bot_wins.dat} der Oberwelt.
 */
public final class BotStats extends SavedData {
	private static final Codec<BotStats> CODEC = CompoundTag.CODEC.xmap(BotStats::fromTag, BotStats::toTag);
	public static final SavedDataType<BotStats> TYPE = new SavedDataType<>(LuckyChess.id("bot_wins"), BotStats::new, CODEC, null);

	private final Map<UUID, Integer> wins = new HashMap<>();

	public static BotStats get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	public int mask(UUID player) {
		return wins.getOrDefault(player, 0);
	}

	/** Spieler hat dieses Monster besiegt -> merken und dem Spieler schicken. */
	public static void recordWin(MinecraftServer server, UUID player, BotLevel level) {
		BotStats s = get(server);
		int old = s.mask(player);
		int now = old | (1 << level.ordinal());
		if (now != old) {
			s.wins.put(player, now);
			s.setDirty();
		}
		ServerPlayer p = server.getPlayerList().getPlayer(player);
		if (p != null) send(p);
	}

	public static void send(ServerPlayer player) {
		ServerPlayNetworking.send(player, new Payloads.BotWins(get(player.level().getServer()).mask(player.getUUID())));
	}

	private CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		wins.forEach((id, mask) -> tag.putInt(id.toString(), mask));
		return tag;
	}

	private static BotStats fromTag(CompoundTag tag) {
		BotStats s = new BotStats();
		for (String key : tag.keySet()) {
			try {
				s.wins.put(UUID.fromString(key), tag.getIntOr(key, 0));
			} catch (IllegalArgumentException ignored) {
				// kaputter Eintrag
			}
		}
		return s;
	}
}
