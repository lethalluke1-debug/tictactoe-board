package com.treasurethrones;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** A royal throne: right-click to sit, sneak to stand up. */
public class ThroneBlock extends FurnitureBlock {
    public ThroneBlock(Properties properties, double[][] boxes) {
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
            player.sendOverlayMessage(Component.translatable("message.treasurethrones.occupied"));
            return InteractionResult.SUCCESS;
        }
        SeatEntity seat = new SeatEntity(TreasureThronesMod.SEAT, level);
        float yaw = state.getValue(FACING).toYRot();
        seat.setPos(pos.getX() + 0.5, pos.getY() + 0.33, pos.getZ() + 0.5);
        seat.setYRot(yaw);
        level.addFreshEntity(seat);
        player.startRiding(seat);
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        return InteractionResult.SUCCESS;
    }
}
