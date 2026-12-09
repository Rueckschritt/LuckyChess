package de.luckychess.net;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Verweis auf ein Spiel: großes Brett (Position = Feld a1) oder Mini-Schachbrett
 * (Position = Block). Die Dimension ist immer die des Spielers.
 */
public record BoardRef(BlockPos pos, boolean mini) {
	public static final StreamCodec<ByteBuf, BoardRef> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, BoardRef::pos,
			ByteBufCodecs.BOOL, BoardRef::mini,
			BoardRef::new);
}
