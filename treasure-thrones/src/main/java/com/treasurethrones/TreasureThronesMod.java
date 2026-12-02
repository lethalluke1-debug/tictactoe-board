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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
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

    // The two scenes: rich and poor
    public static final Item EMERALD_VAULT_KIT = item("emerald_vault_kit",
        key -> new SceneKitItem(new Item.Properties().setId(key).stacksTo(16),
            ThroneRoom.HALF_WIDTH, ThroneRoom.DEPTH, ThroneRoom.HEIGHT,
            (level, base, forward, right) -> ThroneRoom.build(level, base, forward, right, ThroneRoom.emeraldVault())));
    public static final Item POOR_SHACK_KIT = item("poor_shack_kit",
        key -> new SceneKitItem(new Item.Properties().setId(key).stacksTo(16),
            PoorShack.HALF_WIDTH, PoorShack.DEPTH, PoorShack.HEIGHT, PoorShack::build));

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
        Identifier id = id(name);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, id))
            .mapColor(color)
            .strength(strength)
            .sound(sound)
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
