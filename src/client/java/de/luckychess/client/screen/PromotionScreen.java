package de.luckychess.client.screen;

import java.util.function.IntConsumer;

import de.luckychess.chess.Piece;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Auswahl der Figur bei der Bauernumwandlung. */
public class PromotionScreen extends Screen {
	private final IntConsumer onChoice;
	private final boolean white;

	/** @param onChoice bekommt den Figurtyp (Dame, Turm, Läufer, Springer) */
	public PromotionScreen(boolean white, IntConsumer onChoice) {
		super(Component.literal("Bauernumwandlung"));
		this.white = white;
		this.onChoice = onChoice;
	}

	@Override
	protected void init() {
		int[] types = {Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT};
		int w = 80, gap = 6, total = types.length * w + (types.length - 1) * gap;
		int x = (width - total) / 2, y = height / 2 - 10;
		for (int i = 0; i < types.length; i++) {
			int type = types[i];
			addRenderableWidget(Button.builder(Component.literal(Piece.germanName(type)), b -> {
				onClose();
				onChoice.accept(type);
			}).bounds(x + i * (w + gap), y, w, 20).build());
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		g.centeredText(font, Component.literal("Bauernumwandlung – wähle eine Figur (" + (white ? "Weiß" : "Schwarz") + ")"),
				width / 2, height / 2 - 30, 0xFFFFD866);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
