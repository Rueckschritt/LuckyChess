package de.luckychess.block;

import de.luckychess.board.ChessService;
import de.luckychess.net.Payloads;
import de.luckychess.style.BoardStyle;
import de.luckychess.text.Texts;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import de.luckychess.registry.ModRegistry;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Das craftbare Mini-Schachbrett (1 Block, flach). Die Mini-Figuren werden vom
 * Client gezeichnet ({@code MiniChessboardRenderer}). FACING zeigt zur Seite von Weiß
 * (also zum Spieler, der das Brett hingestellt hat), STYLE ist das Aussehen.
 */
public class MiniChessboardBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final EnumProperty<BoardStyle> STYLE = EnumProperty.create("style", BoardStyle.class);
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

	public MiniChessboardBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STYLE, BoardStyle.CLASSIC));
	}

	/**
	 * Schleichen + Rechtsklick wechselt den Stil – als Ereignis statt in useWithoutItem,
	 * weil Minecraft beim Schleichen mit einem Item in der Hand den Block gar nicht fragt.
	 */
	public static void registerStyleSwitch() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || player.isSpectator()
					|| !player.mayBuild() || !(state.getBlock() instanceof MiniChessboardBlock)) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer sp) {
				BlockState next = state.cycle(STYLE);
				level.setBlock(pos, next, Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.8f, 1.2f);
				ChessService.actionbar(sp, Texts.t("mini.style", next.getValue(STYLE).displayName()), ChatFormatting.YELLOW);
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Item-Komponente, die sich den Stil merkt (gleiches Format wie die Loot-Table). */
	public static BlockItemStateProperties styleComponent(BoardStyle style) {
		return BlockItemStateProperties.EMPTY.with(STYLE, style);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
		stack.set(DataComponents.BLOCK_STATE, styleComponent(state.getValue(STYLE)));
		return stack;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, STYLE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		// Nur der Server braucht einen Tick (für den Bot-Gegner)
		return level.isClientSide() ? null : createTickerHelper(type, ModRegistry.MINI_CHESSBOARD_BE, MiniChessboardBlockEntity::serverTick);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MiniChessboardBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		// Rechtsklick: Server schickt dem Spieler "Draufsicht öffnen"
		if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof MiniChessboardBlockEntity be) {
			be.sync();
			ServerPlayNetworking.send(sp, new Payloads.OpenMiniView(pos));
		}
		return InteractionResult.SUCCESS;
	}
}
