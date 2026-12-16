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
import de.luckychess.bot.BotMonsters;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.client.ClientConfig;
import de.luckychess.client.gui.ChessGui;
import de.luckychess.client.gui.MonsterIcons;
import de.luckychess.client.render.Highlights;
import de.luckychess.client.view.MiniBoardView;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import de.luckychess.style.BoardStyle;
import de.luckychess.text.Texts;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Bildschirm der Draufsicht auf das Mini-Schachbrett.
 * <ul>
 *   <li>links: Knöpfe (Team, Aufgeben, Remis, Neustart, 2D/3D, Verlassen)</li>
 *   <li>Mitte: das Brett – in 3D die echte Welt (Kamera siehe CameraMixin),
 *       in 2D ein flaches Brett mit Figurensymbolen</li>
 *   <li>rechts: Spieler, geschlagene Figuren, Materialvorteil, Zugliste, Meldungen</li>
 * </ul>
 * Das Brett dreht sich automatisch: Wer nur Schwarz spielt, hat Schwarz unten.
 * Linksklick: Figur wählen, dann Zielfeld. ESC oder Schleichen: zurück.
 */
public class MiniBoardScreen extends Screen {
	/** Breite einer Seitenleiste (GUI-Pixel). */
	public static final int PANEL = 118;
	private static final int ROW = 10;

	private final BlockPos pos;
	private final BoardRef ref;

	private Button joinWhite, joinBlack, leave, resign, draw, restart, playBot, viewToggle, styleButton, exit;
	/** Beim Wechsel in die Bot-Auswahl die Draufsicht offen lassen. */
	private boolean keepView;
	private final List<Button> leftButtons = new ArrayList<>();
	private final List<Button> promotionButtons = new ArrayList<>();
	/** Wartende Umwandlung: {von, nach} oder null. */
	private int[] pendingPromotion;

	private Component flash = Component.empty();
	private int flashTicks;

	/** Zugliste: erste sichtbare Zeile; folgt automatisch dem letzten Zug. */
	private int moveScroll;
	private boolean followLatest = true;
	private int lastMoveCount = -1;

	private final int[] kinds = new int[64];

	public MiniBoardScreen(BlockPos pos) {
		super(Texts.t("mini.title"));
		this.pos = pos.immutable();
		this.ref = new BoardRef(this.pos, true);
	}

	private UUID me() {
		return minecraft.player == null ? null : minecraft.player.getUUID();
	}

	@Override
	protected void init() {
		int x = 10, w = PANEL - 12;
		leftButtons.clear();
		joinWhite = button(Texts.t("menu.join_white"), b -> action(Payloads.ACTION_JOIN_WHITE), x, w);
		joinBlack = button(Texts.t("menu.join_black"), b -> action(Payloads.ACTION_JOIN_BLACK), x, w);
		leave = button(Texts.t("menu.leave_team"), b -> action(Payloads.ACTION_LEAVE), x, w);
		resign = button(Texts.t("menu.resign"), b -> action(Payloads.ACTION_RESIGN), x, w);
		draw = button(Texts.t("menu.offer_draw"), b -> action(Payloads.ACTION_OFFER_DRAW), x, w);
		restart = button(Texts.t("menu.restart"), b -> action(Payloads.ACTION_RESTART), x, w);
		playBot = button(Texts.t("menu.play_bot"), b -> {
			keepView = true;
			minecraft.gui.setScreen(new BotSelectScreen(ref, this));
		}, x, w);
		keepView = false;
		viewToggle = button(Texts.t("mini.view_2d"), b -> {
			MiniBoardView.set2D(!MiniBoardView.is2D());
			refreshButtons();
		}, x, w);
		styleButton = button(Texts.t("mini.style", ClientConfig.boardStyle().displayName()), b -> {
			ClientConfig.setBoardStyle(ClientConfig.boardStyle().next());
			refreshButtons();
		}, x, w);
		exit = button(Texts.t("mini.exit"), b -> onClose(), x, w);

		// Auswahl für die Bauernumwandlung (nur sichtbar, wenn nötig)
		promotionButtons.clear();
		int[] types = {Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT};
		int bw = 60, total = types.length * bw + 3 * 4, px = (width - total) / 2, py = height / 2 - 10;
		for (int i = 0; i < types.length; i++) {
			int type = types[i];
			Button b = addRenderableWidget(Button.builder(Texts.piece(type), btn -> promote(type))
					.bounds(px + i * (bw + 4), py, bw, 20).build());
			promotionButtons.add(b);
		}
		refreshButtons();
	}

