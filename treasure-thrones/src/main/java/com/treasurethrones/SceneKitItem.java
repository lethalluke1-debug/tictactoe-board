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
 * Right-click the ground to build a throne room scene in front of you.
 * The room is 11 wide, 10 deep and 7 tall (outside), with the door facing you.
 */
public class SceneKitItem extends Item {
    static final int HALF_WIDTH = 5, DEPTH = 10, HEIGHT = 7;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** Everything that makes one scene look different from the other. */
    public record Scene(
        Block floorEdge, Block floor, Block wallBase, Block wall, Block wallTrim, Block pillar,
        Block window, Block ceiling, Block ceilingLight, Block carpet, Block dais, Block daisStairs,
        Block pedestal, Block lantern, Block door, Block throne, Block[] banners, Block[] treasure) {
    }

    public static Scene emeraldVault() {
        return new Scene(
            Blocks.DEEPSLATE_BRICKS, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES,
            Blocks.GOLD_BLOCK, Blocks.EMERALD_BLOCK, Blocks.STAINED_GLASS.green(), Blocks.DARK_OAK_PLANKS,
            Blocks.VERDANT_FROGLIGHT, Blocks.CARPET.green(), Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_STAIRS,
            Blocks.CHISELED_DEEPSLATE, Blocks.LANTERN, Blocks.DARK_OAK_DOOR, TreasureThronesMod.EMERALD_THRONE,
            new Block[]{Blocks.WALL_BANNER.green(), Blocks.WALL_BANNER.yellow()},
            new Block[]{TreasureThronesMod.EMERALD_PILE, TreasureThronesMod.GOLD_PILE});
    }

    public static Scene frostPalace() {
        return new Scene(
            Blocks.QUARTZ_BRICKS, Blocks.PACKED_ICE, Blocks.QUARTZ_BRICKS, Blocks.CALCITE,
            Blocks.BLUE_ICE, Blocks.QUARTZ_PILLAR, Blocks.STAINED_GLASS.lightBlue(), Blocks.QUARTZ_BLOCK,
            Blocks.SEA_LANTERN, Blocks.CARPET.lightBlue(), Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_STAIRS,
            Blocks.CHISELED_QUARTZ_BLOCK, Blocks.SOUL_LANTERN, Blocks.BIRCH_DOOR, TreasureThronesMod.FROST_THRONE,
            new Block[]{Blocks.WALL_BANNER.lightBlue(), Blocks.WALL_BANNER.white()},
            new Block[]{TreasureThronesMod.DIAMOND_PILE, TreasureThronesMod.GOLD_PILE});
    }

    private final java.util.function.Supplier<Scene> scene;

