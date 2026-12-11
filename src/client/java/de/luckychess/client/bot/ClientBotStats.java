package de.luckychess.client.bot;

import de.luckychess.chess.ai.BotLevel;
import de.luckychess.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Welche Monster der Spieler schon besiegt hat (kommt vom Server). */
public final class ClientBotStats {
	private ClientBotStats() {}

	private static int mask;

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(Payloads.BotWins.TYPE, (payload, ctx) -> mask = payload.mask());
	}

	public static boolean defeated(BotLevel level) {
		return (mask & (1 << level.ordinal())) != 0;
	}
}
