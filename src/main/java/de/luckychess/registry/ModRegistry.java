package de.luckychess.registry;

import java.util.Set;

import de.luckychess.LuckyChess;
import de.luckychess.block.MiniChessboardBlock;
import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.entity.BotMonsterEntity;
import de.luckychess.entity.ChessPieceEntity;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import de.luckychess.style.BoardStyle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Registriert alle Objekte der Mod (Entity, Block, Item, BlockEntity). */
public final class ModRegistry {
	private ModRegistry() {}

	// --- Schachfigur (Entity) ---------------------------------------------
	public static final ResourceKey<EntityType<?>> CHESS_PIECE_KEY = ResourceKey.create(Registries.ENTITY_TYPE, LuckyChess.id("chess_piece"));
	/**
	 * Die Figuren auf dem großen Brett. {@code noSave()}: sie werden nicht mit dem
	 * Chunk gespeichert, sondern immer aus dem gespeicherten Spielstand neu erzeugt –
	 * so kann es nie doppelte oder verwaiste Figuren geben.
	 */
	public static final EntityType<ChessPieceEntity> CHESS_PIECE = Registry.register(BuiltInRegistries.ENTITY_TYPE, CHESS_PIECE_KEY,
			EntityType.Builder.<ChessPieceEntity>of(ChessPieceEntity::new, MobCategory.MISC)
					.sized(0.7f, 1.4f)
					.clientTrackingRange(10)
					.updateInterval(1)
					.noSave()
					.noSummon()
					.fireImmune()
					.build(CHESS_PIECE_KEY));

	// --- Monster-Gegner am großen Brett (nur Anzeige) ------------------------
	public static final ResourceKey<EntityType<?>> BOT_MONSTER_KEY = ResourceKey.create(Registries.ENTITY_TYPE, LuckyChess.id("bot_monster"));
	public static final EntityType<BotMonsterEntity> BOT_MONSTER = Registry.register(BuiltInRegistries.ENTITY_TYPE, BOT_MONSTER_KEY,
			EntityType.Builder.<BotMonsterEntity>of(BotMonsterEntity::new, MobCategory.MISC)
					.sized(0.6f, 1.95f)
					.clientTrackingRange(10)
					.updateInterval(2)
					.noSave()
					.noSummon()
					.fireImmune()
					.build(BOT_MONSTER_KEY));

	// --- Mini-Schachbrett (Block + Item + BlockEntity) ----------------------
	public static final ResourceKey<Block> MINI_CHESSBOARD_KEY = ResourceKey.create(Registries.BLOCK, LuckyChess.id("mini_chessboard"));
	public static final Block MINI_CHESSBOARD = Registry.register(BuiltInRegistries.BLOCK, MINI_CHESSBOARD_KEY,
			new MiniChessboardBlock(BlockBehaviour.Properties.of()
					.setId(MINI_CHESSBOARD_KEY)
					.mapColor(MapColor.WOOD)
					.strength(1.0f)
					.sound(SoundType.WOOD)
					.noOcclusion()));

	public static final ResourceKey<Item> MINI_CHESSBOARD_ITEM_KEY = ResourceKey.create(Registries.ITEM, LuckyChess.id("mini_chessboard"));
	public static final Item MINI_CHESSBOARD_ITEM = Registry.register(BuiltInRegistries.ITEM, MINI_CHESSBOARD_ITEM_KEY,
			new BlockItem(MINI_CHESSBOARD, new Item.Properties().setId(MINI_CHESSBOARD_ITEM_KEY).useBlockDescriptionPrefix().stacksTo(16)
					// Standard-Stil als Komponente, damit gecraftete und abgebaute Bretter stapeln
					.component(DataComponents.BLOCK_STATE, MiniChessboardBlock.styleComponent(BoardStyle.CLASSIC))));

	public static final BlockEntityType<MiniChessboardBlockEntity> MINI_CHESSBOARD_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			LuckyChess.id("mini_chessboard"),
			new BlockEntityType<>(MiniChessboardBlockEntity::new, Set.of(MINI_CHESSBOARD)));

	/** Wird beim Start aufgerufen, damit die statischen Felder geladen werden. */
	public static void init() {
		MiniChessboardBlock.registerStyleSwitch();
		// Im Kreativ-Inventar unter "Funktionsblöcke" anzeigen
		ResourceKey<CreativeModeTab> functional = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));
		CreativeModeTabEvents.modifyOutputEvent(functional).register(output -> output.accept(MINI_CHESSBOARD_ITEM));
	}
}
