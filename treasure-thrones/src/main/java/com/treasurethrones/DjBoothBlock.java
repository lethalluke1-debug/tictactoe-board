package com.treasurethrones;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A DJ booth. While it is playing it makes a beat out of note block sounds and makes every
 * party dancer (mannequin) nearby dance. Right-click it to turn the music on or off.
 */
public class DjBoothBlock extends FurnitureBlock implements EntityBlock {
    public static final BooleanProperty PLAYING = BooleanProperty.create("playing");

    public DjBoothBlock(Properties properties, double[][] boxes) {
        super(properties, boxes);
        registerDefaultState(defaultBlockState().setValue(PLAYING, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PLAYING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DjBoothBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != TreasureThronesMod.DJ_BOOTH_ENTITY) {
            return null;
        }
        return (l, pos, s, be) -> DjBoothBlockEntity.serverTick(l, pos, s, (DjBoothBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        boolean playing = !state.getValue(PLAYING);
        level.setBlock(pos, state.setValue(PLAYING, playing), Block.UPDATE_ALL);
        if (!playing && level.getBlockEntity(pos) instanceof DjBoothBlockEntity booth) {
            booth.stopDancing();
        }
        player.sendOverlayMessage(Component.translatable(playing ? "message.treasurethrones.music_on" : "message.treasurethrones.music_off")
            .withStyle(playing ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
        return InteractionResult.SUCCESS;
    }
}