	private Button button(Component text, Button.OnPress onPress, int x, int w) {
		Button b = addRenderableWidget(Button.builder(text, onPress).bounds(x, 0, w, 20).build());
		leftButtons.add(b);
		return b;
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

	/** Welche Knöpfe gerade Sinn ergeben – und untereinander anordnen. */
	private void refreshButtons() {
		ChessGame game = MiniBoardView.game();
		if (game == null || joinWhite == null) return;
		UUID me = me();
		boolean running = game.phase() == ChessGame.Phase.RUNNING;
		boolean inTeam = game.isPlayer(me);
		joinWhite.visible = !running && !game.isWhite(me);
		joinWhite.active = game.white() == null;
		joinBlack.visible = !running && !game.isBlack(me);
		joinBlack.active = game.black() == null;
		leave.visible = !running && inTeam;
		resign.visible = running && inTeam;
		draw.visible = running && inTeam;
		int mySide = game.isWhite(me) && game.isBlack(me) ? 0 : game.isWhite(me) ? 1 : 2;
		boolean opponentOffers = game.drawOffer() != 0 && game.drawOffer() != mySide;
		draw.setMessage(Texts.t(opponentOffers ? "menu.accept_draw" : "menu.offer_draw"));
		draw.active = game.drawOffer() != mySide || mySide == 0;
		restart.visible = !running;
		playBot.visible = !running;
		restart.active = inTeam || (game.white() == null && game.black() == null);
		viewToggle.setMessage(Texts.t(MiniBoardView.is2D() ? "mini.view_3d" : "mini.view_2d"));
		styleButton.setMessage(Texts.t("mini.style", ClientConfig.boardStyle().displayName()));
		if (styleButton.active != MiniBoardView.is2D()) {
			// in 3D sieht man den Stil des Blocks; der Hinweis würde in 2D das Brett verdecken
			styleButton.active = MiniBoardView.is2D();
			styleButton.setTooltip(styleButton.active ? null : Tooltip.create(Texts.t("mini.style_2d_only")));
		}
		for (Button b : promotionButtons) b.visible = pendingPromotion != null;

		// Bei wenig Platz enger zusammenrücken, damit nichts über dem Hilfetext liegt
		int count = 0;
		for (Button b : leftButtons) if (b.visible) count++;
		int step = Math.clamp((helpY() - 2 - 26 - 6) / Math.max(1, count), 20, 24);
		int y = 26;
		for (Button b : leftButtons) {
			if (b == viewToggle) y += 6; // kleiner Abstand vor den Ansichts-Knöpfen
			if (!b.visible) continue;
			b.setY(y);
			y += step;
		}
	}

	/** Oberkante des Hilfetextes unten in der linken Leiste. */
	private int helpY() {
		return height - 4 - 4 - font.wordWrapHeight(Texts.t("mini.help"), PANEL - 12);
	}

	private void flash(Component msg) {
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

	// --- 2D-Brett: Lage und Umrechnung ---------------------------------------

	/** {x, y, Kantenlänge eines Feldes} des 2D-Brettes in GUI-Pixeln. */
	private int[] board2D() {
		int availW = width - 2 * (PANEL + 8);
		int availH = height - 24;
		int sq = Math.max(6, Math.min(availW, availH) / 8);
		int size = sq * 8;
		return new int[]{(width - size) / 2, (height - size) / 2 + 2, sq};
	}

	/** Linke obere Ecke eines Feldes im 2D-Brett (je nach Blickrichtung gedreht). */
	private int[] squareTopLeft2D(int sq, int[] b) {
		boolean white = MiniBoardView.viewAsWhite();
		int col = white ? Move.file(sq) : 7 - Move.file(sq);
		int row = white ? 7 - Move.rank(sq) : Move.rank(sq);
		return new int[]{b[0] + col * b[2], b[1] + row * b[2]};
	}

	private int pick2D(double mx, double my) {
		int[] b = board2D();
		int col = (int) Math.floor((mx - b[0]) / b[2]);
		int row = (int) Math.floor((my - b[1]) / b[2]);
		if (col < 0 || col > 7 || row < 0 || row > 7) return -1;
		boolean white = MiniBoardView.viewAsWhite();
		int file = white ? col : 7 - col;
		int rank = white ? 7 - row : row;
		return Move.square(file, rank);
	}

	/** Feld unter der Maus (2D oder 3D); über den Seitenleisten gibt es keins. */
	public int pickSquare(double mx, double my) {
		if (mx < PANEL + 6 || mx > width - PANEL - 6) return -1;
		return MiniBoardView.is2D() ? pick2D(mx, my) : MiniBoardView.pick(mx, my, width, height);
	}

	/** Mitte eines Feldes im 2D-Brett in GUI-Koordinaten (für Tests). */
	public double[] squareCenter2D(int sq) {
		int[] b = board2D();
		int[] tl = squareTopLeft2D(sq, b);
		return new double[]{tl[0] + b[2] / 2.0, tl[1] + b[2] / 2.0};
	}

	// --- Eingabe ------------------------------------------------------------

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) return true;
		if (pendingPromotion != null) return true;
		// Achtung: seit 26.3 (SDL3) ist die linke Maustaste nicht mehr 0 – Konstante benutzen
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
		int sq = pickSquare(event.x(), event.y());
		if (sq >= 0) onSquareClicked(sq);
		return true;
	}

