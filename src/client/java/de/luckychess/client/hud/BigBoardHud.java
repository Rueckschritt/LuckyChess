package de.luckychess.client.hud;

import de.luckychess.chess.ChessGame;
import de.luckychess.client.board.ClientBigBoards;
import de.luckychess.client.gui.ChessGui;
import de.luckychess.text.Texts;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * Kleine Anzeige oben links, solange man an einem großen Brett steht:
 * wer am Zug ist, wer welche Farbe spielt und die geschlagenen Figuren.
 */
public final class BigBoardHud {
	private BigBoardHud() {}

	/** Anzeige erscheint im Umkreis von so vielen Blöcken um die Brettmitte. */
	private static final double RANGE = 16;

	public static void extract(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.gui.screen() != null) return;
		ClientBigBoards.Entry board = ClientBigBoards.nearest(mc.player.position(), RANGE);
		if (board == null) return;
		ChessGame game = board.game();
		if (game.phase() == ChessGame.Phase.WAITING) return;

		Font font = mc.font;
		int x = 4, y = 4, w = 150, h = 44;
		g.fill(x, y, x + w, y + h, 0x90000000);
		Component status = game.statusLine();
		int statusColor = game.phase() == ChessGame.Phase.ENDED ? 0xFFFFD866 : 0xFF88FF88;
		g.text(font, ChessGui.fit(font, status.getString(), w - 8), x + 4, y + 4, statusColor, true);
		row(g, font, game, true, x + 4, y + 16, w - 8);
		row(g, font, game, false, x + 4, y + 30, w - 8);
	}

	private static void row(GuiGraphicsExtractor g, Font font, ChessGame game, boolean white, int x, int y, int w) {
		boolean toMove = game.phase() == ChessGame.Phase.RUNNING && game.board().whiteToMove() == white;
		g.fill(x, y + 1, x + 6, y + 7, white ? 0xFFF2EBDD : 0xFF2E2D33);
		g.outline(x, y + 1, 6, 6, toMove ? 0xFFFFD633 : 0xFF808080);
		boolean taken = white ? game.white() != null : game.black() != null;
		String name = taken ? game.displayName(white).getString() : Texts.t("menu.free").getString();
		name = ChessGui.fit(font, name, 60);
		g.text(font, name, x + 9, y, toMove ? 0xFFFFFFFF : 0xFFB0B0B0, true);
		ChessGui.captured(g, font, game, white, x + 72, y - 2, 12, w - 72);
	}
}
