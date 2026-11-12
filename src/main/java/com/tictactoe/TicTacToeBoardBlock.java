package com.tictactoe;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A log with a tic-tac-toe board on top.
 * Right-click a square on top to place X or O (X goes first, turns alternate).
 * Sneak + right-click clears the board. Clicking a finished board starts a new game.
 */
public class TicTacToeBoardBlock extends Block {
    public static final MapCodec<TicTacToeBoardBlock> CODEC = simpleCodec(TicTacToeBoardBlock::new);

    @SuppressWarnings("unchecked")
    public static final EnumProperty<Mark>[] CELLS = new EnumProperty[9];
    static {
        for (int i = 0; i < 9; i++) {
            CELLS[i] = EnumProperty.create("cell_" + i, Mark.class);
        }
    }

    private static final int[][] LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // rows
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // columns
        {0, 4, 8}, {2, 4, 6}             // diagonals
    };

    public TicTacToeBoardBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any();
        for (EnumProperty<Mark> cell : CELLS) {
            state = state.setValue(cell, Mark.EMPTY);
        }
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CELLS);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            reset(state, level, pos);
            player.sendOverlayMessage(Component.translatable("message.tictactoe.reset"));
            return InteractionResult.SUCCESS;
        }
        if (hit.getDirection() != Direction.UP) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        // A finished game: any click starts a new one.
        if (winner(state) != Mark.EMPTY || isFull(state)) {
            reset(state, level, pos);
            return InteractionResult.SUCCESS;
        }

        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        int col = Math.clamp((int) Math.floor(local.x * 3), 0, 2);
        int row = Math.clamp((int) Math.floor(local.z * 3), 0, 2);
        EnumProperty<Mark> cell = CELLS[row * 3 + col];
        if (state.getValue(cell) != Mark.EMPTY) {
            return InteractionResult.PASS;
        }

        Mark turn = nextTurn(state);
        BlockState newState = state.setValue(cell, turn);
        level.setBlock(pos, newState, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0f, turn == Mark.X ? 1.2f : 0.9f);

        Mark winner = winner(newState);
        if (winner != Mark.EMPTY) {
            announce(level, pos, Component.translatable("message.tictactoe.win", name(winner)));
            level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.0f);
        } else if (isFull(newState)) {
            announce(level, pos, Component.translatable("message.tictactoe.draw").withStyle(ChatFormatting.YELLOW));
        } else {
            player.sendOverlayMessage(Component.translatable("message.tictactoe.turn", name(nextTurn(newState))));
        }
        return InteractionResult.SUCCESS;
    }

    private static Component name(Mark mark) {
        return Component.literal(mark == Mark.X ? "X" : "O")
            .withStyle(mark == Mark.X ? ChatFormatting.AQUA : ChatFormatting.RED, ChatFormatting.BOLD);
    }

    private static void announce(Level level, BlockPos pos, Component message) {
        for (Player p : level.players()) {
            if (p.distanceToSqr(Vec3.atCenterOf(pos)) < 16 * 16) {
                p.sendSystemMessage(message);
            }
        }
    }

    private void reset(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0f, 0.6f);
    }

    private static Mark nextTurn(BlockState state) {
        int x = 0, o = 0;
        for (EnumProperty<Mark> cell : CELLS) {
            Mark m = state.getValue(cell);
            if (m == Mark.X) x++;
            else if (m == Mark.O) o++;
        }
        return x <= o ? Mark.X : Mark.O;
    }

    private static boolean isFull(BlockState state) {
        for (EnumProperty<Mark> cell : CELLS) {
            if (state.getValue(cell) == Mark.EMPTY) return false;
        }
        return true;
    }

    private static Mark winner(BlockState state) {
        for (int[] line : LINES) {
            Mark a = state.getValue(CELLS[line[0]]);
            if (a != Mark.EMPTY && a == state.getValue(CELLS[line[1]]) && a == state.getValue(CELLS[line[2]])) {
                return a;
            }
        }
        return Mark.EMPTY;
    }
}
