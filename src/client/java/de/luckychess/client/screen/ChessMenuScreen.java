package de.luckychess.client.screen;

import java.util.UUID;

import de.luckychess.text.Texts;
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
		super(Texts.t("menu.title"));
		this.ref = ref;
		this.game = ChessGame.fromTag(gameTag);
	}

	@Override
	protected void init() {
		UUID me = minecraft.player == null ? null : minecraft.player.getUUID();
		int w = 240, x = (width - w) / 2, y = height / 2 - 30;

		Button white = addRenderableWidget(Button.builder(Texts.t("menu.join_white"), b -> send(Payloads.ACTION_JOIN_WHITE))
				.bounds(x, y, w / 2 - 2, 20).build());
		Button black = addRenderableWidget(Button.builder(Texts.t("menu.join_black"), b -> send(Payloads.ACTION_JOIN_BLACK))
				.bounds(x + w / 2 + 2, y, w / 2 - 2, 20).build());
		boolean running = game.phase() == ChessGame.Phase.RUNNING;
		white.active = !running && game.white() == null;
		black.active = !running && game.black() == null;

		boolean inTeam = game.isPlayer(me);
		if (running && inTeam) {
			addRenderableWidget(Button.builder(Texts.t("menu.resign"), b -> send(Payloads.ACTION_RESIGN))
					.bounds(x, y + 24, w / 2 - 2, 20).build());
			int mySide = game.isWhite(me) && game.isBlack(me) ? 0 : game.isWhite(me) ? 1 : 2;
			boolean opponentOffers = game.drawOffer() != 0 && game.drawOffer() != mySide;
			Button draw = addRenderableWidget(Button.builder(Texts.t(opponentOffers ? "menu.accept_draw" : "menu.offer_draw"),
					b -> send(Payloads.ACTION_OFFER_DRAW)).bounds(x + w / 2 + 2, y + 24, w / 2 - 2, 20).build());
			draw.active = game.drawOffer() != mySide || mySide == 0;
		} else {
			Button leave = addRenderableWidget(Button.builder(Texts.t("menu.leave_team"), b -> send(Payloads.ACTION_LEAVE))
					.bounds(x, y + 24, w, 20).build());
			leave.active = inTeam;
		}
		Button restart;
		if (running) {
			restart = addRenderableWidget(Button.builder(Texts.t("menu.restart"), b -> send(Payloads.ACTION_RESTART))
					.bounds(x, y + 48, w, 20).build());
		} else {
			restart = addRenderableWidget(Button.builder(Texts.t("menu.restart"), b -> send(Payloads.ACTION_RESTART))
					.bounds(x, y + 48, w / 2 - 2, 20).build());
			addRenderableWidget(Button.builder(Texts.t("menu.play_bot"), b -> minecraft.gui.setScreen(new BotSelectScreen(ref, null)))
					.bounds(x + w / 2 + 2, y + 48, w / 2 - 2, 20).build());
		}
		restart.active = inTeam || (game.white() == null && game.black() == null);
		addRenderableWidget(Button.builder(Texts.t("menu.close"), b -> onClose())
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
		g.centeredText(font, Texts.t("menu.title"), cx, y, 0xFFFFD866);
		g.centeredText(font, Texts.t("menu.white_player", game.white() != null ? game.displayName(true) : Texts.t("menu.free")), cx, y + 16, 0xFFFFFFFF);
		g.centeredText(font, Texts.t("menu.black_player", game.black() != null ? game.displayName(false) : Texts.t("menu.free")), cx, y + 28, 0xFFBBBBBB);
		g.centeredText(font, game.statusLine(), cx, y + 44, 0xFF88FF88);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
