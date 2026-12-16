package de.luckychess.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import de.luckychess.LuckyChess;
import de.luckychess.style.BoardStyle;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Kleine Client-Einstellungen, gespeichert in {@code config/luckychess-client.properties}.
 * 2D- oder 3D-Ansicht für das Mini-Schachbrett und der Brett-Stil der 2D-Ansicht.
 */
public final class ClientConfig {
	private ClientConfig() {}

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("luckychess-client.properties");

	private static boolean view2d;
	private static BoardStyle boardStyle = BoardStyle.CLASSIC;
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

	/** Brett-Stil der 2D-Ansicht. */
	public static BoardStyle boardStyle() {
		load();
		return boardStyle;
	}

	public static void setBoardStyle(BoardStyle value) {
		load();
		if (boardStyle == value) return;
		boardStyle = value;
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
			boardStyle = BoardStyle.byId(p.getProperty("boardStyle", BoardStyle.CLASSIC.id()));
		} catch (IOException e) {
			LuckyChess.LOGGER.warn("LuckyChess: Einstellungen konnten nicht gelesen werden", e);
		}
	}

	private static void save() {
		Properties p = new Properties();
		p.setProperty("miniBoardView2d", Boolean.toString(view2d));
		p.setProperty("boardStyle", boardStyle.id());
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
