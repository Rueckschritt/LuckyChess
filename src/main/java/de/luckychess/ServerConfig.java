package de.luckychess;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Server-Einstellungen in {@code config/luckychess-server.properties}. Wird bei jedem
 * Serverstart gelesen (im Einzelspieler: beim Öffnen der Welt) und beim ersten Mal angelegt.
 */
public final class ServerConfig {
	private ServerConfig() {}

	public static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("luckychess-server.properties");
	private static final String ALLOW_WOOL_TERRACOTTA = "allowWoolAndTerracottaBoards";

	private static volatile boolean allowWoolAndTerracottaBoards;

	public static void init() {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> load());
	}

	/** Dürfen neue große Bretter auch aus Wolle und gefärbter Terrakotta entstehen? */
	public static boolean allowWoolAndTerracottaBoards() {
		return allowWoolAndTerracottaBoards;
	}

	public static void load() {
		Properties p = new Properties();
		if (Files.exists(FILE)) {
			try (Reader r = Files.newBufferedReader(FILE)) {
				p.load(r);
			} catch (IOException | IllegalArgumentException e) {
				LuckyChess.LOGGER.warn("LuckyChess: Server-Einstellungen konnten nicht gelesen werden, nutze Standardwerte", e);
				allowWoolAndTerracottaBoards = false;
				return;
			}
		}
		allowWoolAndTerracottaBoards = Boolean.parseBoolean(p.getProperty(ALLOW_WOOL_TERRACOTTA, "false").trim());
		if (p.getProperty(ALLOW_WOOL_TERRACOTTA) == null) save();
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer w = Files.newBufferedWriter(FILE)) {
				w.write("# LuckyChess server settings (read when the server starts / the world is opened)\n"
						+ "# true = 8x8 checkerboards of wool or dyed terracotta also become chessboards.\n"
						+ "# false (default) = only concrete, so decorative floors stay floors.\n"
						+ ALLOW_WOOL_TERRACOTTA + "=" + allowWoolAndTerracottaBoards + "\n");
			}
		} catch (IOException e) {
			LuckyChess.LOGGER.warn("LuckyChess: Server-Einstellungen konnten nicht gespeichert werden", e);
		}
	}
}
