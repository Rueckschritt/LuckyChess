package de.luckychess.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.blaze3d.platform.InputConstants;

import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.chess.ChessBoard;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.chess.Piece;
import de.luckychess.client.view.MiniBoardView;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Bildschirm der Draufsicht auf das Mini-Schachbrett. Die Welt bleibt sichtbar
 * (kein Hintergrund), die Kamera hängt über dem Brett (siehe CameraMixin).
 * Linksklick: Figur wählen und Zielfeld anklicken. ESC oder Schleichen: zurück.
 */
public class MiniBoardScreen extends Screen {
	private final BlockPos pos;
	private final BoardRef ref;

	private Button joinWhite, joinBlack, leave, resign, restart;
	private final List<Button> promotionButtons = new ArrayList<>();
	/** Wartende Umwandlung: {von, nach} oder null. */
	private int[] pendingPromotion;

	private String flash = "";
	private int flashTicks;

	public MiniBoardScreen(BlockPos pos) {
		super(Component.literal("Mini-Schachbrett"));
		this.pos = pos.immutable();
		this.ref = new BoardRef(this.pos, true);
	}

	private UUID me() {
		return minecraft.player == null ? null : minecraft.player.getUUID();
	}

	@Override
	protected void init() {
		int x = 8, w = 120, y = 44;
		joinWhite = addRenderableWidget(Button.builder(Component.literal("Weiß beitreten"), b -> action(Payloads.ACTION_JOIN_WHITE)).bounds(x, y, w, 20).build());
		joinBlack = addRenderableWidget(Button.builder(Component.literal("Schwarz beitreten"), b -> action(Payloads.ACTION_JOIN_BLACK)).bounds(x, y + 24, w, 20).build());
		leave = addRenderableWidget(Button.builder(Component.literal("Team verlassen"), b -> action(Payloads.ACTION_LEAVE)).bounds(x, y + 48, w, 20).build());
		resign = addRenderableWidget(Button.builder(Component.literal("Aufgeben"), b -> action(Payloads.ACTION_RESIGN)).bounds(x, y + 48, w, 20).build());
		restart = addRenderableWidget(Button.builder(Component.literal("Spiel neu starten"), b -> action(Payloads.ACTION_RESTART)).bounds(x, y + 72, w, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Brett drehen"), b -> MiniBoardView.flipSide()).bounds(x, y + 100, w, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Verlassen"), b -> onClose()).bounds(x, y + 124, w, 20).build());

