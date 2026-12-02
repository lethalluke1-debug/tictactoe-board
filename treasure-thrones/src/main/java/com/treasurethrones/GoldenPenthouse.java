package com.treasurethrones;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/**
 * The richest scene: a gold and marble penthouse. Red carpet with VIP ropes, a golden throne,
 * champagne towers, cash, trophies, chandeliers, and a disco floor at the back with a DJ and dancers.
 * 13 wide, 13 deep, 8 tall.
 */
public final class GoldenPenthouse {
    static final int HALF_WIDTH = 6, DEPTH = 13, HEIGHT = 8;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private GoldenPenthouse() {
    }

    private record B(Level level, BlockPos base, Direction forward, Direction right) {
        BlockPos at(int a, int b, int y) {
            return SceneKitItem.at(base, forward, right, a, b, y);
        }

        void set(int a, int b, int y, BlockState state) {
            level.setBlock(at(a, b, y), state, FLAGS);
        }

        void set(int a, int b, int y, Block block) {
            set(a, b, y, block.defaultBlockState());
        }

        void set(int a, int b, int y, Block block, Direction facing) {
            set(a, b, y, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing));
        }
    }

    public static void build(Level level, BlockPos base, Direction forward, Direction right) {
        B s = new B(level, base, forward, right);
        Direction back = forward.getOpposite();
        Direction left = right.getOpposite();
        Block gold = Blocks.GOLD_BLOCK;

        // ---- shell: checkered marble floor, quartz walls with gold pillars and trim, glass walls
        for (int a = -HALF_WIDTH; a <= HALF_WIDTH; a++) {
            for (int b = 0; b < DEPTH; b++) {
                boolean edge = Math.abs(a) == HALF_WIDTH || b == 0 || b == DEPTH - 1;
                boolean disco = Math.abs(a) <= 4 && b >= 8 && b <= 11;
                s.set(a, b, 0, edge ? gold : disco ? TreasureThronesMod.DISCO_FLOOR
                    : ((a + b) % 2 == 0 ? Blocks.QUARTZ_BLOCK : Blocks.POLISHED_BLACKSTONE));
                for (int y = 1; y <= 6; y++) {
                    Block wall;
                    if (!edge) wall = Blocks.AIR;
                    else if (isPillar(a, b)) wall = gold;
                    else if (y == 1) wall = Blocks.POLISHED_BLACKSTONE;
                    else if (y == 6) wall = gold;
                    else wall = Blocks.QUARTZ_BRICKS;
                    s.set(a, b, y, wall);
                }
                s.set(a, b, 7, Blocks.QUARTZ_BLOCK);
            }
        }
        // floor-to-ceiling windows on the sides and a big one behind the DJ
        for (int b : new int[]{1, 2, 3, 5, 6, 7, 9, 10, 11}) {
            for (int y = 2; y <= 5; y++) {
                s.set(-HALF_WIDTH, b, y, Blocks.GLASS);
                s.set(HALF_WIDTH, b, y, Blocks.GLASS);
            }
        }
        for (int a = -2; a <= 2; a++) {
            for (int y = 3; y <= 5; y++) s.set(a, DEPTH - 1, y, Blocks.GLASS);
        }
        // door
        BlockState door = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, forward);
        s.set(0, 0, 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        s.set(0, 0, 2, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // ---- red carpet with VIP ropes
        for (int b = 1; b <= 4; b++) {
            for (int a = -1; a <= 1; a++) s.set(a, b, 1, Blocks.CARPET.red());
            s.set(-2, b, 1, TreasureThronesMod.VIP_ROPE, right);
            s.set(2, b, 1, TreasureThronesMod.VIP_ROPE, right);
        }

        // ---- golden dais and throne, facing the door
        for (int a = -2; a <= 2; a++) {
            for (int b = 6; b <= 7; b++) s.set(a, b, 1, gold);
        }
        for (int a = -1; a <= 1; a++) {
            s.set(a, 5, 1, Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, forward));
        }
        s.set(0, 7, 2, TreasureThronesMod.GOLDEN_THRONE, back);
        s.set(-2, 6, 2, TreasureThronesMod.CASH_STACK, back);
        s.set(2, 6, 2, TreasureThronesMod.CASH_STACK, right);
        s.set(-1, 6, 2, TreasureThronesMod.GOLD_PILE, back);
        s.set(1, 6, 2, TreasureThronesMod.DIAMOND_PILE, back);
        s.set(-2, 7, 2, TreasureThronesMod.ROYAL_CROWN, back);
        s.set(2, 7, 2, TreasureThronesMod.GOLD_BARS, right);

        // ---- the sides: champagne, chests of treasure, trophies, cash
        for (int side : new int[]{-1, 1}) {
            int wallA = side * 5;
            Direction inward = side < 0 ? right : left;
            s.set(wallA, 2, 1, Blocks.CHISELED_QUARTZ_BLOCK);
            s.set(wallA, 2, 2, TreasureThronesMod.CHAMPAGNE_TOWER, inward);
            s.set(wallA, 1, 1, TreasureThronesMod.CASH_STACK, inward);
            s.set(side * 4, 1, 1, TreasureThronesMod.GOLD_PILE, back);
            s.set(wallA, 3, 1, TreasureThronesMod.OVERFLOWING_CHEST, inward);
            s.set(wallA, 4, 1, TreasureThronesMod.GOLD_BARS, inward);
            s.set(wallA, 5, 1, Blocks.CHISELED_QUARTZ_BLOCK);
            s.set(wallA, 5, 2, TreasureThronesMod.GOLDEN_TROPHY, inward);
            s.set(wallA, 6, 1, TreasureThronesMod.OVERFLOWING_CHEST, inward);
            s.set(wallA, 7, 1, TreasureThronesMod.TREASURE_URN, inward);
            s.set(side * 4, 7, 1, TreasureThronesMod.EMERALD_PILE, back);
            s.set(side * 3, 7, 1, TreasureThronesMod.CASH_STACK, inward);
            // by the dance floor
            s.set(wallA, 9, 1, Blocks.CHISELED_QUARTZ_BLOCK);
            s.set(wallA, 9, 2, TreasureThronesMod.CHAMPAGNE_TOWER, inward);
            s.set(wallA, 10, 1, TreasureThronesMod.DIAMOND_PILE, inward);
            s.set(wallA, 11, 1, TreasureThronesMod.SPEAKER, back);
            s.set(wallA, 11, 2, TreasureThronesMod.SPEAKER, back);
        }

        // ---- the party at the back: DJ booth, speaker stacks and dancers on the disco floor
        s.set(0, 11, 1, TreasureThronesMod.DJ_BOOTH, back);
        for (int a : new int[]{-2, 2, -4, 4}) {
            s.set(a, 11, 1, TreasureThronesMod.SPEAKER, back);
            s.set(a, 11, 2, TreasureThronesMod.SPEAKER, back);
        }

        // ---- chandeliers
        for (int[] c : new int[][]{{0, 3}, {0, 9}, {-4, 5}, {4, 5}}) {
            s.set(c[0], c[1], 6, TreasureThronesMod.GOLD_CHANDELIER, forward);
        }

        // ---- the dancers
        Item[][] outfits = {
            {Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, Items.EMERALD},
            {Items.DIAMOND_CHESTPLATE, null, Items.DIAMOND_BOOTS, Items.GOLD_INGOT},
            {null, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, Items.DIAMOND},
            {Items.NETHERITE_CHESTPLATE, Items.GOLDEN_LEGGINGS, null, Items.GOLDEN_APPLE},
            {Items.GOLDEN_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.GOLDEN_BOOTS, Items.TOTEM_OF_UNDYING},
        };
        int[][] spots = {{-3, 8}, {-2, 10}, {0, 9}, {2, 10}, {3, 8}};
        for (int i = 0; i < spots.length; i++) {
            spawnDancer(s, spots[i][0], spots[i][1], back.toYRot(), outfits[i]);
        }
    }

    private static boolean isPillar(int a, int b) {
        boolean side = Math.abs(a) == HALF_WIDTH && (b == 0 || b == 4 || b == 8 || b == DEPTH - 1);
        boolean ends = (b == 0 || b == DEPTH - 1) && Math.abs(a) == 3;
        return side || ends;
    }

    private static void spawnDancer(B s, int a, int b, float yaw, Item[] outfit) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("hide_description", true);
        Entity entity = EntityType.loadEntityRecursive(EntityTypes.MANNEQUIN, tag, s.level(), EntitySpawnReason.TRIGGERED, EntityProcessor.NOP);
        if (!(entity instanceof LivingEntity dancer)) {
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(s.at(a, b, 1));
        dancer.snapTo(spot.x, spot.y, spot.z, yaw, 0);
        dancer.setYHeadRot(yaw);
        dancer.setYBodyRot(yaw);
        dancer.setInvulnerable(true);
        dancer.addTag(DjBoothBlockEntity.DANCER_TAG);
        EquipmentSlot[] slots = {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        for (int i = 0; i < slots.length; i++) {
            if (outfit[i] != null) dancer.setItemSlot(slots[i], new ItemStack(outfit[i]));
        }
        s.level().addFreshEntity(dancer);
    }
}
