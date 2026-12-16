package de.luckychess.board;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import de.luckychess.bot.BotBrain;
import de.luckychess.chess.ChessGame;
import de.luckychess.entity.BotMonsterEntity;
import de.luckychess.chess.Move;
import de.luckychess.chess.Piece;
import de.luckychess.entity.ChessPieceEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Ein großes Schachbrett aus 8x8 Blöcken in zwei Farben in der Welt (siehe {@link BoardMaterial}).
 * <p>
 * Lage: {@link #origin} ist der Block von Feld a1. Von dort laufen die Linien
 * a→h in Richtung {@link #fileDir} und die Reihen 1→8 in Richtung {@link #rankDir}.
 * Weiß sitzt also hinter Reihe 1 und schaut in Richtung {@code rankDir}.
 */
public final class BigBoard {
	private final BlockPos origin;
	private final Direction fileDir;
	private final Direction rankDir;
	/** Blöcke der dunklen Felder (wie a1) und der hellen Felder. */
	private final Block darkBlock;
	private final Block lightBlock;
	private ChessGame game;

	// --- Laufzeitdaten (werden nicht gespeichert) ---------------------------
	/** Figuren-Entities je Feld (nur Server). */
	final ChessPieceEntity[] pieces = new ChessPieceEntity[64];
	/** Ausgewählte Figur je Spieler. */
	final Map<UUID, Integer> selected = new HashMap<>();
	/** Wartende Bauernumwandlung je Spieler: {von, nach}. */
	final Map<UUID, int[]> pendingPromotion = new HashMap<>();
	/** Spieler in der Nähe, die den Brett-Zustand (für die Markierungen) bekommen. */
	final Set<UUID> watchers = new HashSet<>();
	/** Spielstand hat sich geändert -> am Ende des Ticks an alle Beobachter schicken. */
	boolean syncDirty;
	/** Rechnet die Züge des Bot-Gegners. */
	final BotBrain brain = new BotBrain();
	/** Das Monster hinter dem Brett (nur im Bot-Spiel). */
	BotMonsterEntity monster;
	private boolean removed;

	public BigBoard(BlockPos origin, Direction fileDir, Direction rankDir, Block darkBlock, Block lightBlock, ChessGame game) {
		this.origin = origin.immutable();
		this.fileDir = fileDir;
		this.rankDir = rankDir;
		this.darkBlock = darkBlock;
		this.lightBlock = lightBlock;
		this.game = game;
	}

	public BlockPos origin() {
		return origin;
	}

	public Direction fileDir() {
		return fileDir;
	}

	public Direction rankDir() {
		return rankDir;
	}

	public ChessGame game() {
		return game;
	}

	public boolean isRemoved() {
		return removed;
	}

	void markRemoved() {
		removed = true;
	}

	// --- Geometrie ----------------------------------------------------------

	/** Weltposition des Blocks eines Feldes. */
	public BlockPos squarePos(int sq) {
		return origin.relative(fileDir, Move.file(sq)).relative(rankDir, Move.rank(sq));
	}

	/** Standpunkt einer Figur (Mitte oben auf dem Feld). */
	public Vec3 pieceSpot(int sq) {
		return Vec3.atBottomCenterOf(squarePos(sq).above());
	}

	/** Mitte des Brettes (oben). */
	public Vec3 center() {
		Vec3 a = Vec3.atBottomCenterOf(squarePos(0).above());
		Vec3 h = Vec3.atBottomCenterOf(squarePos(63).above());
		return a.add(h).scale(0.5);
	}

	/** Feldindex für eine Blockposition auf dem Brett, sonst -1. */
	public int squareAt(BlockPos pos) {
		if (pos.getY() != origin.getY()) return -1;
		int dx = pos.getX() - origin.getX();
		int dz = pos.getZ() - origin.getZ();
		int file = dx * fileDir.getStepX() + dz * fileDir.getStepZ();
		int rank = dx * rankDir.getStepX() + dz * rankDir.getStepZ();
		if (file < 0 || file > 7 || rank < 0 || rank > 7) return -1;
		return Move.square(file, rank);
	}

	public boolean contains(BlockPos pos) {
		return squareAt(pos) >= 0;
	}

	/** Überlappt dieses Brett mit einem 8x8-Bereich ab (minX, y, minZ)? */
	public boolean overlaps(int minX, int y, int minZ) {
		if (y != origin.getY()) return false;
		BlockPos a = squarePos(0), b = squarePos(63);
		int bx0 = Math.min(a.getX(), b.getX()), bx1 = Math.max(a.getX(), b.getX());
		int bz0 = Math.min(a.getZ(), b.getZ()), bz1 = Math.max(a.getZ(), b.getZ());
		return minX <= bx1 && minX + 7 >= bx0 && minZ <= bz1 && minZ + 7 >= bz0;
	}

	/** Platz des Monsters: mittig hinter der Grundreihe seiner Farbe. */
	public Vec3 monsterSpot(boolean white) {
		Vec3 a1 = Vec3.atBottomCenterOf(origin.above());
		double r = white ? -2.2 : 9.2;
		return a1.add(fileDir.getStepX() * 3.5 + rankDir.getStepX() * r, 0, fileDir.getStepZ() * 3.5 + rankDir.getStepZ() * r);
	}

	/** Blickrichtung (Yaw) der Figuren einer Farbe: sie schauen zum Gegner. */
	public float yawFor(boolean white) {
		return (white ? rankDir : rankDir.getOpposite()).toYRot();
	}

	/** Welcher Block gehört auf dieses Feld? (a1 ist ein dunkles Feld) */
	public Block expectedBlock(int sq) {
		return (Move.file(sq) + Move.rank(sq)) % 2 == 0 ? darkBlock : lightBlock;
	}

	/** Liegen noch alle 64 Blöcke richtig? */
	public boolean isIntact(Level level) {
		for (int sq = 0; sq < 64; sq++) {
			if (!level.getBlockState(squarePos(sq)).is(expectedBlock(sq))) return false;
		}
		return true;
	}

	/** Ist der ganze Bereich des Brettes geladen (Blöcke und Entities)? */
	public boolean isLoaded(Level level) {
		return level.isLoaded(squarePos(0)) && level.isLoaded(squarePos(63))
				&& level.isLoaded(squarePos(7)) && level.isLoaded(squarePos(56));
	}

	/** Zeigt die Figur auf diesem Feld eine Figur dieser Farbe? */
	public boolean hasOwnPiece(int sq, boolean white) {
		int p = game.board().get(sq);
		return p != Piece.EMPTY && Piece.isWhite(p) == white;
	}

	// --- Speichern ----------------------------------------------------------

	public CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		tag.putInt("x", origin.getX());
		tag.putInt("y", origin.getY());
		tag.putInt("z", origin.getZ());
		tag.putInt("file", fileDir.get3DDataValue());
		tag.putInt("rank", rankDir.get3DDataValue());
		tag.putString("dark", BuiltInRegistries.BLOCK.getKey(darkBlock).toString());
		tag.putString("light", BuiltInRegistries.BLOCK.getKey(lightBlock).toString());
		tag.put("game", game.toTag());
		return tag;
	}

	public static BigBoard fromTag(CompoundTag tag) {
		BlockPos pos = new BlockPos(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0));
		Direction file = Direction.from3DDataValue(tag.getIntOr("file", Direction.EAST.get3DDataValue()));
		Direction rank = Direction.from3DDataValue(tag.getIntOr("rank", Direction.SOUTH.get3DDataValue()));
		// Bretter aus Version 1.2.0 und älter haben keine Blockangabe: immer schwarzer + weißer Beton
		Block dark = blockFromTag(tag, "dark", Blocks.CONCRETE.black());
		Block light = blockFromTag(tag, "light", Blocks.CONCRETE.white());
		return new BigBoard(pos, file, rank, dark, light, ChessGame.fromTag(tag.getCompoundOrEmpty("game")));
	}

	private static Block blockFromTag(CompoundTag tag, String key, Block fallback) {
		Identifier id = Identifier.tryParse(tag.getStringOr(key, ""));
		return id == null ? fallback : BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
	}
}
