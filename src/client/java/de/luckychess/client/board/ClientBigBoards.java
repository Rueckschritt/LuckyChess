package de.luckychess.client.board;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import de.luckychess.client.render.Highlights;
import de.luckychess.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Was der Client über große Bretter in der Nähe weiß (vom Server per
 * {@link Payloads.BigBoardSync} geschickt). Daraus entstehen die Feld-Markierungen
 * und die kleine Anzeige im HUD. Kommt nur bei Änderungen – kein Senden pro Tick.
 */
public final class ClientBigBoards {
	private ClientBigBoards() {}

	/** Ein großes Brett aus Sicht des Clients. */
	public record Entry(BlockPos origin, Direction fileDir, Direction rankDir, ChessGame game, int selected, int[] kinds) {
		/** Weltposition des Betonblocks eines Feldes. */
		public BlockPos squarePos(int sq) {
			return origin.relative(fileDir, Move.file(sq)).relative(rankDir, Move.rank(sq));
		}

		/** Feld, auf dem eine Figur an dieser Weltposition steht (oder -1). */
		public int squareOfPiece(Vec3 p) {
			int dx = (int) Math.floor(p.x) - origin.getX(), dz = (int) Math.floor(p.z) - origin.getZ();
			if (Math.abs(p.y - (origin.getY() + 1)) > 0.6) return -1;
			int f = dx * fileDir.getStepX() + dz * fileDir.getStepZ();
			int r = dx * rankDir.getStepX() + dz * rankDir.getStepZ();
			return f < 0 || f > 7 || r < 0 || r > 7 ? -1 : Move.square(f, r);
		}

		/** Mitte des Brettes, auf der Oberfläche. */
		public Vec3 center() {
			Vec3 a = Vec3.atCenterOf(origin);
			return a.add((fileDir.getStepX() + rankDir.getStepX()) * 3.5, 0.5, (fileDir.getStepZ() + rankDir.getStepZ()) * 3.5);
		}
	}

	private static final Map<BlockPos, Entry> BOARDS = new HashMap<>();
	private static ClientLevel level;

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(Payloads.BigBoardSync.TYPE, (p, ctx) -> {
			checkLevel();
			ChessGame game = ChessGame.fromTag(p.game());
			// Markierungen nur hier berechnen (bei Änderung), nicht in jedem Bild
			int[] kinds = Highlights.compute(game, p.selected(), -1, new int[64]);
			BOARDS.put(p.origin(), new Entry(p.origin(), Direction.from3DDataValue(p.fileDir()), Direction.from3DDataValue(p.rankDir()),
					game, p.selected(), kinds));
		});
		ClientPlayNetworking.registerGlobalReceiver(Payloads.BigBoardRemove.TYPE, (p, ctx) -> BOARDS.remove(p.origin()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BOARDS.clear());
	}

	/** Beim Dimensionswechsel gehören die alten Bretter nicht mehr dazu. */
	private static void checkLevel() {
		ClientLevel now = Minecraft.getInstance().level;
		if (now != level) {
			BOARDS.clear();
			level = now;
		}
	}

	public static Collection<Entry> all() {
		checkLevel();
		return BOARDS.values();
	}

	public static Entry get(BlockPos origin) {
		checkLevel();
		return BOARDS.get(origin);
	}

	/** Nächstes Brett innerhalb von {@code range} Blöcken um {@code pos} (oder null). */
	public static Entry nearest(Vec3 pos, double range) {
		Entry best = null;
		double bestD = range * range;
		for (Entry e : all()) {
			double d = e.center().distanceToSqr(pos);
			if (d <= bestD) {
				bestD = d;
				best = e;
			}
		}
		return best;
	}
}
