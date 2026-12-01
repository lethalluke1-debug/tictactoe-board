package com.tipjar;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Set;

public class TipJarMod implements ModInitializer {
    public static final String MOD_ID = "tipjar";
    public static final Identifier TIP_JAR_ID = Identifier.fromNamespaceAndPath(MOD_ID, "tip_jar");

    public static final Block TIP_JAR = Registry.register(
        BuiltInRegistries.BLOCK, TIP_JAR_ID,
        new TipJarBlock(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, TIP_JAR_ID))
            .mapColor(MapColor.NONE)
            .strength(0.6f, 1200.0f) // easy for the owner to pick up, resists explosions
            .sound(SoundType.GLASS)
            .noOcclusion()));

    public static final Item TIP_JAR_ITEM = Registry.register(
        BuiltInRegistries.ITEM, TIP_JAR_ID,
        new BlockItem(TIP_JAR, new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, TIP_JAR_ID))
            .useBlockDescriptionPrefix()));

    public static final BlockEntityType<TipJarBlockEntity> TIP_JAR_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE, TIP_JAR_ID,
        new BlockEntityType<>(TipJarBlockEntity::new, Set.of(TIP_JAR)));

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(output -> output.accept(TIP_JAR_ITEM));
    }
}
