package com.treasurethrones;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Right-click the ground to build a scene in front of you, with its door facing you.
 * It only builds where every block in the space is empty (air, grass, flowers...).
 */
public class SceneKitItem extends Item {
    /** Builds one scene. a = sideways (negative is left), b = forward from the door, y = up from the floor. */
    public interface SceneBuilder {
        void build(Level level, BlockPos base, Direction forward, Direction right);
    }

    private final int halfWidth, depth, height;
    private final SceneBuilder builder;

    public SceneKitItem(Properties properties, int halfWidth, int depth, int height, SceneBuilder builder) {
        super(properties);
        this.halfWidth = halfWidth;
        this.depth = depth;
        this.height = height;
        this.builder = builder;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        Direction forward = context.getHorizontalDirection();
        Direction right = forward.getClockWise();
        BlockPos base = context.getClickedPos().relative(context.getClickedFace());

        for (int a = -halfWidth; a <= halfWidth; a++) {
            for (int b = 0; b < depth; b++) {
                for (int y = 0; y < height; y++) {
                    if (!level.getBlockState(at(base, forward, right, a, b, y)).canBeReplaced()) {
                        if (player != null && !level.isClientSide()) {
                            player.sendOverlayMessage(Component.translatable("message.treasurethrones.no_space",
                                halfWidth * 2 + 1, depth, height));
                        }
                        return InteractionResult.FAIL;
                    }
                }
            }
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        builder.build(level, base, forward, right);

        level.playSound(null, base, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 0.8f, 1.0f);
        if (player != null) {
            player.sendOverlayMessage(Component.translatable("message.treasurethrones.built"));
            if (!player.hasInfiniteMaterials()) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    static BlockPos at(BlockPos base, Direction forward, Direction right, int a, int b, int y) {
        return base.relative(right, a).relative(forward, b).above(y);
    }
}
