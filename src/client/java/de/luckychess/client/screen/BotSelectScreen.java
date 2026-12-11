package de.luckychess.client.screen;

import java.util.ArrayList;
import java.util.List;

import de.luckychess.bot.BotMonsters;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.client.bot.ClientBotStats;
import de.luckychess.client.gui.MonsterIcons;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import de.luckychess.text.Texts;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * "Gegen Bot spielen": Monster (Stufe) und eigene Farbe wählen.
 * Besiegte Monster bekommen eine Krone.
 */
public class BotSelectScreen extends Screen {
	private static final int ROW_H = 30;
	private static final int LIST_W = 220;

	/** Letzte Wahl bleibt erhalten, solange das Spiel läuft. */
	private static BotLevel lastLevel = BotLevel.ZOMBIE;
	private static int lastColor = Payloads.COLOR_WHITE;

	private final BoardRef ref;
	private final Screen parent;
	private final List<Button> rows = new ArrayList<>();
	private final Button[] colorButtons = new Button[3];

	public BotSelectScreen(BoardRef ref, Screen parent) {
		super(Texts.t("botselect.title"));
		this.ref = ref;
		this.parent = parent;
	}

	private int listX() {
		return (width - LIST_W) / 2;
	}

	private int listY() {
		return Math.max(28, height / 2 - (BotLevel.values().length * ROW_H + 70) / 2 + 6);
	}

	@Override
	protected void init() {
		rows.clear();
		int x = listX(), y = listY();
		for (BotLevel level : BotLevel.values()) {
			// Leerer Knopf als Klickfläche, Kopf und Text zeichnen wir selbst darüber
			Button b = addRenderableWidget(Button.builder(Component.empty(), btn -> lastLevel = level)
					.bounds(x, y + level.ordinal() * ROW_H, LIST_W, ROW_H - 2).build());
			rows.add(b);
		}
		int cy = y + BotLevel.values().length * ROW_H + 14;
		String[] keys = {"botselect.white", "botselect.black", "botselect.random"};
		int cw = (LIST_W - 8) / 3;
		for (int i = 0; i < 3; i++) {
			int color = i;
			colorButtons[i] = addRenderableWidget(Button.builder(Texts.t(keys[i]), btn -> lastColor = color)
					.bounds(x + i * (cw + 4), cy, cw, 20).build());
		}
		int by = cy + 28;
		addRenderableWidget(Button.builder(Texts.t("botselect.start"), btn -> start())
				.bounds(x, by, LIST_W / 2 - 2, 20).build());
		addRenderableWidget(Button.builder(Texts.t("botselect.back"), btn -> onClose())
				.bounds(x + LIST_W / 2 + 2, by, LIST_W / 2 - 2, 20).build());
	}

	/** Mitte der Zeile eines Monsters in GUI-Koordinaten (für Tests). */
	public double[] rowCenter(BotLevel level) {
		return new double[]{listX() + LIST_W / 2.0, listY() + level.ordinal() * ROW_H + (ROW_H - 2) / 2.0};
	}

	public BotLevel selectedLevel() {
		return lastLevel;
	}

	private void start() {
		ClientPlayNetworking.send(new Payloads.StartBotGame(ref, lastLevel.ordinal(), lastColor));
		onClose();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		int x = listX(), y = listY();
		g.centeredText(font, Texts.t("botselect.title"), width / 2, y - 18, 0xFFFFD866);
		for (BotLevel level : BotLevel.values()) {
			int ry = y + level.ordinal() * ROW_H;
			boolean selected = level == lastLevel;
			if (selected) g.outline(x - 1, ry - 1, LIST_W + 2, ROW_H, 0xFFFFD633);
			g.fill(x + 3, ry + 2, x + 27, ry + 26, 0xFF1E1E24);
			MonsterIcons.head(g, level, x + 3, ry + 2, 24, 0f);
			Component name = BotMonsters.name(level).withStyle(BotMonsters.color(level));
			g.text(font, name, x + 34, ry + 5, 0xFFFFFFFF, true);
			g.text(font, Texts.t("botselect.level", level.ordinal() + 1, BotMonsters.levelName(level)), x + 34, ry + 16, 0xFFB0B0B0, false);
			if (ClientBotStats.defeated(level)) {
				MonsterIcons.crown(g, x + LIST_W - 16, ry + 6);
				g.text(font, Texts.t("botselect.defeated"), x + LIST_W - 8 - font.width(Texts.t("botselect.defeated")) - 12, ry + 16, 0xFFFFC21A, false);
			}
		}
		Button c = colorButtons[lastColor];
		if (c != null) g.outline(c.getX() - 1, c.getY() - 1, c.getWidth() + 2, c.getHeight() + 2, 0xFFFFD633);
		int cy = y + BotLevel.values().length * ROW_H + 3;
		g.text(font, Texts.t("botselect.your_color"), x, cy, 0xFFE0E0E0, false);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