	private void onSquareClicked(int sq) {
		ChessGame game = MiniBoardView.game();
		if (game == null) return;
		UUID me = me();
		if (game.phase() == ChessGame.Phase.WAITING) {
			flash(Texts.t(game.isPlayer(me) ? "msg.wait_opponent" : "mini.join_first"));
			return;
		}
		if (game.phase() == ChessGame.Phase.ENDED) {
			flash(Texts.t("mini.ended", game.result()));
			return;
		}
		if (!game.isPlayer(me)) {
			flash(Texts.t("mini.spectator"));
			return;
		}
		if (!game.isTurnOf(me)) {
			flash(Texts.t("msg.wait_turn", ChessGame.colorName(game.board().whiteToMove())));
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
				flash(Texts.t("msg.cannot_move", Texts.piece(Piece.type(board.get(sq))), Move.name(sq)));
				return;
			}
			MiniBoardView.selected = sq;
			MiniBoardView.selectedMoves = moves;
			return;
		}
		int from = MiniBoardView.selected;
		if (from < 0) {
			flash(Texts.t("msg.select_first"));
			return;
		}
		if (board.findLegal(from, sq, 0) == null) {
			flash(Texts.t("error.illegal_move"));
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
		if (x > width - PANEL - 4) {
			moveScroll -= (int) Math.signum(scrollY);
			followLatest = false; // wird beim Zeichnen begrenzt und ggf. wieder eingeschaltet
			return true;
		}
		if (!MiniBoardView.is2D()) MiniBoardView.zoom(scrollY);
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
		// 3D: absichtlich leer, die Welt (das Brett) soll sichtbar bleiben. 2D: ruhiger Hintergrund.
		if (MiniBoardView.is2D()) g.fill(0, 0, width, height, 0xFF23272E);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		MiniBoardView.setPanelFraction((PANEL + 8f) / Math.max(1, width));
		MiniBoardView.hovered = pendingPromotion == null ? pickSquare(mouseX, mouseY) : -1;
		ChessGame game = MiniBoardView.game();

		if (game != null && MiniBoardView.is2D()) draw2DBoard(g, game);

		// linke Leiste
		g.fill(4, 4, PANEL + 4, height - 4, 0xA0000000);
		g.text(font, Texts.t("mini.title"), 10, 11, 0xFFFFD866, true);
		g.textWithWordWrap(font, Texts.t("mini.help").withStyle(ChatFormatting.GRAY), 10, helpY(), PANEL - 12, 0xFFAAAAAA, false);

		if (game != null) drawSidebar(g, game);

		if (pendingPromotion != null) {
			g.fill(width / 2 - 140, height / 2 - 34, width / 2 + 140, height / 2 + 16, 0xD0000000);
			g.centeredText(font, Texts.t("promotion.choose_esc"), width / 2, height / 2 - 26, 0xFFFFD866);
		}
		if (flashTicks > 0) {
			int fw = font.width(flash);
			g.fill(width / 2 - fw / 2 - 4, 4, width / 2 + fw / 2 + 4, 18, 0xC0000000);
			g.centeredText(font, flash, width / 2, 7, 0xFFFF7766);
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	/** Flaches Brett wie auf Schach-Webseiten, Figuren als Symbole aus den eigenen Modellen. */
	private void draw2DBoard(GuiGraphicsExtractor g, ChessGame game) {
		int[] b = board2D();
		int s = b[2];
		BoardStyle style = ClientConfig.boardStyle();
		g.fill(b[0] - 3, b[1] - 3, b[0] + 8 * s + 3, b[1] + 8 * s + 3, ChessGui.frameColor(style));
		Highlights.compute(game, MiniBoardView.selected, MiniBoardView.hovered, kinds);
		ChessBoard board = game.board();
		boolean white = MiniBoardView.viewAsWhite();
		for (int sq = 0; sq < 64; sq++) {
			int[] tl = squareTopLeft2D(sq, b);
			boolean light = (Move.file(sq) + Move.rank(sq)) % 2 == 1;
			ChessGui.square(g, style, light, tl[0], tl[1], s);
			int kind = kinds[sq];
			if (kind != Highlights.NONE) {
				int rgb = Highlights.rgb(kind);
				int alpha = kind == Highlights.LAST || kind == Highlights.HOVER ? 0x50 : 0x78;
				g.fill(tl[0], tl[1], tl[0] + s, tl[1] + s, (alpha << 24) | rgb);
				g.outline(tl[0], tl[1], s, s, 0xE0000000 | rgb);
			}
			int piece = board.get(sq);
			if (piece != Piece.EMPTY) ChessGui.piece(g, piece, tl[0], tl[1], s);
			// Koordinaten am Rand: Linien unten, Reihen links (aus eigener Sicht)
			int coord = ChessGui.coordColor(style, light);
			if (Move.rank(sq) == (white ? 0 : 7)) {
				g.text(font, String.valueOf((char) ('a' + Move.file(sq))), tl[0] + s - 6, tl[1] + s - 9, coord, false);
			}
			if (Move.file(sq) == (white ? 0 : 7)) {
				g.text(font, String.valueOf((char) ('1' + Move.rank(sq))), tl[0] + 2, tl[1] + 2, coord, false);
			}
		}
	}

	/** Rechte Leiste: Spieler oben/unten (wie das Brett gedreht), Status, Zugliste. */
	private void drawSidebar(GuiGraphicsExtractor g, ChessGame game) {
		int x0 = width - PANEL - 4, x = x0 + 6, w = PANEL - 12;
		g.fill(x0, 4, width - 4, height - 4, 0xA0000000);
		boolean whiteBottom = MiniBoardView.viewAsWhite();

		// Gegner oben, eigene Seite unten
		int topH = playerBlock(g, game, !whiteBottom, x, 9, w);
		int bottomH = blockHeight(game, whiteBottom);
		playerBlock(g, game, whiteBottom, x, height - 4 - bottomH, w);

		// Status und Meldungen
		int y = 9 + topH + 2;
		UUID me = me();
		Component status = game.statusLine();
		if (game.phase() == ChessGame.Phase.RUNNING && game.isTurnOf(me)) status = Texts.t("status.your_turn", status);
		int color = game.phase() == ChessGame.Phase.ENDED ? 0xFFFFD866 : 0xFF88FF88;
		y += wrapped(g, status, x, y, w, color) + 2;
		ChessBoard board = game.board();
		if (game.phase() == ChessGame.Phase.RUNNING && board.inCheck(board.whiteToMove())) {
			y += wrapped(g, Texts.t("chat.check").withStyle(ChatFormatting.BOLD), x, y, w, 0xFFFF5555) + 2;
		}
		if (game.isBotTurn()) {
			String dots = ".".repeat(1 + (int) (System.currentTimeMillis() / 400 % 3));
			y += wrapped(g, Texts.t("sidebar.bot_thinking", BotMonsters.name(game.bot()), dots), x, y, w, 0xFFC8A0FF) + 2;
		}
		if (game.phase() == ChessGame.Phase.RUNNING && game.drawOffer() != 0) {
			y += wrapped(g, Texts.t("sidebar.draw_offer", ChessGame.colorName(game.drawOffer() == 1)), x, y, w, 0xFF66DDFF) + 2;
		}

		// Zugliste
		y += 3;
		g.text(font, Texts.t("sidebar.moves"), x, y, 0xFFFFD866, true);
		y += 11;
		int listTop = y, listBottom = height - 4 - bottomH - 4;
		g.fill(x - 2, listTop - 1, x + w + 2, listBottom, 0x50000000);
		drawMoveList(g, game.moves(), x, listTop, w, listBottom);
	}

	private int wrapped(GuiGraphicsExtractor g, Component text, int x, int y, int w, int color) {
		g.textWithWordWrap(font, text, x, y, w, color, true);
		return font.wordWrapHeight(text, w);
	}

	private boolean isBotSide(ChessGame game, boolean white) {
		return game.bot() != null && game.botWhite() == white;
	}

	private int blockHeight(ChessGame game, boolean white) {
		return isBotSide(game, white) ? 36 : 26;
	}

	/** Spieler einer Farbe; beim Bot mit Monster-Kopf, Name und Stufe. Gibt die Höhe zurück. */
	private int playerBlock(GuiGraphicsExtractor g, ChessGame game, boolean white, int x, int y, int w) {
		boolean toMove = game.phase() == ChessGame.Phase.RUNNING && game.board().whiteToMove() == white;
		int h = blockHeight(game, white);
		if (toMove) g.fill(x - 3, y - 2, x - 1, y + h - 4, 0xFFFFD633);
		int tx = x;
		if (isBotSide(game, white)) {
			BotLevel bot = game.bot();
			g.fill(x, y - 1, x + 22, y + 21, 0xFF1E1E24);
			float turn = game.isBotTurn() ? (float) Math.sin(System.currentTimeMillis() / 300.0) * 18f : 0f;
			MonsterIcons.head(g, bot, x, y - 1, 22, turn);
			tx = x + 26;
			g.text(font, Texts.t("sidebar.bot_level", BotMonsters.levelName(bot)), tx, y + 11, 0xFFA8A8A8, false);
		}
		g.fill(tx, y, tx + 7, y + 7, white ? 0xFFF2EBDD : 0xFF2E2D33);
		g.outline(tx, y, 7, 7, white ? 0xFF141316 : 0xFFD9D4C8);
		boolean taken = white ? game.white() != null : game.black() != null;
		Component label = taken ? game.displayName(white) : Texts.t("menu.free");
		g.text(font, ChessGui.fit(font, label.getString(), x + w - tx - 12), tx + 10, y, toMove ? 0xFFFFFFFF : 0xFFB8B8B8, true);
		ChessGui.captured(g, font, game, white, x, y + h - 16, 12, w);
		return h;
	}

	private void drawMoveList(GuiGraphicsExtractor g, List<String> moves, int x, int top, int w, int bottom) {
		int rows = (moves.size() + 1) / 2;
		int visible = Math.max(1, (bottom - top - 2) / ROW);
		int maxScroll = Math.max(0, rows - visible);
		if (moves.size() != lastMoveCount) {
			lastMoveCount = moves.size();
			if (followLatest) moveScroll = maxScroll;
		}
		moveScroll = Math.max(0, Math.min(maxScroll, moveScroll));
		if (moveScroll == maxScroll) followLatest = true;
		if (rows == 0) {
			g.text(font, Texts.t("sidebar.no_moves"), x, top + 2, 0xFF808080, false);
			return;
		}
		for (int i = 0; i < visible && moveScroll + i < rows; i++) {
			int r = moveScroll + i;
			int yy = top + 2 + i * ROW;
			boolean lastRow = r == rows - 1;
			g.text(font, (r + 1) + ".", x, yy, 0xFF909090, false);
			String wm = moves.get(r * 2);
			g.text(font, wm, x + 22, yy, lastRow && moves.size() % 2 == 1 ? 0xFFFFFFFF : 0xFFD0D0D0, false);
			if (r * 2 + 1 < moves.size()) {
				g.text(font, moves.get(r * 2 + 1), x + 22 + (w - 26) / 2, yy, lastRow ? 0xFFFFFFFF : 0xFFD0D0D0, false);
			}
		}
		// Scrollbalken
		if (maxScroll > 0) {
			int h = bottom - top;
			int barH = Math.max(6, h * visible / rows);
			int barY = top + (h - barH) * moveScroll / maxScroll;
			g.fill(x + w, barY, x + w + 2, barY + barH, 0xFFA0A0A0);
		}
	}

	@Override
	public void removed() {
		if (keepView) {
			super.removed();
			return;
		}
		MiniBoardView.close();
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
