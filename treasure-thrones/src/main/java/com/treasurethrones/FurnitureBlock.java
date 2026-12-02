package com.treasurethrones;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/** A decorative block that faces the player who places it. Shapes are given for the north-facing model. */
public class FurnitureBlock extends HorizontalDirectionalBlock {
    private final double[][] boxes;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
    private final MapCodec<FurnitureBlock> codec;

    public FurnitureBlock(Properties properties, double[][] boxes) {
        super(properties);
        this.boxes = boxes;
        this.codec = simpleCodec(p -> new FurnitureBlock(p, boxes));
        for (Direction d : Direction.Plane.HORIZONTAL) {
            shapes.put(d, rotated(boxes, d));
        }
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** Rotates boxes drawn for a north-facing model to face {@code facing} (same rotation as the blockstate's y). */
    static VoxelShape rotated(double[][] boxes, Direction facing) {
        VoxelShape shape = Shapes.empty();
        for (double[] b : boxes) {
            double x1 = b[0], y1 = b[1], z1 = b[2], x2 = b[3], y2 = b[4], z2 = b[5];
            double[] r = switch (facing) {
                case EAST -> new double[]{16 - z2, y1, x1, 16 - z1, y2, x2};
                case SOUTH -> new double[]{16 - x2, y1, 16 - z2, 16 - x1, y2, 16 - z1};
                case WEST -> new double[]{z1, y1, 16 - x2, z2, y2, 16 - x1};
                default -> b;
            };
            shape = Shapes.or(shape, Block.box(r[0], r[1], r[2], r[3], r[4], r[5]));
        }
        return shape;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
