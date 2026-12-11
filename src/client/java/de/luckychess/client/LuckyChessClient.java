package de.luckychess.client;

import de.luckychess.LuckyChess;
import de.luckychess.client.board.ClientBigBoards;
import de.luckychess.client.hud.BigBoardHud;
import de.luckychess.client.render.BoardOverlayRenderer;
import de.luckychess.client.model.ModelLayers;
import de.luckychess.client.bot.ClientBotStats;
import de.luckychess.client.render.BotMonsterRenderer;
import de.luckychess.client.render.ChessPieceRenderer;
import de.luckychess.client.render.MiniChessboardRenderer;
import de.luckychess.client.screen.ChessMenuScreen;
import de.luckychess.client.screen.MiniBoardScreen;
import de.luckychess.client.screen.PromotionScreen;
import de.luckychess.client.view.MiniBoardView;
import de.luckychess.net.Payloads;
import de.luckychess.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/** Client-Einstiegspunkt: Modelle, Renderer, Menüs und Draufsicht. */
public class LuckyChessClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayers.register();
		EntityRendererRegistry.register(ModRegistry.CHESS_PIECE, ChessPieceRenderer::new);
		EntityRendererRegistry.register(ModRegistry.BOT_MONSTER, BotMonsterRenderer::new);
		ClientBotStats.init();
		BlockEntityRendererRegistry.register(ModRegistry.MINI_CHESSBOARD_BE, MiniChessboardRenderer::new);

		// Pakete vom Server: Menüs öffnen
		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMenu.TYPE, (payload, ctx) ->
				ctx.client().gui.setScreen(new ChessMenuScreen(payload.ref(), payload.game())));

		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenPromotion.TYPE, (payload, ctx) ->
				ctx.client().gui.setScreen(new PromotionScreen(payload.white(),
						type -> ClientPlayNetworking.send(new Payloads.Promote(payload.ref(), type)))));

		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMiniView.TYPE, (payload, ctx) -> {
			// Blickrichtung (Weiß/Schwarz unten) ergibt sich laufend aus dem Team, siehe MiniBoardView
			MiniBoardView.open(payload.pos());
			ctx.client().gui.setScreen(new MiniBoardScreen(payload.pos()));
		});

		// Große Bretter: Zustand für Markierungen und HUD-Anzeige
		ClientBigBoards.init();
		LevelRenderEvents.COLLECT_SUBMITS.register(BoardOverlayRenderer::render);
		HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, LuckyChess.id("big_board_hud"), BigBoardHud::extract);
	}
}
