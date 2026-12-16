package de.luckychess.client.gui;

import java.util.List;

import de.luckychess.LuckyChess;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Piece;
import de.luckychess.style.BoardStyle;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Gemeinsame Zeichen-Helfer für 2D-Brett, Seitenleiste und HUD. */
public final class ChessGui {
	private ChessGui() {}

	/** Feld-Texturen der 2D-Ansicht je Stil: {dunkel, hell}. */
	private static final Identifier[][] SQUARES = new Identifier[BoardStyle.values().length][2];
	private static final String[] NAMES = {"", "pawn", "knight", "bishop", "rook", "queen", "king"};
	private static final Identifier[][] ICONS = new Identifier[2][7];

	static {
		for (BoardStyle s : BoardStyle.values()) {
			SQUARES[s.ordinal()][0] = LuckyChess.id("textures/gui/boards/" + s.id() + "_dark.png");
			SQUARES[s.ordinal()][1] = LuckyChess.id("textures/gui/boards/" + s.id() + "_light.png");
		}
		for (int t = 1; t <= 6; t++) {
			ICONS[0][t] = LuckyChess.id("textures/gui/pieces/white_" + NAMES[t] + ".png");
			ICONS[1][t] = LuckyChess.id("textures/gui/pieces/black_" + NAMES[t] + ".png");
		}
	}

	/** Zeichnet ein Feld der 2D-Ansicht, die 16x16-Textur füllt das ganze Feld. */
	public static void square(GuiGraphicsExtractor g, BoardStyle style, boolean light, int x, int y, int size) {
		g.blit(RenderPipelines.GUI_TEXTURED, SQUARES[style.ordinal()][light ? 1 : 0], x, y, 0f, 0f, size, size, size, size);
	}

	/** Rahmenfarbe des 2D-Brettes (Durchschnitt der Seitentextur des Blocks). */
	public static int frameColor(BoardStyle style) {
		return switch (style) {
			case CLASSIC -> 0xFF6D4D33;
			case WOOD -> 0xFF55361F;
			case MARBLE -> 0xFF43454B;
			case TOURNAMENT -> 0xFF3B4F2C;
			case ICE -> 0xFF3D6FA1;
			case NETHER -> 0xFF321012;
			case END -> 0xFF231533;
			case OCEAN -> 0xFF15475B;
		};
	}

	/** Schriftfarbe der Koordinaten: auf hellen Feldern die Rahmenfarbe, auf dunklen fast Weiß. */
	public static int coordColor(BoardStyle style, boolean light) {
		return light ? frameColor(style) : 0xFFF4F0E4;
	}

	/** Zeichnet ein Figurensymbol (48x48-Textur) skaliert auf {@code size} Pixel. */
	public static void piece(GuiGraphicsExtractor g, int piece, int x, int y, int size) {
		int type = Piece.type(piece);
		if (type < 1 || type > 6) return;
		Identifier id = ICONS[Piece.isWhite(piece) ? 0 : 1][type];
		g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, size, size, size, size);
	}

	/**
	 * Geschlagene Figuren, die {@code byWhite} geschlagen hat (also Figuren der
	 * anderen Farbe), kleine Symbole nebeneinander, danach "+N" bei Materialvorteil.
	 *
	 * @return Breite in Pixeln
	 */
	public static int captured(GuiGraphicsExtractor g, Font font, ChessGame game, boolean byWhite, int x, int y, int size, int maxWidth) {
		List<Integer> list = game.capturedPieces();
		// nach Wert sortiert wie üblich: Bauern zuerst
		int[] order = {Piece.PAWN, Piece.KNIGHT, Piece.BISHOP, Piece.ROOK, Piece.QUEEN};
		int step = Math.max(3, size * 5 / 8), cx = x;
		for (int type : order) {
			for (int p : list) {
				if (Piece.type(p) != type || Piece.isWhite(p) == byWhite) continue;
				if (cx - x + size > maxWidth - 14) break;
				piece(g, p, cx, y, size);
				cx += step;
			}
		}
		if (cx != x) cx += size - step;
		int balance = game.board().materialBalance() * (byWhite ? 1 : -1);
		if (balance > 0) {
			String s = "+" + balance;
			g.text(font, s, cx + 2, y + (size - 8) / 2, 0xFFE0E0E0, true);
			cx += 2 + font.width(s);
		}
		return cx - x;
	}

	/** Kürzt einen Namen auf eine Breite (mit "…"). */
	public static String fit(Font font, String s, int width) {
		if (font.width(s) <= width) return s;
		while (s.length() > 1 && font.width(s + "…") > width) s = s.substring(0, s.length() - 1);
		return s + "…";
	}
}
