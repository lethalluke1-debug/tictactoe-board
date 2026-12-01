package com.gamingroom;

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

public class GamingRoomMod implements ModInitializer {
    public static final String MOD_ID = "gamingroom";
    private static final List<Item> TAB_ITEMS = new ArrayList<>();

    // Collision boxes (in pixels) for the north-facing models
    public static final Block MONITOR = block("monitor", 7, SoundType.METAL, FurnitureBlock::new,
        new double[][]{{4, 0, 6, 12, 1, 11}, {7, 0, 9, 9, 8, 10}, {0, 3, 8, 16, 16, 9}});
    public static final Block KEYBOARD = block("keyboard", 0, SoundType.STONE, FurnitureBlock::new,
        new double[][]{{1, 0, 5, 15, 1, 10}});
    public static final Block MICROPHONE = block("microphone", 0, SoundType.METAL, FurnitureBlock::new,
        new double[][]{{5.5, 0, 5.5, 10.5, 11, 10.5}});
    public static final Block LAPTOP = block("laptop", 4, SoundType.METAL, FurnitureBlock::new,
        new double[][]{{2, 0, 4, 14, 1, 12}, {2, 0, 11, 14, 9, 14}});
    public static final Block PC_TOWER = block("pc_tower", 7, SoundType.METAL, FurnitureBlock::new,
        new double[][]{{3, 0, 1, 13, 15, 15}});
    public static final Block RING_LIGHT = block("ring_light", 15, SoundType.METAL, FurnitureBlock::new,
        new double[][]{{5, 0, 5, 11, 1, 11}, {7, 0, 7, 9, 16, 9}});
    public static final Block GAMING_CHAIR = block("gaming_chair", 0, SoundType.WOOL, ChairBlock::new,
        new double[][]{{2, 0, 2, 14, 9, 14}, {3, 9, 12, 13, 16, 14}});

    public static final Item GAMING_ROOM_KIT = item("gaming_room_kit",
        key -> new GamingRoomKitItem(new Item.Properties().setId(key).stacksTo(16)));

    public static final EntityType<SeatEntity> SEAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("seat"),
        EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
            .sized(0.2f, 0.2f)
            .noSummon()
            .clientTrackingRange(10)
            .build(ResourceKey.create(Registries.ENTITY_TYPE, id("seat"))));

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static Block block(String name, int light, SoundType sound,
                               BiFunction<BlockBehaviour.Properties, double[][], Block> factory, double[][] shape) {
        Identifier id = id(name);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, id))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0f)
            .sound(sound)
            .lightLevel(state -> light)
            .noOcclusion(), shape));
        item(name, key -> new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        return block;
    }

    private static Item item(String name, java.util.function.Function<ResourceKey<Item>, Item> factory) {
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
