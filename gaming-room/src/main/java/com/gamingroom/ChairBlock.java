package com.gamingroom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** A gaming chair: right-click to sit, sneak to stand up. */
public class ChairBlock extends FurnitureBlock {
    public ChairBlock(Properties properties, double[][] boxes) {
        super(properties, boxes);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player.isPassenger() || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.gamingroom.occupied"));
            return InteractionResult.SUCCESS;
        }
        SeatEntity seat = new SeatEntity(GamingRoomMod.SEAT, level);
        float yaw = state.getValue(FACING).toYRot();
        seat.setPos(pos.getX() + 0.5, pos.getY() + 0.42, pos.getZ() + 0.5);
        seat.setYRot(yaw);
        level.addFreshEntity(seat);
        player.startRiding(seat);
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        return InteractionResult.SUCCESS;
    }
}
