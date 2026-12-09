package de.luckychess.board;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;

import de.luckychess.LuckyChess;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Speichert alle großen Schachbretter einer Dimension inklusive Spielstand
 * (Datei {@code data/luckychess_boards.dat} im Weltordner). Minecraft schreibt
 * die Daten automatisch beim Speichern/Schließen der Welt.
 */
public final class BoardStorage extends SavedData {
	private static final Codec<BoardStorage> CODEC = CompoundTag.CODEC.xmap(BoardStorage::fromTag, BoardStorage::toTag);

	public static final SavedDataType<BoardStorage> TYPE = new SavedDataType<>(
			LuckyChess.id("boards"), BoardStorage::new, CODEC, null);

	private final List<BigBoard> boards = new ArrayList<>();

	public static BoardStorage get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TYPE);
	}

	public List<BigBoard> boards() {
		return boards;
	}

	public void add(BigBoard board) {
		boards.add(board);
		setDirty();
	}

	public void remove(BigBoard board) {
		boards.remove(board);
		setDirty();
	}

	/** Brett, zu dem dieser Block gehört (oder null). */
	public BigBoard boardAt(BlockPos pos) {
		for (BigBoard b : boards) {
			if (b.contains(pos)) return b;
		}
		return null;
	}

	/** Brett mit diesem a1-Block (oder null). */
	public BigBoard byOrigin(BlockPos origin) {
		for (BigBoard b : boards) {
			if (b.origin().equals(origin)) return b;
		}
		return null;
	}

	private CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		ListTag list = new ListTag();
		for (BigBoard b : boards) list.add(b.toTag());
		tag.put("boards", list);
		return tag;
	}

	private static BoardStorage fromTag(CompoundTag tag) {
		BoardStorage s = new BoardStorage();
		for (Tag t : tag.getListOrEmpty("boards")) {
			if (t instanceof CompoundTag c) s.boards.add(BigBoard.fromTag(c));
		}
		return s;
	}
}
