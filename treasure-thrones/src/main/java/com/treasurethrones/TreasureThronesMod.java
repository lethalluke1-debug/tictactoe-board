package com.treasurethrones;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

public class TreasureThronesMod implements ModInitializer {
    public static final String MOD_ID = "treasurethrones";
    private static final List<Item> TAB_ITEMS = new ArrayList<>();

    // Collision boxes (in pixels) for the north-facing models
    private static final double[][] THRONE_SHAPE = {{0, 0, 1, 16, 10, 16}, {0, 10, 12, 16, 16, 16}};
    private static final double[][] PILE_SHAPE = {{1, 0, 1, 15, 6, 15}};

    public static final Block EMERALD_THRONE = block("emerald_throne", MapColor.EMERALD, SoundType.DEEPSLATE_TILES, 2.0f, ThroneBlock::new, THRONE_SHAPE);
    public static final Block FROST_THRONE = block("frost_throne", MapColor.ICE, SoundType.CALCITE, 2.0f, ThroneBlock::new, THRONE_SHAPE);
    public static final Block GOLD_PILE = block("gold_pile", MapColor.GOLD, SoundType.CHAIN, 0.5f, FurnitureBlock::new, PILE_SHAPE);
    public static final Block EMERALD_PILE = block("emerald_pile", MapColor.EMERALD, SoundType.AMETHYST_CLUSTER, 0.5f, FurnitureBlock::new, PILE_SHAPE);
    public static final Block DIAMOND_PILE = block("diamond_pile", MapColor.DIAMOND, SoundType.AMETHYST_CLUSTER, 0.5f, FurnitureBlock::new, PILE_SHAPE);
    public static final Block GOLD_BARS = block("gold_bars", MapColor.GOLD, SoundType.METAL, 1.0f, FurnitureBlock::new,
        new double[][]{{3, 0, 2, 13, 6, 14}});
    public static final Block TREASURE_URN = block("treasure_urn", MapColor.COLOR_CYAN, SoundType.DECORATED_POT, 1.0f, FurnitureBlock::new,
        new double[][]{{3, 0, 3, 13, 13.5, 13}});
    public static final Block ROYAL_CROWN = block("royal_crown", MapColor.COLOR_PURPLE, SoundType.WOOL, 0.5f, FurnitureBlock::new,
        new double[][]{{2.5, 0, 2.5, 13.5, 8, 13.5}});

    public static final Block RICKETY_CHAIR = block("rickety_chair", MapColor.WOOD, SoundType.WOOD, 1.0f, ThroneBlock::new,
        new double[][]{{2.5, 0, 2.5, 13.5, 7.5, 13.5}, {3, 7.5, 11.5, 13, 16, 13}});
    public static final Block COPPER_COINS = block("copper_coins", MapColor.COLOR_ORANGE, SoundType.COPPER, 0.3f, FurnitureBlock::new,
        new double[][]{{3, 0, 3, 13, 1, 13}});
    public static final Block TIN_CAN = block("tin_can", MapColor.METAL, SoundType.METAL, 0.3f, FurnitureBlock::new,
        new double[][]{{6, 0, 6, 10, 5, 10}});