    public SceneKitItem(Properties properties, java.util.function.Supplier<Scene> scene) {
        super(properties);
        this.scene = scene;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        Direction forward = context.getHorizontalDirection();
        Direction right = forward.getClockWise();
        BlockPos base = context.getClickedPos().relative(context.getClickedFace());

        for (int a = -HALF_WIDTH; a <= HALF_WIDTH; a++) {
            for (int b = 0; b < DEPTH; b++) {
                for (int y = 0; y < HEIGHT; y++) {
                    if (!level.getBlockState(at(base, forward, right, a, b, y)).canBeReplaced()) {
                        if (player != null && !level.isClientSide()) {
                            player.sendOverlayMessage(Component.translatable("message.treasurethrones.no_space"));
                        }
                        return InteractionResult.FAIL;
                    }
                }
            }
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        new Builder(level, base, forward, right, scene.get()).build();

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

    /** a = sideways (negative is left), b = forward from the door, y = up from the floor. */
    private record Builder(Level level, BlockPos base, Direction forward, Direction right, Scene s) {
        void set(int a, int b, int y, BlockState state) {
            level.setBlock(at(base, forward, right, a, b, y), state, FLAGS);
        }

        void set(int a, int b, int y, Block block) {
            set(a, b, y, block.defaultBlockState());
        }

        BlockState facing(Block block, Direction d) {
            return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
        }

        BlockState pillar(Block block) {
            BlockState state = block.defaultBlockState();
            return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y) : state;
        }

        boolean isPillar(int a, int b) {
            boolean side = Math.abs(a) == HALF_WIDTH && (b == 0 || b == 3 || b == 6 || b == DEPTH - 1);
            boolean back = b == DEPTH - 1 && (a == 0 || Math.abs(a) == 3);
            boolean front = b == 0 && Math.abs(a) == 3;
            return side || back || front;
        }

        void build() {
            Direction back = forward.getOpposite(); // things at the back face the door
            Block air = Blocks.AIR;

            // floor, walls and ceiling
            for (int a = -HALF_WIDTH; a <= HALF_WIDTH; a++) {
                for (int b = 0; b < DEPTH; b++) {
                    boolean edge = Math.abs(a) == HALF_WIDTH || b == 0 || b == DEPTH - 1;
                    set(a, b, 0, edge ? s.floorEdge() : s.floor());
                    for (int y = 1; y <= 5; y++) {
                        if (!edge) { set(a, b, y, air); continue; }
                        if (isPillar(a, b)) set(a, b, y, pillar(s.pillar()));
                        else if (y == 1) set(a, b, y, s.wallBase());
                        else if (y == 5) set(a, b, y, s.wallTrim());
                        else set(a, b, y, s.wall());
                    }
                    set(a, b, 6, s.ceiling());
                }
            }
            // side windows
            for (int b : new int[]{1, 2, 4, 5, 7, 8}) {
                for (int y = 2; y <= 3; y++) {
                    set(-HALF_WIDTH, b, y, s.window());
                    set(HALF_WIDTH, b, y, s.window());
                }
            }
            // ceiling lights
            for (int a : new int[]{-3, 0, 3}) {
                for (int b : new int[]{2, 6}) set(a, b, 6, s.ceilingLight());
            }
            // door
            BlockState door = s.door().defaultBlockState().setValue(DoorBlock.FACING, forward);
            set(0, 0, 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            set(0, 0, 2, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

            // carpet runner from the door to the steps
            for (int b = 1; b <= 4; b++) {
                for (int a = -1; a <= 1; a++) set(a, b, 1, s.carpet());
            }

            // two-step dais at the back
            for (int a = -3; a <= 3; a++) {
                for (int b = 6; b <= 8; b++) set(a, b, 1, s.dais());
            }
            for (int a = -2; a <= 2; a++) {
                for (int b = 7; b <= 8; b++) set(a, b, 2, s.dais());
            }
            BlockState stairs = s.daisStairs().defaultBlockState().setValue(StairBlock.FACING, forward);
            for (int a = -1; a <= 1; a++) {
                set(a, 5, 1, stairs);
                set(a, 6, 2, stairs);
            }

            // the throne, facing the door
            set(0, 8, 3, facing(s.throne(), back));

            // banners on the back wall, either side of the throne
            set(-2, 8, 5, s.banners()[0].defaultBlockState().setValue(WallBannerBlock.FACING, back));
            set(2, 8, 5, s.banners()[0].defaultBlockState().setValue(WallBannerBlock.FACING, back));
            set(-4, 8, 5, s.banners()[1].defaultBlockState().setValue(WallBannerBlock.FACING, back));
            set(4, 8, 5, s.banners()[1].defaultBlockState().setValue(WallBannerBlock.FACING, back));

            // treasure on the dais
            Block pileA = s.treasure()[0], pileB = s.treasure()[1];
            set(-1, 7, 3, facing(pileA, back));
            set(1, 7, 3, facing(pileB, right));
            set(-2, 8, 3, facing(TreasureThronesMod.TREASURE_URN, back));
            set(2, 8, 3, facing(TreasureThronesMod.GOLD_BARS, right));
            set(-2, 7, 3, facing(TreasureThronesMod.GOLD_BARS, back));
            set(2, 7, 3, facing(pileA, forward));
            // crowns on pedestals at the dais corners
            set(-3, 8, 2, s.pedestal());
            set(-3, 8, 3, facing(TreasureThronesMod.ROYAL_CROWN, back));
            set(3, 8, 2, s.pedestal());
            set(3, 8, 3, facing(TreasureThronesMod.ROYAL_CROWN, right));
            set(-3, 6, 2, facing(pileB, back));
            set(3, 6, 2, facing(pileA, forward));

            // treasure heaped in the corners of the room
            set(-4, 1, 1, facing(pileA, back));
            set(-4, 2, 1, facing(pileB, right));
            set(4, 1, 1, facing(pileB, back));
            set(4, 2, 1, facing(pileA, forward));
            set(-4, 8, 1, facing(TreasureThronesMod.GOLD_BARS, back));
            set(4, 8, 1, facing(TreasureThronesMod.TREASURE_URN, back));
            set(-4, 7, 1, facing(pileB, forward));
            set(4, 7, 1, facing(TreasureThronesMod.GOLD_BARS, right));

            // hanging lanterns
            BlockState lantern = s.lantern().defaultBlockState().setValue(LanternBlock.HANGING, true);
            for (int a : new int[]{-3, 3}) {
                set(a, 4, 5, lantern);
            }
        }
    }
}
