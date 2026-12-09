package de.luckychess.gametest;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.board.BigBoard;
import de.luckychess.board.BoardManager;
import de.luckychess.board.BoardStorage;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.client.screen.ChessMenuScreen;
import de.luckychess.client.screen.MiniBoardScreen;
import de.luckychess.client.screen.PromotionScreen;
import de.luckychess.client.view.MiniBoardView;
import de.luckychess.registry.ModRegistry;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Spielt LuckyChess im echten Client durch – mit echten Klicks, wo es geht.
 * Screenshots landen in build/run/clientGameTest/screenshots.
 */
public class LuckyChessClientGameTest implements FabricClientGameTest {
	private static final int Y = 100;

	@Override
	public void runTest(ClientGameTestContext ctx) {
		ctx.getInput().resizeWindow(1280, 720);
		TestWorldSave save;
		// Screenshots für die README auf Englisch
		String lang = ctx.computeOnClient(mc -> mc.getLanguageManager().getSelected());
		check(lang.equals("en_us"), "Spielsprache ist nicht en_us: " + lang);
		try (TestSingleplayerContext world = ctx.worldBuilder().create()) {
			save = world.getWorldSave();
			TestServerContext server = world.getServer();
			server.runCommand("gamerule advance_time false");
			server.runCommand("time set noon");
			server.runCommand("gamemode creative @a");
			server.runCommand("fill -4 95 -4 20 110 20 air");

			bigBoardTests(ctx, server);
			miniBoardTests(ctx, server);
		}

		// ---- Welt neu laden: Spielstände müssen noch da sein ----
		try (TestSingleplayerContext world = save.open()) {
			TestServerContext server = world.getServer();
			ctx.waitTicks(40);
			String fen = server.computeOnServer(s -> {
				BigBoard b = BoardStorage.get(s.overworld()).byOrigin(new BlockPos(0, Y, 7));
				return b == null ? null : b.game().board().toFen() + "|" + b.game().phase();
			});
			check(fen != null && fen.endsWith("ENDED"), "Brett nach Neuladen nicht gefunden/falsch: " + fen);
			server.runCommand("tp @p -3 104 12 -140 35");
			flying(server);
			server.waitFor(s -> pieceCount(s) == 31, 200); // 32 minus geschlagener Bauer f7
			ctx.waitTicks(20);
			shot(ctx, "luckychess-06-nach-neuladen");
			String mini = server.computeOnServer(s -> s.overworld().getBlockEntity(new BlockPos(12, Y, 3)) instanceof MiniChessboardBlockEntity be
					? be.game().board().toFen() : null);
			check(mini != null && !mini.startsWith("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP"), "Mini-Brett-Spielstand nicht gespeichert: " + mini);

			// ---- Betonblock abbauen: Brett und Figuren verschwinden ----
			server.runCommand("setblock 2 " + Y + " 2 air");
			server.waitFor(s -> BoardStorage.get(s.overworld()).boards().isEmpty() && pieceCount(s) == 0, 100);
			ctx.waitTicks(10);
			shot(ctx, "luckychess-07-brett-zerstoert");
		}
	}

	// ======================================================================