    // Golden Penthouse blocks
    public static final Block GOLDEN_THRONE = block("golden_throne", MapColor.GOLD, SoundType.METAL, 2.0f, ThroneBlock::new, THRONE_SHAPE);
    public static final Block CASH_STACK = block("cash_stack", MapColor.COLOR_GREEN, SoundType.WOOL, 0.5f, FurnitureBlock::new,
        new double[][]{{1, 0, 2, 15, 7.5, 13.5}});
    public static final Block CHAMPAGNE_TOWER = block("champagne_tower", MapColor.GOLD, SoundType.GLASS, 0.3f, FurnitureBlock::new,
        new double[][]{{2, 0, 2, 14, 12, 14}, {7, 12, 7, 9, 16, 9}});
    public static final Block GOLD_CHANDELIER = block("gold_chandelier", MapColor.GOLD, SoundType.CHAIN, 0.5f, FurnitureBlock::new,
        new double[][]{{2, 1.5, 2, 14, 9, 14}, {7.5, 9, 7.5, 8.5, 16, 8.5}}, 15);
    public static final Block DISCO_FLOOR = Registry.register(BuiltInRegistries.BLOCK, id("disco_floor"),
        new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id("disco_floor")))
            .mapColor(MapColor.COLOR_MAGENTA).strength(1.0f).sound(SoundType.GLASS).lightLevel(s -> 10)));
    public static final Item DISCO_FLOOR_ITEM = item("disco_floor",
        key -> new BlockItem(DISCO_FLOOR, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    public static final Block DJ_BOOTH = block("dj_booth", MapColor.COLOR_BLACK, SoundType.METAL, 1.5f, DjBoothBlock::new,
        new double[][]{{0, 0, 3, 16, 13, 13}}, 6);
    public static final Block SPEAKER = block("speaker", MapColor.COLOR_BLACK, SoundType.WOOD, 1.0f, FurnitureBlock::new,
        new double[][]{{2, 0, 3, 14, 16, 13}});
    public static final Block VIP_ROPE = block("vip_rope", MapColor.COLOR_RED, SoundType.CHAIN, 0.5f, FurnitureBlock::new,
        new double[][]{{0.5, 0, 6.5, 3.5, 13, 9.5}, {12.5, 0, 6.5, 15.5, 13, 9.5}, {2, 8.5, 7.5, 14, 10.5, 8.5}});
    public static final Block OVERFLOWING_CHEST = block("overflowing_chest", MapColor.WOOD, SoundType.WOOD, 1.5f, FurnitureBlock::new,
        new double[][]{{1, 0, 2, 15, 12, 14}});
    public static final Block GOLDEN_TROPHY = block("golden_trophy", MapColor.GOLD, SoundType.METAL, 1.0f, FurnitureBlock::new,
        new double[][]{{3, 0, 3, 13, 13, 13}});

    public static final BlockEntityType<DjBoothBlockEntity> DJ_BOOTH_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE, id("dj_booth"), new BlockEntityType<>(DjBoothBlockEntity::new, Set.of(DJ_BOOTH)));

    // The scenes: poor, rich, and richest
    public static final Item EMERALD_VAULT_KIT = item("emerald_vault_kit",
        key -> new SceneKitItem(new Item.Properties().setId(key).stacksTo(16),
            ThroneRoom.HALF_WIDTH, ThroneRoom.DEPTH, ThroneRoom.HEIGHT,
            (level, base, forward, right) -> ThroneRoom.build(level, base, forward, right, ThroneRoom.emeraldVault())));
    public static final Item POOR_SHACK_KIT = item("poor_shack_kit",
        key -> new SceneKitItem(new Item.Properties().setId(key).stacksTo(16),
            PoorShack.HALF_WIDTH, PoorShack.DEPTH, PoorShack.HEIGHT, PoorShack::build));
    public static final Item GOLDEN_PENTHOUSE_KIT = item("golden_penthouse_kit",
        key -> new SceneKitItem(new Item.Properties().setId(key).stacksTo(16),
            GoldenPenthouse.HALF_WIDTH, GoldenPenthouse.DEPTH, GoldenPenthouse.HEIGHT, GoldenPenthouse::build));

    public static final EntityType<SeatEntity> SEAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("seat"),
        EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
            .sized(0.2f, 0.2f)
            .noSummon()
            .clientTrackingRange(10)
            .build(ResourceKey.create(Registries.ENTITY_TYPE, id("seat"))));

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static Block block(String name, MapColor color, SoundType sound, float strength,
                               BiFunction<BlockBehaviour.Properties, double[][], Block> factory, double[][] shape) {
        return block(name, color, sound, strength, factory, shape, 0);
    }

    private static Block block(String name, MapColor color, SoundType sound, float strength,
                               BiFunction<BlockBehaviour.Properties, double[][], Block> factory, double[][] shape, int light) {
        Identifier id = id(name);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, id))
            .mapColor(color)
            .strength(strength)
            .sound(sound)
            .lightLevel(state -> light)
            .noOcclusion(), shape));
        item(name, key -> new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        return block;
    }

    private static Item item(String name, Function<ResourceKey<Item>, Item> factory) {
        Identifier id = id(name);
        Item item = Registry.register(BuiltInRegistries.ITEM, id, factory.apply(ResourceKey.create(Registries.ITEM, id)));
        TAB_ITEMS.add(item);
        return item;
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
            for (Item item : TAB_ITEMS) output.accept(item);
        });
    }
}
