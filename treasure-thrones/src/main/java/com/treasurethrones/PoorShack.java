package com.treasurethrones;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.Random;

/** The poor scene: a run-down shack with holes in the walls and roof. 9 wide, 8 deep, 6 tall. */
public final class PoorShack {
    static final int HALF_WIDTH = 4, DEPTH = 8, HEIGHT = 6;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private PoorShack() {
    }

    public static void build(Level level, BlockPos base, Direction forward, Direction right) {
        // Same seed every time, so every shack is equally shabby in the same places.
        Random random = new Random(1234);
        Direction back = forward.getOpposite();

        for (int a = -HALF_WIDTH; a <= HALF_WIDTH; a++) {
            for (int b = 0; b < DEPTH; b++) {
                boolean edge = Math.abs(a) == HALF_WIDTH || b == 0 || b == DEPTH - 1;
                boolean corner = Math.abs(a) == HALF_WIDTH && (b == 0 || b == DEPTH - 1);

                // dirt floor with a few patches of gravel and coarse dirt
                Block floor = edge ? Blocks.COBBLESTONE
                    : pick(random, Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.DIRT, Blocks.GRAVEL, Blocks.ROOTED_DIRT);
                set(level, base, forward, right, a, b, 0, floor.defaultBlockState());

                for (int y = 1; y <= 4; y++) {
                    BlockState state = Blocks.AIR.defaultBlockState();
                    if (corner) {
                        state = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
                    } else if (edge) {
                        // patchy walls: cobblestone below, old planks above, with the odd hole
                        boolean hole = y >= 2 && random.nextInt(9) == 0;
                        if (!hole) {
                            state = (y == 1 ? pick(random, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE)
                                : pick(random, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS,
                                    Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE)).defaultBlockState();
                        }
                    }
                    set(level, base, forward, right, a, b, y, state);
                }

                // sagging roof of slabs with a couple of holes letting the light in
                boolean roofHole = !edge && random.nextInt(8) == 0;
                set(level, base, forward, right, a, b, 5, roofHole ? Blocks.AIR.defaultBlockState()
                    : Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
            }
        }

        // no door, just a gap in the wall
        set(level, base, forward, right, 0, 0, 1, Blocks.AIR.defaultBlockState());
        set(level, base, forward, right, 0, 0, 2, Blocks.AIR.defaultBlockState());
        // a barred window on each side
        for (int side : new int[]{-HALF_WIDTH, HALF_WIDTH}) {
            set(level, base, forward, right, side, 3, 2, Blocks.IRON_BARS.defaultBlockState());
            set(level, base, forward, right, side, 4, 2, Blocks.AIR.defaultBlockState());
        }

        // the rickety chair where the throne would be, facing the door
        set(level, base, forward, right, 0, 6, 1, facing(TreasureThronesMod.RICKETY_CHAIR, back));
        // everything this person owns
        set(level, base, forward, right, 1, 6, 1, facing(TreasureThronesMod.COPPER_COINS, back));
        set(level, base, forward, right, -1, 6, 1, facing(TreasureThronesMod.TIN_CAN, right));
        set(level, base, forward, right, 3, 6, 1, Blocks.CAULDRON.defaultBlockState()); // empty
        // a hay bale bed
        set(level, base, forward, right, -3, 5, 1, Blocks.HAY_BLOCK.defaultBlockState());
        set(level, base, forward, right, -3, 6, 1, Blocks.HAY_BLOCK.defaultBlockState());
        set(level, base, forward, right, -3, 5, 2, Blocks.CARPET.brown().defaultBlockState());
        set(level, base, forward, right, -3, 6, 2, Blocks.CARPET.brown().defaultBlockState());
        // one candle on a stump for light, and another by the door
        set(level, base, forward, right, 3, 4, 1, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        set(level, base, forward, right, 3, 4, 2, Blocks.CANDLE.defaultBlockState()
            .setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
        set(level, base, forward, right, -2, 1, 1, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
        // cobwebs in the corners
        for (int[] c : new int[][]{{-3, 1}, {3, 1}, {-3, 6}, {3, 6}}) {
            set(level, base, forward, right, c[0], c[1], 4, Blocks.COBWEB.defaultBlockState());
        }
        set(level, base, forward, right, 2, 3, 1, Blocks.COBWEB.defaultBlockState());
    }

    private static Block pick(Random random, Block... blocks) {
        return blocks[random.nextInt(blocks.length)];
    }

    private static BlockState facing(Block block, Direction d) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
    }

    private static void set(Level level, BlockPos base, Direction forward, Direction right, int a, int b, int y, BlockState state) {
        level.setBlock(SceneKitItem.at(base, forward, right, a, b, y), state, FLAGS);
    }
}
