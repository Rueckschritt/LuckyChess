package de.luckychess.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import de.luckychess.LuckyChess;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Kleine Client-Einstellungen, gespeichert in {@code config/luckychess-client.properties}.
 * Im Moment nur: 2D- oder 3D-Ansicht für das Mini-Schachbrett.
 */
public final class ClientConfig {
	private ClientConfig() {}

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("luckychess-client.properties");

	private static boolean view2d;
	private static boolean loaded;

	public static boolean view2d() {
		load();
		return view2d;
	}

	public static void setView2d(boolean value) {
		load();
		if (view2d == value) return;
		view2d = value;
		save();
	}

	private static void load() {
		if (loaded) return;
		loaded = true;
		if (!Files.exists(FILE)) return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(FILE)) {
			p.load(r);
			view2d = Boolean.parseBoolean(p.getProperty("miniBoardView2d", "false"));
		} catch (IOException e) {
			LuckyChess.LOGGER.warn("LuckyChess: Einstellungen konnten nicht gelesen werden", e);
		}
	}

	private static void save() {
		Properties p = new Properties();
		p.setProperty("miniBoardView2d", Boolean.toString(view2d));
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer w = Files.newBufferedWriter(FILE)) {
				p.store(w, "LuckyChess client settings");
			}
		} catch (IOException e) {
			LuckyChess.LOGGER.warn("LuckyChess: Einstellungen konnten nicht gespeichert werden", e);
		}
	}
}
