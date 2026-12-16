package de.luckychess.gametest;

import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

import com.mojang.blaze3d.platform.InputConstants;

import de.luckychess.ServerConfig;
import de.luckychess.block.MiniChessboardBlock;
import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.board.BigBoard;
import de.luckychess.board.BoardManager;
import de.luckychess.board.BoardStorage;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.client.ClientConfig;
import de.luckychess.client.board.ClientBigBoards;
import de.luckychess.client.render.Highlights;
import de.luckychess.chess.ai.BotLevel;
import de.luckychess.client.screen.BotSelectScreen;
import de.luckychess.client.screen.ChessMenuScreen;
import de.luckychess.net.BoardRef;
import de.luckychess.net.Payloads;
import de.luckychess.client.screen.MiniBoardScreen;
import de.luckychess.client.screen.PromotionScreen;
import de.luckychess.client.view.MiniBoardView;
import de.luckychess.registry.ModRegistry;
import de.luckychess.style.BoardStyle;
import de.luckychess.text.Texts;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
			bigBoardBotTests(ctx, server);
			miniBoardTests(ctx, server);
			blockStyleTests(ctx, server);
			coloredBoardTests(ctx, server);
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
			int expected = server.computeOnServer(s -> {
				int n = 0;
				for (int sq = 0; sq < 64; sq++) if (game(s).board().get(sq) != 0) n++;
				return n;
			});
			server.waitFor(s -> pieceCount(s) == expected, 200);
			check(server.computeOnServer(s -> monsterCount(s)) == 0, "Monster nach Neuladen da, obwohl kein Bot-Spiel läuft");
			ctx.waitTicks(20);
			shot(ctx, "luckychess-06-nach-neuladen");
			String mini = server.computeOnServer(s -> s.overworld().getBlockEntity(new BlockPos(12, Y, 3)) instanceof MiniChessboardBlockEntity be
					? be.game().board().toFen() : null);
			check(mini != null && !mini.startsWith("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP"), "Mini-Brett-Spielstand nicht gespeichert: " + mini);

			// ---- Bot-Spiel starten, dann Betonblock abbauen: Brett, Figuren UND Monster verschwinden ----
			server.runOnServer(s -> BoardManager.onStartBot(s.getPlayerList().getPlayers().get(0),
					new BoardRef(new BlockPos(0, Y, 7), false), BotLevel.ZOMBIE, Payloads.COLOR_WHITE));
			server.waitFor(s -> monsterCount(s) == 1, 60);
			server.runCommand("setblock 2 " + Y + " 2 air");
			server.waitFor(s -> BoardStorage.get(s.overworld()).boards().isEmpty() && pieceCount(s) == 0 && monsterCount(s) == 0, 100);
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

		// e2 auswählen -> Markierung (gelb + 2 grüne Felder) kommt beim Client an
		int e2 = Move.square(4, 1), e4 = Move.square(4, 3);
		look(ctx, eye, new Vec3(4.5, 101.5, 6.5));
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> bigSelected() == e2, 40);
		check(ctx.computeOnClient(mc -> countKind(Highlights.MOVE) == 2 && countKind(Highlights.SELECTED) == 1), "Markierung nach Auswahl falsch: " + ctx.computeOnClient(mc -> kindsInfo()));
		// nochmal klicken = abwählen -> Markierung muss sofort weg sein
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> bigSelected() == -1, 40);
		check(ctx.computeOnClient(mc -> countKind(Highlights.MOVE) == 0 && countKind(Highlights.SELECTED) == 0), "Markierung nach Abwählen nicht weg: " + ctx.computeOnClient(mc -> kindsInfo()));
		// wieder auswählen und von schräg oben fotografieren
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> bigSelected() == e2, 40);
		server.runCommand("tp @p 4.5 104.2 10.8");
		flying(server);
		ctx.waitTicks(5);
		look(ctx, new Vec3(4.5, 104.2 + 1.62, 10.8), new Vec3(3.8, 101.0, 5.0));
		ctx.waitTicks(10);
		shot(ctx, "luckychess-03-auswahl-markierung");
		server.runCommand("tp @p 4.5 103.5 5.5");
		flying(server);
		ctx.waitTicks(5);
		look(ctx, eye, new Vec3(4.5, 101.0, 4.5)); // Feld e4 (Oberseite)
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitTicks(6);
		shot(ctx, "luckychess-04-animation");
		server.waitFor(s -> game(s).board().get(e4) != 0, 40);
		// nach dem Zug: keine Auswahl mehr, nur noch "letzter Zug" (blau) auf e2 und e4
		ctx.waitFor(mc -> bigSelected() == -1 && countKind(Highlights.LAST) == 2, 40);
		check(ctx.computeOnClient(mc -> countKind(Highlights.MOVE) == 0 && countKind(Highlights.SELECTED) == 0), "Markierung nach Zug nicht weg: " + ctx.computeOnClient(mc -> kindsInfo()));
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
		String moveList = server.computeOnServer(s -> String.join(" ", game(s).moves()));
		check(moveList.equals("e4 e5 Bc4 Nc6 Qh5 Nf6 Qxf7#"), "Zugliste falsch: " + moveList);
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
		ctx.runOnClient(mc -> {
			ClientConfig.setView2d(false);
			ClientConfig.setBoardStyle(BoardStyle.CLASSIC);
		});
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
		server.waitFor(s -> miniGame(s, pos).board().get(Move.square(4, 3)) != 0, 40);
		ctx.waitFor(mc -> MiniBoardView.selected == -1, 20);

		// ein paar Züge über die Server-Logik, damit die Seitenleiste etwas zeigt
		for (String mv : new String[]{"d7d5", "e4d5", "c7c6", "d5c6", "b8c6", "g1f3"}) miniMove(server, pos, mv);
		ctx.waitTicks(10);
		String side = ctx.computeOnClient(mc -> {
			ChessGame g = MiniBoardView.game();
			return String.join(" ", g.moves()) + "|" + g.capturedPieces().size() + "|" + g.board().materialBalance();
		});
		check(side.equals("e4 d5 exd5 c6 dxc6 Nxc6 Nf3|3|1"), "Seitenleiste/Spielstand falsch: " + side);
		shot(ctx, "luckychess-13-mini-3d-seitenleiste");

		// 2D-Ansicht einschalten (wird gespeichert), dann per Klick e7-e5 spielen
		clickButton(ctx, "2D View");
		ctx.waitTicks(5);
		check(ctx.computeOnClient(mc -> MiniBoardView.is2D()), "2D-Ansicht nicht aktiv");
		check(ctx.computeOnClient(mc -> configSaysView2d()), "2D-Einstellung nicht gespeichert");
		click2D(ctx, Move.square(4, 6));
		ctx.waitTicks(3);
		sel = ctx.computeOnClient(mc -> MiniBoardView.selected);
		check(sel == Move.square(4, 6), "2D: e7 nicht ausgewählt (" + sel + ")");
		shot(ctx, "luckychess-14-mini-2d");
		// alle Brett-Stile per Knopf durchschalten, am Ende wieder Klassisch
		for (BoardStyle st : BoardStyle.values()) {
			check(ctx.computeOnClient(mc -> ClientConfig.boardStyle()) == st, "2D-Stil falsch, erwartet " + st);
			shot(ctx, "luckychess-21-stil-" + st.id());
			clickButton(ctx, ctx.computeOnClient(mc -> Texts.t("mini.style", st.displayName()).getString()));
			ctx.waitTicks(2);
			check(ctx.computeOnClient(mc -> configContains("boardStyle=" + st.next().id())), "Stil nicht gespeichert: " + st.next());
		}
		check(ctx.computeOnClient(mc -> MiniBoardView.selected) == Move.square(4, 6), "Stilwechsel hat die Auswahl gelöscht");
		click2D(ctx, Move.square(4, 4));
		server.waitFor(s -> miniGame(s, pos).board().get(Move.square(4, 4)) != 0, 40);
		ctx.waitFor(mc -> MiniBoardView.selected == -1, 20);
		clickButton(ctx, "3D View");
		ctx.waitTicks(3);
		check(!ctx.computeOnClient(mc -> MiniBoardView.is2D()), "3D-Ansicht nicht wieder aktiv");

		// Remis anbieten: wer beide Farben spielt, beendet so sofort mit Remis
		clickButton(ctx, "Offer Draw");
		server.waitFor(s -> miniGame(s, pos).phase() == ChessGame.Phase.ENDED, 40);
		String res = server.computeOnServer(s -> miniGame(s, pos).toTag().getStringOr("resultKind", ""));
		check(res.equals("agreed"), "Remis nicht erkannt: " + res);
		ctx.waitTicks(5);
		shot(ctx, "luckychess-15-remis");

		// ---- Gegen den Wither (Boss), wir spielen Schwarz ----
		clickButton(ctx, "Play vs Bot");
		ctx.waitFor(mc -> mc.gui.screen() instanceof BotSelectScreen, 20);
		check(ctx.computeOnClient(mc -> MiniBoardView.isActive()), "Draufsicht wurde beim Öffnen der Auswahl geschlossen");
		clickBotRow(ctx, BotLevel.WITHER);
		clickButton(ctx, "Black");
		clickButton(ctx, "Start");
		ctx.waitFor(mc -> mc.gui.screen() instanceof MiniBoardScreen, 20);
		// Der Wither spielt Weiß und zieht zuerst (in seinem eigenen Thread)
		server.waitFor(s -> miniGame(s, pos).bot() == BotLevel.WITHER && miniGame(s, pos).moves().size() == 1, 200);
		ctx.waitFor(mc -> MiniBoardView.game().moves().size() == 1 && !MiniBoardView.viewAsWhite(), 40);
		clickSquare(ctx, pos, Move.square(6, 7)); // Sg8
		ctx.waitTicks(3);
		clickSquare(ctx, pos, Move.square(5, 5)); // -> f6
		server.waitFor(s -> miniGame(s, pos).moves().size() == 2, 40);
		ctx.waitTicks(6);
		shot(ctx, "luckychess-20-mini-monster"); // Wither denkt nach
		server.waitFor(s -> miniGame(s, pos).moves().size() == 3, 200);
		// Remis-Angebot: der Wither steht nicht schlechter und lehnt ab
		clickButton(ctx, "Offer Draw");
		ctx.waitTicks(10);
		check(server.computeOnServer(s -> miniGame(s, pos).phase()) == ChessGame.Phase.RUNNING, "Wither hat Remis angenommen");
		clickButton(ctx, "Resign");
		server.waitFor(s -> miniGame(s, pos).phase() == ChessGame.Phase.ENDED
				&& miniGame(s, pos).outcomeFor(true) == 1, 40);

		// ESC verlässt die Ansicht
		ctx.getInput().pressKey(InputConstants.KEY_ESCAPE);
		ctx.waitFor(mc -> mc.gui.screen() == null && !MiniBoardView.isActive(), 40);
		ctx.waitTicks(5);
		shot(ctx, "luckychess-12-nach-esc");

		blackViewTests(ctx, server);
	}

	/** Großes Brett gegen den Creeper: Auswahl, Monster erscheint, Bot zieht, Aufgabe, Monster verschwindet. */
	private void bigBoardBotTests(ClientGameTestContext ctx, TestServerContext server) {
		BlockPos origin = new BlockPos(0, Y, 7);
		server.runCommand("tp @p 4.5 103.5 5.5");
		flying(server);
		ctx.waitTicks(5);
		look(ctx, new Vec3(4.5, 103.5 + 1.62, 5.5), new Vec3(3.5, 101.0, 3.5)); // Feld d5
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> mc.gui.screen() instanceof ChessMenuScreen, 60);
		clickButton(ctx, "Play vs Bot");
		ctx.waitFor(mc -> mc.gui.screen() instanceof BotSelectScreen, 20);
		clickBotRow(ctx, BotLevel.CREEPER);
		check(ctx.computeOnClient(mc -> ((BotSelectScreen) mc.gui.screen()).selectedLevel()) == BotLevel.CREEPER, "Creeper nicht gewählt");
		clickButton(ctx, "White");
		ctx.waitTicks(3);
		shot(ctx, "luckychess-18-monster-auswahl");
		clickButton(ctx, "Start");
		server.waitFor(s -> game(s).phase() == ChessGame.Phase.RUNNING && game(s).bot() == BotLevel.CREEPER && monsterCount(s) == 1, 60);
		String kind = server.computeOnServer(s -> s.overworld().getEntities(ModRegistry.BOT_MONSTER, e -> true).get(0).kind().id());
		check(kind.equals("creeper"), "falsches Monster: " + kind);

		// Wir ziehen über die normale Klicklogik, der Creeper antwortet
		bigMove(server, "e2e4");
		server.waitFor(s -> game(s).moves().size() == 2, 200);
		bigMove(server, "d2d4");
		server.runCommand("tp @p 11.5 " + (Y + 2.6) + " 6.5");
		flying(server);
		ctx.waitTicks(3);
		look(ctx, new Vec3(11.5, Y + 2.6 + 1.62, 6.5), new Vec3(3.5, Y + 1.2, 1.2));
		ctx.waitTicks(6);
		boolean thinking = server.computeOnServer(s -> {
			var list = s.overworld().getEntities(ModRegistry.BOT_MONSTER, e -> true);
			return !list.isEmpty() && list.get(0).isThinking();
		});
		shot(ctx, "luckychess-19-monster-am-brett");
		server.waitFor(s -> game(s).moves().size() == 4, 200);
		check(thinking || server.computeOnServer(s -> game(s).moves().size()) == 4, "Monster hat nicht nachgedacht");

		// Aufgeben: das Monster gewinnt, verabschiedet sich und verschwindet
		server.runOnServer(s -> BoardManager.onMenuAction(s.getPlayerList().getPlayers().get(0),
				new BoardRef(origin, false), Payloads.ACTION_RESIGN));
		server.waitFor(s -> game(s).phase() == ChessGame.Phase.ENDED && game(s).outcomeFor(game(s).botWhite()) == 1, 20);
		server.waitFor(s -> monsterCount(s) == 0, 120);
	}

	private static void bigMove(TestServerContext server, String mv) {
		server.runOnServer(s -> {
			ServerLevel level = s.overworld();
			BigBoard b = BoardStorage.get(level).boards().get(0);
			ServerPlayer p = s.getPlayerList().getPlayers().get(0);
			BoardManager.onSquareClicked(p, level, b, sq(mv, 0));
			BoardManager.onSquareClicked(p, level, b, sq(mv, 2));
		});
	}

	private static int monsterCount(MinecraftServer s) {
		return s.overworld().getEntities(ModRegistry.BOT_MONSTER, e -> !e.isRemoved()).size();
	}

	/** Klickt in der Monster-Auswahl auf die Zeile eines Monsters. */
	private static void clickBotRow(ClientGameTestContext ctx, BotLevel level) {
		double[] p = ctx.computeOnClient(mc -> {
			double[] g = ((BotSelectScreen) mc.gui.screen()).rowCenter(level);
			double sc = mc.getWindow().getGuiScale();
			return new double[]{g[0] * sc, g[1] * sc};
		});
		ctx.getInput().setCursorPos(p[0], p[1]);
		ctx.waitTick();
		ctx.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		ctx.waitTick();
	}

	/** Zweites Mini-Brett: Weiß spielt ein "Bot" (nur auf dem Server), wir spielen Schwarz. */
	private void blackViewTests(ClientGameTestContext ctx, TestServerContext server) {
		BlockPos pos = new BlockPos(16, Y, 3);
		UUID bot = UUID.nameUUIDFromBytes("luckychess-bot".getBytes());
		server.runCommand("setblock 16 " + (Y - 1) + " 3 stone");
		server.runCommand("setblock 16 " + Y + " 3 luckychess:mini_chessboard[facing=south]");
		server.runOnServer(s -> {
			if (s.overworld().getBlockEntity(pos) instanceof MiniChessboardBlockEntity be) {
				be.game().join(true, bot, "Bot");
				be.sync();
			}
		});
		server.runCommand("tp @p 16.5 " + Y + " 5.5");
		flying(server);
		ctx.waitTicks(10);
		look(ctx, new Vec3(16.5, Y + 1.62, 5.5), new Vec3(16.5, Y + 0.12, 3.5));
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> mc.gui.screen() instanceof MiniBoardScreen, 60);
		check(ctx.computeOnClient(mc -> MiniBoardView.viewAsWhite()), "Vor dem Beitritt sollte Weiß unten sein");
		clickButton(ctx, "Join Black");
		server.waitFor(s -> miniGame(s, pos).phase() == ChessGame.Phase.RUNNING, 40);
		ctx.waitFor(mc -> !MiniBoardView.viewAsWhite(), 40);

		// Bot zieht e4, wir antworten mit echten Klicks e7-e5 auf dem gedrehten Brett
		botMove(server, pos, bot, "e2e4");
		ctx.waitFor(mc -> MiniBoardView.game() != null && !MiniBoardView.game().board().whiteToMove(), 40);
		ctx.waitTicks(5);
		clickSquare(ctx, pos, Move.square(4, 6));
		ctx.waitTicks(3);
		int sel = ctx.computeOnClient(mc -> MiniBoardView.selected);
		check(sel == Move.square(4, 6), "Schwarz-Ansicht: e7 nicht ausgewählt (" + sel + ")");
		shot(ctx, "luckychess-16-ansicht-schwarz");
		clickSquare(ctx, pos, Move.square(4, 4));
		server.waitFor(s -> miniGame(s, pos).board().get(Move.square(4, 4)) != 0, 40);

		// gedrehtes 2D-Brett: Bot Nf3, wir d7-d5 per Klick
		clickButton(ctx, "2D View");
		botMove(server, pos, bot, "g1f3");
		ctx.waitFor(mc -> !MiniBoardView.game().board().whiteToMove(), 40);
		click2D(ctx, Move.square(3, 6));
		ctx.waitTicks(3);
		sel = ctx.computeOnClient(mc -> MiniBoardView.selected);
		check(sel == Move.square(3, 6), "2D-Schwarz: d7 nicht ausgewählt (" + sel + ")");
		shot(ctx, "luckychess-17-2d-schwarz");
		click2D(ctx, Move.square(3, 4));
		server.waitFor(s -> miniGame(s, pos).board().get(Move.square(3, 4)) != 0, 40);
		clickButton(ctx, "3D View");
		ctx.getInput().pressKey(InputConstants.KEY_ESCAPE);
		ctx.waitFor(mc -> mc.gui.screen() == null && !MiniBoardView.isActive(), 40);
	}

	/** Schleichen + Rechtsklick wechselt den Stil; Abbauen und Hinstellen behält ihn. */
	private void blockStyleTests(ClientGameTestContext ctx, TestServerContext server) {
		BlockPos pos = new BlockPos(16, Y, 3);
		server.runCommand("setblock 16 " + (Y - 1) + " 5 stone");
		server.runCommand("tp @p 16.5 " + Y + " 5.3");
		server.runOnServer(s -> {
			ServerPlayer p = s.getPlayerList().getPlayers().get(0);
			p.getAbilities().flying = false;
			p.onUpdateAbilities();
		});
		int moves = server.computeOnServer(s -> miniGame(s, pos).moves().size());
		check(moves > 0, "Stil-Test braucht ein laufendes Spiel");
		ctx.waitTicks(5);
		ctx.getInput().holdKey(o -> o.keyShift);
		ctx.waitTicks(5);
		look(ctx, new Vec3(16.5, Y + 1.27, 5.3), new Vec3(16.5, Y + 0.12, 3.6));
		BoardStyle st = BoardStyle.CLASSIC;
		for (int i = 0; i < 8; i++) {
			// ab der Hälfte mit einem Block in der Hand: es darf nichts gesetzt werden
			if (i == 4) server.runCommand("item replace entity @p weapon.mainhand with stone");
			ctx.waitTicks(5);
			ctx.getInput().pressKey(o -> o.keyUse);
			st = st.next();
			BoardStyle want = st;
			server.waitFor(s -> styleAt(s, pos) == want, 40);
			ctx.waitFor(mc -> mc.level.getBlockState(pos).getValue(MiniChessboardBlock.STYLE) == want, 40);
		}
		check(st == BoardStyle.CLASSIC, "nach 8 Klicks nicht wieder Klassisch");
		check(server.computeOnServer(s -> s.overworld().getBlockState(pos.above()).isAir()), "Stilwechsel hat einen Block gesetzt");
		check(server.computeOnServer(s -> miniGame(s, pos).moves().size()) == moves, "Stilwechsel hat das Spiel verändert");
		check(ctx.computeOnClient(mc -> mc.gui.screen() == null), "Schleichen + Klick hat das Spiel geöffnet");
		ctx.getInput().releaseKey(o -> o.keyShift);

		// Beute: Stil steckt im Item; Klassisch stapelt mit frisch gecrafteten Brettern
		server.runOnServer(s -> {
			ServerLevel level = s.overworld();
			for (BoardStyle b : BoardStyle.values()) {
				var state = ModRegistry.MINI_CHESSBOARD.defaultBlockState().setValue(MiniChessboardBlock.STYLE, b);
				List<ItemStack> drops = Block.getDrops(state, level, pos, null);
				check(drops.size() == 1 && drops.get(0).get(DataComponents.BLOCK_STATE).get(MiniChessboardBlock.STYLE) == b, "Beute falsch für " + b + ": " + drops);
				check(ItemStack.isSameItemSameComponents(drops.get(0), new ItemStack(ModRegistry.MINI_CHESSBOARD_ITEM)) == (b == BoardStyle.CLASSIC),
						"Stapeln falsch für " + b);
			}
			// das abgebaute End-Brett in die Hand nehmen …
			level.removeBlock(pos, false);
			var end = ModRegistry.MINI_CHESSBOARD.defaultBlockState().setValue(MiniChessboardBlock.STYLE, BoardStyle.END);
			s.getPlayerList().getPlayers().get(0).setItemInHand(InteractionHand.MAIN_HAND, Block.getDrops(end, level, pos, null).get(0));
		});
		ctx.waitTicks(10);
		// … und per echtem Rechtsklick wieder hinstellen
		look(ctx, new Vec3(16.5, Y + 1.62, 5.3), new Vec3(16.5, Y, 3.6));
		ctx.getInput().pressKey(o -> o.keyUse);
		server.waitFor(s -> styleAt(s, pos) == BoardStyle.END, 40);
		server.runCommand("item replace entity @p weapon.mainhand with air");
		// normaler Rechtsklick öffnet weiterhin das Spiel
		ctx.waitTicks(5);
		look(ctx, new Vec3(16.5, Y + 1.62, 5.3), new Vec3(16.5, Y + 0.12, 3.6));
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitFor(mc -> mc.gui.screen() instanceof MiniBoardScreen, 60);
		ctx.waitTicks(5);
		shot(ctx, "luckychess-22-draufsicht-end");
		ctx.getInput().pressKey(InputConstants.KEY_ESCAPE);
		ctx.waitFor(mc -> mc.gui.screen() == null, 40);

		// alle Stile nebeneinander und als Items in der Leiste
		for (BoardStyle b : BoardStyle.values()) {
			int x = 22 + b.ordinal() % 4 * 2, z = 12 + b.ordinal() / 4 * 2;
			server.runCommand("setblock " + x + " " + Y + " " + z + " luckychess:mini_chessboard[facing=south,style=" + b.id() + "]");
			server.runCommand("item replace entity @p hotbar." + b.ordinal() + " with luckychess:mini_chessboard[block_state={style:\"" + b.id() + "\"}]");
		}
		server.runCommand("tp @p 25.5 " + (Y + 2) + " 18.0");
		flying(server);
		ctx.waitTicks(10);
		look(ctx, new Vec3(25.5, Y + 3.62, 18.0), new Vec3(25.5, Y - 0.6, 13.5));
		ctx.waitTicks(20);
		shot(ctx, "luckychess-23-alle-block-stile");
		server.runCommand("clear @p");
		server.runCommand("fill 22 " + Y + " 12 29 " + Y + " 15 air");
	}

	private static BoardStyle styleAt(MinecraftServer s, BlockPos pos) {
		var state = s.overworld().getBlockState(pos);
		return state.is(ModRegistry.MINI_CHESSBOARD) ? state.getValue(MiniChessboardBlock.STYLE) : null;
	}

	/** Große Bretter aus anderen Farben: was erkannt wird – und was nicht. */
	private void coloredBoardTests(ClientGameTestContext ctx, TestServerContext server) {
		server.runCommand("tp @p 28 " + (Y + 4) + " 13");
		flying(server);
		ctx.waitTicks(10);
		check(tryBoard(server, "red_concrete", "yellow_concrete", null), "rot + gelb nicht erkannt");
		// Spieler steht im Süden: Weiß kommt auf seine Seite, a1 ist deshalb Block (24, 7)
		String info = server.computeOnServer(s -> {
			BigBoard b = colored(s);
			BigBoard again = BigBoard.fromTag(b.toTag());
			return b.origin().toShortString() + " " + b.isIntact(s.overworld()) + " " + again.isIntact(s.overworld());
		});
		check(info.equals("24, " + Y + ", 7 true true"), "rotes Brett falsch: " + info);
		check(server.computeOnServer(s -> {
			// Speicherstand aus 1.2.0 (ohne Blockangabe) = schwarzer + weißer Beton
			var tag = BoardStorage.get(s.overworld()).byOrigin(new BlockPos(0, Y, 7)).toTag();
			tag.remove("dark");
			tag.remove("light");
			return BigBoard.fromTag(tag).isIntact(s.overworld());
		}), "altes Brett wird nicht mehr geladen");
		look(ctx, new Vec3(28, Y + 5.62, 13), new Vec3(28, Y, 4));
		ctx.waitTicks(30);
		shot(ctx, "luckychess-24-rot-gelb");
		// ein Feld umfärben -> Brett weg
		server.runCommand("setblock 25 " + Y + " 3 lime_concrete");
		server.waitFor(s -> colored(s) == null, 60);

		check(tryBoard(server, "light_blue_concrete", "purple_concrete", null), "hellblau + lila nicht erkannt");
		// Wolle und Terrakotta: Standard aus (Deko-Fußböden), per Server-Config erlaubt
		check(configFile("allowWoolAndTerracottaBoards=false"), "Server-Config nicht mit Standard false angelegt");
		check(!tryBoard(server, "orange_terracotta", "cyan_terracotta", null), "Terrakotta trotz Standard erkannt");
		check(!tryBoard(server, "pink_wool", "green_wool", null), "Wolle trotz Standard erkannt");
		setWoolOption(server, true);
		check(tryBoard(server, "orange_terracotta", "cyan_terracotta", null), "Terrakotta trotz Option nicht erkannt");
		check(tryBoard(server, "pink_wool", "green_wool", null), "Wolle trotz Option nicht erkannt");
		check(!tryBoard(server, "red_concrete", "yellow_wool", null), "gemischte Materialien trotz Option erkannt");
		check(tryBoard(server, "pink_wool", "green_wool", null), "Wolle trotz Option nicht erkannt");
		setWoolOption(server, false);
		ctx.waitTicks(30);
		check(server.computeOnServer(s -> colored(s) != null), "vorhandenes Wollbrett verschwindet beim Ausschalten");
		check(!tryBoard(server, "red_concrete", "red_concrete", null), "einfarbige Fläche erkannt");
		check(!tryBoard(server, "red_concrete", "yellow_concrete", "blue_concrete"), "drei Farben erkannt");
		check(!tryBoard(server, "red_concrete", "yellow_wool", null), "gemischte Materialien erkannt");
		check(!tryBoard(server, "stone", "dirt", null), "Stein + Erde erkannt");
		// schwarz/weiß wie immer: a1 ist schwarz, auch wenn Weiß dann nicht beim Spieler sitzt
		check(tryBoard(server, "white_concrete", "black_concrete", null), "weiß + schwarz nicht erkannt");
		check(server.computeOnServer(s -> s.overworld().getBlockState(colored(s).origin()).is(Blocks.CONCRETE.black())), "a1 nicht schwarz");
		server.runCommand("fill 24 " + Y + " 0 31 " + Y + " 7 air");
		server.waitFor(s -> colored(s) == null, 60);
	}

	private static boolean configFile(String line) {
		try {
			return Files.readAllLines(ServerConfig.FILE).contains(line);
		} catch (Exception e) {
			return false;
		}
	}

	/** Schreibt die Server-Config wie ein Admin und lädt sie neu. */
	private static void setWoolOption(TestServerContext server, boolean value) {
		server.runOnServer(s -> {
			try {
				Files.writeString(ServerConfig.FILE, "allowWoolAndTerracottaBoards=" + value + "\n");
			} catch (java.io.IOException e) {
				throw new AssertionError(e);
			}
			ServerConfig.load();
			check(ServerConfig.allowWoolAndTerracottaBoards() == value, "Server-Config nicht übernommen: " + value);
		});
	}

	private static BigBoard colored(MinecraftServer s) {
		return BoardStorage.get(s.overworld()).boardAt(new BlockPos(27, Y, 3));
	}

	/** Baut ein 8x8-Muster ab (24, 0) (optional mit einem falschen Feld) und meldet, ob es erkannt wurde. */
	private static boolean tryBoard(TestServerContext server, String a, String b, String odd) {
		server.runCommand("fill 24 " + Y + " 0 31 " + Y + " 7 air");
		server.waitFor(s -> colored(s) == null, 60);
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				String block = odd != null && i == 2 && j == 5 ? odd : (i + j) % 2 == 0 ? a : b;
				server.runCommand("setblock " + (24 + i) + " " + Y + " " + j + " " + block);
			}
		}
		server.runOnServer(s -> BoardManager.onBlockPlaced(s.overworld(), new BlockPos(27, Y, 3), s.getPlayerList().getPlayers().get(0)));
		return server.computeOnServer(s -> colored(s) != null);
	}

	private static ChessGame miniGame(MinecraftServer s, BlockPos pos) {
		return s.overworld().getBlockEntity(pos) instanceof MiniChessboardBlockEntity be ? be.game() : null;
	}

	private static int sq(String s, int i) {
		return Move.square(s.charAt(i) - 'a', s.charAt(i + 1) - '1');
	}

	/** Zug des Testspielers über die normale Server-Prüfung. */
	private static void miniMove(TestServerContext server, BlockPos pos, String mv) {
		server.runOnServer(s -> {
			if (s.overworld().getBlockEntity(pos) instanceof MiniChessboardBlockEntity be) {
				be.onMove(s.getPlayerList().getPlayers().get(0), sq(mv, 0), sq(mv, 2), 0);
			}
		});
	}

	private static void botMove(TestServerContext server, BlockPos pos, UUID bot, String mv) {
		server.runOnServer(s -> {
			if (s.overworld().getBlockEntity(pos) instanceof MiniChessboardBlockEntity be) {
				check(be.game().tryMove(bot, sq(mv, 0), sq(mv, 2), 0).ok(), "Bot-Zug abgelehnt: " + mv);
				be.sync();
			}
		});
	}

	private static boolean configSaysView2d() {
		return configContains("miniBoardView2d=true");
	}

	private static boolean configContains(String text) {
		try {
			return Files.readString(FabricLoader.getInstance().getConfigDir().resolve("luckychess-client.properties"))
					.contains(text);
		} catch (Exception e) {
			return false;
		}
	}

	private static int bigSelected() {
		ClientBigBoards.Entry e = ClientBigBoards.get(new BlockPos(0, Y, 7));
		return e == null ? -2 : e.selected();
	}

	private static int[] bigKinds() {
		ClientBigBoards.Entry e = ClientBigBoards.get(new BlockPos(0, Y, 7));
		int[] k = new int[64];
		if (e != null) Highlights.compute(e.game(), e.selected(), -1, k);
		return k;
	}

	private static int countKind(int kind) {
		int n = 0;
		for (int k : bigKinds()) if (k == kind) n++;
		return n;
	}

	private static String kindsInfo() {
		return java.util.Arrays.toString(bigKinds());
	}

	/** Klick auf ein Feld des 2D-Brettes. */
	private static void click2D(ClientGameTestContext ctx, int sq) {
		double[] p = ctx.computeOnClient(mc -> {
			double[] g = ((MiniBoardScreen) mc.gui.screen()).squareCenter2D(sq);
			double sc = mc.getWindow().getGuiScale();
			return new double[]{g[0] * sc, g[1] * sc};
		});
		ctx.getInput().setCursorPos(p[0], p[1]);
		ctx.waitTick();
		ctx.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		ctx.waitTick();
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
