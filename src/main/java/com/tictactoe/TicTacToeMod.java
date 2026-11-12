package com.tictactoe;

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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class TicTacToeMod implements ModInitializer {
    public static final String MOD_ID = "tictactoe";

    public static final Identifier BOARD_ID = Identifier.fromNamespaceAndPath(MOD_ID, "tictactoe_board");

    public static final Block TICTACTOE_BOARD = Registry.register(
        BuiltInRegistries.BLOCK, BOARD_ID,
        new TicTacToeBoardBlock(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, BOARD_ID))
            .mapColor(MapColor.WOOD)
            .instrument(NoteBlockInstrument.BASS)
            .strength(2.0f)
            .sound(SoundType.WOOD)
            .ignitedByLava()));

    public static final Item TICTACTOE_BOARD_ITEM = Registry.register(
        BuiltInRegistries.ITEM, BOARD_ID,
        new BlockItem(TICTACTOE_BOARD, new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, BOARD_ID))
            .useBlockDescriptionPrefix()));

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(output -> output.accept(TICTACTOE_BOARD_ITEM));
    }
}
