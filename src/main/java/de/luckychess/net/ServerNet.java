package de.luckychess.net;

import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.board.BoardManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Registriert alle Pakete und die Empfänger auf dem Server. */
public final class ServerNet {
	private ServerNet() {}

	public static void init() {
		// Server -> Client
		PayloadTypeRegistry.clientboundPlay().register(Payloads.OpenMenu.TYPE, Payloads.OpenMenu.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Payloads.OpenPromotion.TYPE, Payloads.OpenPromotion.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Payloads.OpenMiniView.TYPE, Payloads.OpenMiniView.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Payloads.BigBoardSync.TYPE, Payloads.BigBoardSync.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Payloads.BigBoardRemove.TYPE, Payloads.BigBoardRemove.CODEC);
		// Client -> Server
		PayloadTypeRegistry.serverboundPlay().register(Payloads.MenuAction.TYPE, Payloads.MenuAction.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Payloads.Promote.TYPE, Payloads.Promote.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Payloads.MiniMove.TYPE, Payloads.MiniMove.CODEC);

		// Alle Empfänger laufen auf dem Server-Thread; jede Eingabe wird geprüft.
		ServerPlayNetworking.registerGlobalReceiver(Payloads.MenuAction.TYPE, (payload, ctx) -> {
			ServerPlayer player = ctx.player();
			if (payload.ref().mini()) {
				if (player.level().getBlockEntity(payload.ref().pos()) instanceof MiniChessboardBlockEntity be) {
					be.onMenuAction(player, payload.action());
				}
			} else {
				BoardManager.onMenuAction(player, payload.ref(), payload.action());
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(Payloads.Promote.TYPE, (payload, ctx) ->
				BoardManager.onPromotionChosen(ctx.player(), payload.ref(), payload.pieceType()));
		ServerPlayNetworking.registerGlobalReceiver(Payloads.MiniMove.TYPE, (payload, ctx) -> {
			ServerPlayer player = ctx.player();
			if (player.level().getBlockEntity(payload.pos()) instanceof MiniChessboardBlockEntity be) {
				be.onMove(player, payload.from(), payload.to(), payload.promotion());
			}
		});
	}
}