		// Auswahl für die Bauernumwandlung (nur sichtbar, wenn nötig)
		promotionButtons.clear();
		int[] types = {Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT};
		int bw = 70, total = types.length * bw + 3 * 4, px = (width - total) / 2, py = height / 2 - 10;
		for (int i = 0; i < types.length; i++) {
			int type = types[i];
			Button b = addRenderableWidget(Button.builder(Component.literal(Piece.germanName(type)), btn -> promote(type))
					.bounds(px + i * (bw + 4), py, bw, 20).build());
			promotionButtons.add(b);
		}
		refreshButtons();
	}

	private void action(int action) {
		ClientPlayNetworking.send(new Payloads.MenuAction(ref, action));
		MiniBoardView.selected = -1;
		MiniBoardView.selectedMoves.clear();
	}

	private void promote(int type) {
		if (pendingPromotion != null) {
			ClientPlayNetworking.send(new Payloads.MiniMove(pos, pendingPromotion[0], pendingPromotion[1], type));
		}
		pendingPromotion = null;
		MiniBoardView.selected = -1;
		MiniBoardView.selectedMoves.clear();
		refreshButtons();
	}

	private void refreshButtons() {
		ChessGame game = MiniBoardView.game();
		if (game == null || joinWhite == null) return;
		UUID me = me();
		boolean running = game.phase() == ChessGame.Phase.RUNNING;
		boolean inTeam = game.isPlayer(me);
		joinWhite.active = !running && game.white() == null;
		joinBlack.active = !running && game.black() == null;
		leave.visible = !(running && inTeam);
		leave.active = inTeam;
		resign.visible = running && inTeam;
		restart.active = inTeam || (game.white() == null && game.black() == null);
		for (Button b : promotionButtons) b.visible = pendingPromotion != null;
	}

	private void flash(String msg) {
		flash = msg;
		flashTicks = 60;
	}

	@Override
	public void tick() {
		super.tick();
		MiniChessboardBlockEntity be = MiniBoardView.blockEntity();
		if (be == null || minecraft.player == null
				|| minecraft.player.position().distanceToSqr(be.center()) > MiniChessboardBlockEntity.MAX_DISTANCE * MiniChessboardBlockEntity.MAX_DISTANCE) {
			onClose();
			return;
		}
		ChessGame game = be.game();
		// Auswahl verwerfen, wenn sie nicht mehr passt (Zug des Gegners, Neustart …)
		if (MiniBoardView.selected >= 0 && (!game.isTurnOf(me()) || !isOwnPieceToMove(game, MiniBoardView.selected))) {
			MiniBoardView.selected = -1;
			MiniBoardView.selectedMoves.clear();
		}
		if (flashTicks > 0) flashTicks--;
		refreshButtons();
	}

	private static boolean isOwnPieceToMove(ChessGame game, int sq) {
		int p = game.board().get(sq);
		return p != Piece.EMPTY && Piece.isWhite(p) == game.board().whiteToMove();
	}

	// --- Eingabe ------------------------------------------------------------

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) return true;
		if (pendingPromotion != null) return true;
		// Achtung: seit 26.3 (SDL3) ist die linke Maustaste nicht mehr 0 – Konstante benutzen
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
		int sq = MiniBoardView.pick(event.x(), event.y(), width, height);
		if (sq >= 0) onSquareClicked(sq);
		return true;
	}

	private void onSquareClicked(int sq) {
		ChessGame game = MiniBoardView.game();
		if (game == null) return;
		UUID me = me();
		if (game.phase() == ChessGame.Phase.WAITING) {
			flash(game.isPlayer(me) ? "Warte auf einen Gegner …" : "Tritt zuerst links einem Team bei.");
			return;
		}
		if (game.phase() == ChessGame.Phase.ENDED) {
			flash(game.result() + " Starte links neu.");
			return;
		}
		if (!game.isPlayer(me)) {
			flash("Du schaust nur zu.");
			return;
		}
		if (!game.isTurnOf(me)) {
			flash(ChessGame.colorName(game.board().whiteToMove()) + " ist am Zug – bitte warten.");
			return;
		}
		ChessBoard board = game.board();
		if (isOwnPieceToMove(game, sq)) {
			if (MiniBoardView.selected == sq) {
				MiniBoardView.selected = -1;
				MiniBoardView.selectedMoves.clear();
				return;
			}
			List<Move> moves = board.legalMovesFrom(sq);
			if (moves.isEmpty()) {
				flash(Piece.germanName(Piece.type(board.get(sq))) + " auf " + Move.name(sq) + " kann nicht ziehen.");
				return;
			}
			MiniBoardView.selected = sq;
			MiniBoardView.selectedMoves = moves;
			return;
		}
		int from = MiniBoardView.selected;
		if (from < 0) {
			flash("Wähle zuerst eine deiner Figuren.");
			return;
		}
		if (board.findLegal(from, sq, 0) == null) {
			flash("Dieser Zug ist nicht erlaubt.");
			return;
		}
		if (board.isPromotion(from, sq)) {
			pendingPromotion = new int[]{from, sq};
			refreshButtons();
			return;
		}
		// Server prüft den Zug noch einmal und schickt den neuen Stand zurück
		ClientPlayNetworking.send(new Payloads.MiniMove(pos, from, sq, 0));
		MiniBoardView.selected = -1;
		MiniBoardView.selectedMoves.clear();
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		MiniBoardView.zoom(scrollY);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		// Schleichen-Taste (Standard: Shift) verlässt die Ansicht ebenfalls
		if (minecraft.options.keyShift.matches(event)) {
			onClose();
			return true;
		}
		if (pendingPromotion != null && event.key() == InputConstants.KEY_ESCAPE) { // ESC bricht nur die Umwandlung ab
			pendingPromotion = null;
			refreshButtons();
			return true;
		}
		return super.keyPressed(event);
	}

	// --- Zeichnen -----------------------------------------------------------

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		// absichtlich leer: die Welt (das Brett) soll klar sichtbar bleiben
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		MiniBoardView.hovered = pendingPromotion == null ? MiniBoardView.pick(mouseX, mouseY, width, height) : -1;
		ChessGame game = MiniBoardView.game();

		// Seitenleiste
		g.fill(4, 4, 132, 198, 0x90000000);
		g.text(font, Component.literal("Mini-Schach"), 10, 10, 0xFFFFD866);
		if (game != null) {
			g.text(font, Component.literal("Weiß: " + (game.white() == null ? "(frei)" : game.whiteName())), 10, 22, 0xFFFFFFFF);
			g.text(font, Component.literal("Schwarz: " + (game.black() == null ? "(frei)" : game.blackName())), 10, 32, 0xFFBBBBBB);

			// Status oben in der Mitte
			String status = game.statusLine();
			UUID me = me();
			if (game.phase() == ChessGame.Phase.RUNNING && game.isTurnOf(me)) status += " – du bist dran!";
			int sw = font.width(status);
			g.fill(width / 2 - sw / 2 - 6, 6, width / 2 + sw / 2 + 6, 22, 0x90000000);
			g.centeredText(font, Component.literal(status), width / 2, 10, game.phase() == ChessGame.Phase.ENDED ? 0xFFFFD866 : 0xFF88FF88);
		}
		if (pendingPromotion != null) {
			g.fill(width / 2 - 160, height / 2 - 34, width / 2 + 160, height / 2 + 16, 0xB0000000);
			g.centeredText(font, Component.literal("Bauernumwandlung – wähle eine Figur (ESC = abbrechen)"), width / 2, height / 2 - 26, 0xFFFFD866);
		}
		if (flashTicks > 0) {
			g.centeredText(font, Component.literal(flash), width / 2, 26, 0xFFFF7766);
		}
		g.centeredText(font, Component.literal("Linksklick: Figur wählen, dann Zielfeld · Mausrad: Zoom · ESC/Shift: zurück"),
				width / 2, height - 14, 0xFFDDDDDD);
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		super.removed();
		MiniBoardView.close();
	}
}
