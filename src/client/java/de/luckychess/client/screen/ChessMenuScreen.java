package de.luckychess.client.screen;

import java.util.UUID;

import de.luckychess.chess.ChessGame;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/**
 * Team-Menü des großen Brettes: Weiß/Schwarz beitreten, verlassen/aufgeben,
 * neu starten. Der Server entscheidet, ob eine Aktion erlaubt ist.
 */
public class ChessMenuScreen extends Screen {
	private final BoardRef ref;
	private final ChessGame game;

	public ChessMenuScreen(BoardRef ref, CompoundTag gameTag) {
		super(Component.literal("Schach"));
		this.ref = ref;
		this.game = ChessGame.fromTag(gameTag);
	}

	@Override
	protected void init() {
		UUID me = minecraft.player == null ? null : minecraft.player.getUUID();
		int w = 240, x = (width - w) / 2, y = height / 2 - 30;

		Button white = addRenderableWidget(Button.builder(Component.literal("Weiß beitreten"), b -> send(Payloads.ACTION_JOIN_WHITE))
				.bounds(x, y, w / 2 - 2, 20).build());
		Button black = addRenderableWidget(Button.builder(Component.literal("Schwarz beitreten"), b -> send(Payloads.ACTION_JOIN_BLACK))
				.bounds(x + w / 2 + 2, y, w / 2 - 2, 20).build());
		boolean running = game.phase() == ChessGame.Phase.RUNNING;
		white.active = !running && game.white() == null;
		black.active = !running && game.black() == null;

		boolean inTeam = game.isPlayer(me);
		if (running && inTeam) {
			addRenderableWidget(Button.builder(Component.literal("Aufgeben"), b -> send(Payloads.ACTION_RESIGN))
					.bounds(x, y + 24, w, 20).build());
		} else {
			Button leave = addRenderableWidget(Button.builder(Component.literal("Team verlassen"), b -> send(Payloads.ACTION_LEAVE))
					.bounds(x, y + 24, w, 20).build());
			leave.active = inTeam;
		}
		Button restart = addRenderableWidget(Button.builder(Component.literal("Spiel neu starten"), b -> send(Payloads.ACTION_RESTART))
				.bounds(x, y + 48, w, 20).build());
		restart.active = inTeam || (game.white() == null && game.black() == null);
		addRenderableWidget(Button.builder(Component.literal("Schließen"), b -> onClose())
				.bounds(x, y + 76, w, 20).build());
	}

	private void send(int action) {
		ClientPlayNetworking.send(new Payloads.MenuAction(ref, action));
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		int cx = width / 2, y = height / 2 - 92;
		g.centeredText(font, Component.literal("Schach"), cx, y, 0xFFFFD866);
		g.centeredText(font, Component.literal("Weiß: " + (game.white() == null ? "(frei)" : game.whiteName())), cx, y + 16, 0xFFFFFFFF);
		g.centeredText(font, Component.literal("Schwarz: " + (game.black() == null ? "(frei)" : game.blackName())), cx, y + 28, 0xFFBBBBBB);
		g.centeredText(font, Component.literal(game.statusLine()), cx, y + 44, 0xFF88FF88);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
