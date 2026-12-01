package com.gamingroom;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Right-click the ground to build a furnished gaming room in front of you.
 * The room is 9 wide, 8 deep and 6 tall (outside), with the door facing you.
 */
public class GamingRoomKitItem extends Item {
    private static final int HALF_WIDTH = 4, DEPTH = 8, HEIGHT = 6;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public GamingRoomKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        Direction forward = context.getHorizontalDirection();
        Direction right = forward.getClockWise();
        BlockPos base = context.getClickedPos().relative(context.getClickedFace());

        // Only build where everything is air (or grass, flowers, snow layers...)
        for (int a = -HALF_WIDTH; a <= HALF_WIDTH; a++) {
            for (int b = 0; b < DEPTH; b++) {
                for (int y = 0; y < HEIGHT; y++) {
                    if (!level.getBlockState(at(base, forward, right, a, b, y)).canBeReplaced()) {
                        if (player != null && !level.isClientSide()) {
                            player.sendOverlayMessage(Component.translatable("message.gamingroom.no_space"));
                        }
                        return InteractionResult.FAIL;
                    }
                }
            }
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        Room room = new Room(level, base, forward, right);
        room.build();

        level.playSound(null, base, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.2f);
        if (player != null) {
            player.sendOverlayMessage(Component.translatable("message.gamingroom.built"));
            if (!player.hasInfiniteMaterials()) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    static BlockPos at(BlockPos base, Direction forward, Direction right, int a, int b, int y) {
        return base.relative(right, a).relative(forward, b).above(y);
    }

    private record Room(Level level, BlockPos base, Direction forward, Direction right) {
        void set(int a, int b, int y, BlockState state) {
            level.setBlock(at(base, forward, right, a, b, y), state, FLAGS);
        }

        BlockState facing(Block block, Direction d) {
            return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
        }

        void build() {
            BlockState wall = Blocks.CONCRETE.white().defaultBlockState();
            BlockState floor = Blocks.DARK_PRISMARINE.defaultBlockState();
            BlockState glass = Blocks.GLASS.defaultBlockState();
            BlockState desk = Blocks.OAK_PLANKS.defaultBlockState();
            Direction back = forward.getOpposite(); // things on the desk face the room

            for (int a = -HALF_WIDTH; a <= HALF_WIDTH; a++) {
                for (int b = 0; b < DEPTH; b++) {
                    boolean edge = a == -HALF_WIDTH || a == HALF_WIDTH || b == 0 || b == DEPTH - 1;
                    set(a, b, 0, edge ? wall : floor);
                    for (int y = 1; y <= 4; y++) {
                        set(a, b, y, edge ? wall : Blocks.AIR.defaultBlockState());
                    }
                    set(a, b, 5, wall);
                }
            }
            // big window behind the desk
            for (int a = -2; a <= 2; a++) {
                for (int y = 2; y <= 4; y++) set(a, DEPTH - 1, y, glass);
            }
            // a window on each side wall
            for (int b = 3; b <= 4; b++) {
                for (int y = 2; y <= 3; y++) {
                    set(-HALF_WIDTH, b, y, glass);
                    set(HALF_WIDTH, b, y, glass);
                }
            }
            // door in the middle of the front wall
            BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, forward);
            set(0, 0, 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            set(0, 0, 2, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

            // desk: 5 wide, 2 deep, against the window
            for (int a = -2; a <= 2; a++) {
                set(a, 6, 1, desk);
                set(a, 5, 1, desk);
            }
            set(0, 6, 2, facing(GamingRoomMod.MONITOR, back));
            set(0, 5, 2, facing(GamingRoomMod.KEYBOARD, back));
            set(-1, 5, 2, facing(GamingRoomMod.MICROPHONE, back));
            set(2, 5, 2, facing(GamingRoomMod.LAPTOP, back));

            set(-3, 6, 1, facing(GamingRoomMod.RING_LIGHT, back));
            set(3, 6, 1, facing(GamingRoomMod.RING_LIGHT, back));
            set(-3, 5, 1, facing(GamingRoomMod.PC_TOWER, back));
            set(0, 4, 1, facing(GamingRoomMod.GAMING_CHAIR, forward)); // you sit facing the desk

            // ceiling lights
            set(-2, 3, 5, Blocks.SEA_LANTERN.defaultBlockState());
            set(2, 3, 5, Blocks.SEA_LANTERN.defaultBlockState());
        }
    }
}
