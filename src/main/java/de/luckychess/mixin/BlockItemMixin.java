package de.luckychess.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import de.luckychess.board.BoardManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;

/**
 * Fabric API hat kein Ereignis "Block wurde gesetzt". Deshalb hängen wir uns an
 * das Ende von {@link BlockItem#place}, um nach jedem gesetzten Betonblock zu
 * prüfen, ob dadurch ein vollständiges Schachbrett entstanden ist.
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	@Inject(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
	private void luckychess$afterPlace(BlockPlaceContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
		if (cir.getReturnValue().consumesAction() && ctx.getLevel() instanceof ServerLevel level) {
			BoardManager.onBlockPlaced(level, ctx.getClickedPos(), ctx.getPlayer());
		}
	}
}