	private void bigBoardTests(ClientGameTestContext ctx, TestServerContext server) {
		// 63 von 64 Blöcken per Befehl, (0,0) weiß -> Weiß kommt nach Süden (z > 7)
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				if (i == 3 && j == 7) continue;
				server.runCommand("setblock " + i + " " + Y + " " + j + " " + ((i + j) % 2 == 1 ? "black_concrete" : "white_concrete"));
			}
		}
		server.runCommand("setblock 3 " + (Y - 1) + " 7 stone");
		// letzten Block per echtem Rechtsklick setzen (prüft die Erkennung über das Mixin)
		server.runCommand("item replace entity @p weapon.mainhand with white_concrete");
		server.runCommand("tp @p 3.5 101 9.0");
		flying(server);
		ctx.waitTicks(10);
		look(ctx, new Vec3(3.5, 102.62, 9.0), new Vec3(3.5, 100.0, 7.6));
		ctx.waitTicks(2);
		ctx.getInput().pressKey(o -> o.keyUse);
		server.waitFor(s -> pieceCount(s) == 32, 100);
		BlockPos a1 = server.computeOnServer(s -> {
			List<BigBoard> boards = BoardStorage.get(s.overworld()).boards();
			return boards.size() == 1 ? boards.get(0).origin() : null;
		});
		check(new BlockPos(0, Y, 7).equals(a1), "a1 falsch erkannt: " + a1);
		server.runCommand("item replace entity @p weapon.mainhand with air");

		server.runCommand("tp @p -3 104 12 -140 35");
		flying(server);
		ctx.waitTicks(30);
		shot(ctx, "luckychess-01-brett-erkannt");

		// Figur rechtsklicken (nicht im Team) -> Menü
		server.runCommand("tp @p 4.5 103.5 5.5");
		flying(server);
		ctx.waitTicks(10);
		Vec3 eye = new Vec3(4.5, 103.5 + 1.62, 5.5);
		look(ctx, eye, new Vec3(4.5, 101.5, 6.5)); // Bauer e2
		ctx.waitTicks(2);
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> mc.gui.screen() instanceof ChessMenuScreen, 60);
		ctx.waitTicks(5);
		shot(ctx, "luckychess-02-team-menu");
		clickButton(ctx, "Join White");
		ctx.waitFor(mc -> mc.gui.screen() == null, 40);
		look(ctx, eye, new Vec3(4.5, 101.5, 6.5));
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> mc.gui.screen() instanceof ChessMenuScreen, 60);
		clickButton(ctx, "Join Black");
		ctx.waitFor(mc -> mc.gui.screen() == null, 40);
		server.waitFor(s -> game(s).phase() == ChessGame.Phase.RUNNING, 40);

		// e2 auswählen, e4 anklicken – echte Klicks
		look(ctx, eye, new Vec3(4.5, 101.5, 6.5));
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitTicks(8);
		shot(ctx, "luckychess-03-auswahl-partikel");
		look(ctx, eye, new Vec3(4.5, 101.0, 4.5)); // Feld e4 (Oberseite)
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitTicks(6);
		shot(ctx, "luckychess-04-animation");
		server.waitFor(s -> game(s).board().get(Move.square(4, 3)) != 0, 40);
		ctx.waitTicks(20);

		// Rest des Schäfermatts über die Server-Klicklogik
		String[] moves = {"e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7"};
		for (String mv : moves) {
			int from = Move.square(mv.charAt(0) - 'a', mv.charAt(1) - '1');
			int to = Move.square(mv.charAt(2) - 'a', mv.charAt(3) - '1');
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				BigBoard b = BoardStorage.get(level).boards().get(0);
				ServerPlayer p = s.getPlayerList().getPlayers().get(0);
				BoardManager.onSquareClicked(p, level, b, from);
				BoardManager.onSquareClicked(p, level, b, to);
			});
			ctx.waitTicks(16);
		}
		String phase = server.computeOnServer(s -> game(s).phase() + " " + game(s).toTag().getStringOr("resultKind", "") + " " + game(s).toTag().getBooleanOr("winnerWhite", false));
		check(phase.equals("ENDED checkmate true"), "Schachmatt nicht erkannt: " + phase);
		server.runCommand("tp @p -3 104 12 -140 35");
		flying(server);
		ctx.waitTicks(30);
		shot(ctx, "luckychess-05-schachmatt");

		// Umwandlungs-Menü einmal anzeigen
		ctx.setScreen(() -> new PromotionScreen(true, t -> { }));
		ctx.waitTicks(5);
		shot(ctx, "luckychess-05b-umwandlung");
		ctx.setScreen(() -> null);
	}

	private void miniBoardTests(ClientGameTestContext ctx, TestServerContext server) {
		BlockPos pos = new BlockPos(12, Y, 3);
		server.runCommand("setblock 12 " + (Y - 1) + " 3 stone");
		server.runCommand("setblock 12 " + Y + " 3 luckychess:mini_chessboard[facing=south]");
		server.runCommand("tp @p 12.5 " + Y + " 5.5");
		flying(server);
		ctx.waitTicks(20);
		shot(ctx, "luckychess-08-mini-brett-welt");

		// Rechtsklick -> Draufsicht
		look(ctx, new Vec3(12.5, Y + 1.62, 5.5), new Vec3(12.5, Y + 0.12, 3.5));
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> mc.gui.screen() instanceof MiniBoardScreen, 60);
		ctx.waitTicks(10);
		shot(ctx, "luckychess-09-draufsicht");
		clickButton(ctx, "Join White");
		ctx.waitTicks(5);
		clickButton(ctx, "Join Black");
		ctx.waitTicks(10);

		// e2 anklicken (Mausposition aus der Kamera-Projektion), dann e4
		clickSquare(ctx, pos, Move.square(4, 1));
		ctx.waitTicks(5);
		int sel = ctx.computeOnClient(mc -> MiniBoardView.selected);
		check(sel == Move.square(4, 1), "Mini: e2 nicht ausgewählt (" + sel + ")");
		shot(ctx, "luckychess-10-draufsicht-auswahl");
		clickSquare(ctx, pos, Move.square(4, 3));
		server.waitFor(s -> s.overworld().getBlockEntity(pos) instanceof MiniChessboardBlockEntity be
				&& be.game().board().get(Move.square(4, 3)) != 0, 40);
		ctx.waitTicks(10);
		shot(ctx, "luckychess-11-draufsicht-zug");

		// ESC verlässt die Ansicht
		ctx.getInput().pressKey(InputConstants.KEY_ESCAPE);
		ctx.waitFor(mc -> mc.gui.screen() == null && !MiniBoardView.isActive(), 40);
		ctx.waitTicks(5);
		shot(ctx, "luckychess-12-nach-esc");
	}

	// ======================================================================

	private static ChessGame game(MinecraftServer s) {
		return BoardStorage.get(s.overworld()).boards().get(0).game();
	}

	private static int pieceCount(MinecraftServer s) {
		return s.overworld().getEntities(ModRegistry.CHESS_PIECE, e -> !e.isRemoved()).size();
	}

	private static void flying(TestServerContext server) {
		server.runOnServer(s -> {
			for (ServerPlayer p : s.getPlayerList().getPlayers()) {
				p.getAbilities().flying = true;
				p.onUpdateAbilities();
			}
		});
	}

	private static void look(ClientGameTestContext ctx, Vec3 eye, Vec3 target) {
		Vec3 d = target.subtract(eye);
		float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
		float pitch = (float) Math.toDegrees(-Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
		ctx.getInput().lookAt(yaw, pitch);
		ctx.waitTick();
	}

	private static void check(boolean ok, String msg) {
		if (!ok) throw new AssertionError(msg);
	}

	/** Screenshot ohne Hinweis-Popups (z. B. "New Recipe Unlocked"). */
	private static void shot(ClientGameTestContext ctx, String name) {
		ctx.runOnClient(mc -> mc.gui.toastManager().clear());
		ctx.waitTick();
		ctx.takeScreenshot(name);
	}

	/** Klickt einen Knopf mit diesem Text wie ein Spieler (echte Mausposition). */
	private static void clickButton(ClientGameTestContext ctx, String text) {
		double[] p = ctx.computeOnClient(mc -> {
			for (GuiEventListener l : mc.gui.screen().children()) {
				if (l instanceof AbstractWidget w && w.visible && w.active && w.getMessage().getString().equals(text)) {
					double sc = mc.getWindow().getGuiScale();
					return new double[]{(w.getX() + w.getWidth() / 2.0) * sc, (w.getY() + w.getHeight() / 2.0) * sc};
				}
			}
			return null;
		});
		check(p != null, "Knopf nicht gefunden/aktiv: " + text);
		ctx.getInput().setCursorPos(p[0], p[1]);
		ctx.waitTick();
		ctx.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		ctx.waitTick();
	}

	/** Projiziert die Feldmitte auf den Bildschirm und klickt dort. */
	private static void clickSquare(ClientGameTestContext ctx, BlockPos pos, int sq) {
		double[] p = ctx.computeOnClient(mc -> {
			Vec3 world = Vec3.atLowerCornerOf(pos).add(MiniBoardView.squareCenterLocal(mc.level.getBlockState(pos), sq));
			double[] g = MiniBoardView.project(world, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
			double sc = mc.getWindow().getGuiScale();
			return new double[]{g[0] * sc, g[1] * sc};
		});
		ctx.getInput().setCursorPos(p[0], p[1]);
		ctx.waitTick();
		ctx.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		ctx.waitTick();
	}

	@SuppressWarnings("unused")
	private static Minecraft mc() {
		return Minecraft.getInstance();
	}
}
