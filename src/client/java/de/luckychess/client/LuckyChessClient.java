package de.luckychess.client;

import de.luckychess.chess.ChessGame;
import de.luckychess.client.model.ModelLayers;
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
import net.minecraft.client.Minecraft;

/** Client-Einstiegspunkt: Modelle, Renderer, Menüs und Draufsicht. */
public class LuckyChessClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayers.register();
		EntityRendererRegistry.register(ModRegistry.CHESS_PIECE, ChessPieceRenderer::new);
		BlockEntityRendererRegistry.register(ModRegistry.MINI_CHESSBOARD_BE, MiniChessboardRenderer::new);

		// Pakete vom Server: Menüs öffnen
		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMenu.TYPE, (payload, ctx) ->
				ctx.client().gui.setScreen(new ChessMenuScreen(payload.ref(), payload.game())));

		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenPromotion.TYPE, (payload, ctx) ->
				ctx.client().gui.setScreen(new PromotionScreen(payload.white(),
						type -> ClientPlayNetworking.send(new Payloads.Promote(payload.ref(), type)))));

		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMiniView.TYPE, (payload, ctx) -> {
			Minecraft mc = ctx.client();
			// Schwarz-Spieler schauen von der schwarzen Seite, alle anderen von Weiß
			ChessGame game = null;
			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof de.luckychess.block.MiniChessboardBlockEntity be) {
				game = be.game();
			}
			boolean asWhite = game == null || mc.player == null || !game.isBlack(mc.player.getUUID()) || game.isWhite(mc.player.getUUID());
			MiniBoardView.open(payload.pos(), asWhite);
			mc.gui.setScreen(new MiniBoardScreen(payload.pos()));
		});
	}
}
