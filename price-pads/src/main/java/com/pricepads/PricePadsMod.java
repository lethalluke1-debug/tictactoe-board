package com.pricepads;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Collection;
import java.util.Set;

public class PricePadsMod implements ModInitializer {
    public static final String MOD_ID = "pricepads";
    public static final int MIN_PRICE = 1;
    public static final int MAX_PRICE = 500;
    static final String PRICE_KEY = "pricepad_price";

    public static final Block PRICE_PAD = Registry.register(BuiltInRegistries.BLOCK, id("price_pad"),
        new PricePadBlock(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, id("price_pad")))
            .mapColor(MapColor.COLOR_LIGHT_GREEN)
            .strength(1.0f)
            .sound(SoundType.STONE)
            .noOcclusion()));

    public static final Item PRICE_PAD_ITEM = Registry.register(BuiltInRegistries.ITEM, id("price_pad"),
        new BlockItem(PRICE_PAD, new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, id("price_pad")))
            .useBlockDescriptionPrefix()));

    public static final BlockEntityType<PricePadBlockEntity> PRICE_PAD_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE, id("price_pad"), new BlockEntityType<>(PricePadBlockEntity::new, Set.of(PRICE_PAD)));

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> output.accept(PRICE_PAD_ITEM));

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> dispatcher.register(
            Commands.literal("pricepad")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("targets", EntityArgument.players())
                    .then(Commands.argument("price", IntegerArgumentType.integer(MIN_PRICE, MAX_PRICE))
                        .executes(PricePadsMod::give)))));
    }

    /** /pricepad <targets> <price>: gives each target a pad that shows "$price". */
    private static int give(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
        int price = IntegerArgumentType.getInteger(ctx, "price");
        for (ServerPlayer player : targets) {
            ItemStack pad = makePad(price);
            if (!player.getInventory().add(pad)) {
                player.drop(pad, false);
            }
        }
        Component what = Component.literal("$" + price + " Price Pad");
        ctx.getSource().sendSuccess(() -> Component.literal("Gave ").append(what)
            .append(" to " + targets.size() + (targets.size() == 1 ? " player" : " players")), true);
        return targets.size();
    }

    /** A price pad item that remembers its price. */
    static ItemStack makePad(int price) {
        ItemStack pad = new ItemStack(PRICE_PAD_ITEM);
        CompoundTag tag = new CompoundTag();
        tag.putInt(PRICE_KEY, price);
        pad.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        pad.set(DataComponents.CUSTOM_NAME, Component.literal("$" + price + " Price Pad").withStyle(ChatFormatting.GREEN));
        return pad;
    }
}
