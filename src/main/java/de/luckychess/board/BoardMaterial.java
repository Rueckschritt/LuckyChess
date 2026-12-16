package de.luckychess.board;

import java.util.IdentityHashMap;
import java.util.Map;

import de.luckychess.ServerConfig;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Woraus ein großes Schachbrett gebaut werden darf: zwei verschiedene der 16 Farben
 * desselben Materials. Gemischte Materialien (z. B. Wolle + Beton) zählen nicht.
 * Wolle und Terrakotta nur, wenn der Server es erlaubt – sonst würden Deko-Fußböden zu Brettern.
 * Das gilt nur beim Erkennen; schon vorhandene Bretter bleiben bestehen.
 */
public enum BoardMaterial {
	CONCRETE, TERRACOTTA, WOOL;

	private static final Map<Block, BoardMaterial> BY_BLOCK = new IdentityHashMap<>();

	static {
		Blocks.CONCRETE.forEach(b -> BY_BLOCK.put(b, CONCRETE));
		Blocks.DYED_TERRACOTTA.forEach(b -> BY_BLOCK.put(b, TERRACOTTA));
		Blocks.WOOL.forEach(b -> BY_BLOCK.put(b, WOOL));
	}

	/** Material eines Blocks oder null, wenn er nicht für ein Brett taugt. */
	public static BoardMaterial of(Block block) {
		BoardMaterial m = BY_BLOCK.get(block);
		return m == CONCRETE || ServerConfig.allowWoolAndTerracottaBoards() ? m : null;
	}

	/** Dürfen diese beiden Blöcke zusammen ein Schachmuster bilden? */
	public static boolean canPair(Block a, Block b) {
		return a != b && of(a) != null && of(a) == of(b);
	}
}
