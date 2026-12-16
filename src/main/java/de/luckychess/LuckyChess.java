package de.luckychess;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.luckychess.board.BoardManager;
import de.luckychess.net.ServerNet;
import de.luckychess.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** Einstiegspunkt der Mod (läuft auf Server UND Client). */
public class LuckyChess implements ModInitializer {
	public static final String MOD_ID = "luckychess";
	public static final Logger LOGGER = LoggerFactory.getLogger("LuckyChess");

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ServerConfig.init();
		ModRegistry.init();
		ServerNet.init();
		BoardManager.init();
		LOGGER.info("LuckyChess geladen – baue ein 8x8-Brett aus zwei Betonfarben!");
	}
}
