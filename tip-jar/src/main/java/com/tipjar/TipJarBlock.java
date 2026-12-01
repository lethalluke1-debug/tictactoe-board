package com.tipjar;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A glass tip jar.
 * - Anyone right-clicks it holding an item to tip one of that item (sneak to tip the whole stack).
 * - The owner (whoever placed it) right-clicks with an empty hand to collect every tip.
 * - Anyone else clicking with an empty hand sees whose jar it is and how many tips are in it.
 * - Only the owner (or a creative player) can break it; the tips drop when it breaks.
 */
public class TipJarBlock extends BaseEntityBlock {
    public static final MapCodec<TipJarBlock> CODEC = simpleCodec(TipJarBlock::new);
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 3);
    private static final VoxelShape SHAPE = Shapes.or(
        Block.box(4, 0, 4, 12, 10, 12),
        Block.box(5, 10, 5, 11, 12, 11));

    public TipJarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILL, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TipJarBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof TipJarBlockEntity jar) {
            jar.setOwner(player.getUUID(), player.getName().getString());
        }
    }

    /** Non-owners can't break someone else's jar (creative players still can). */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.isCreative() && level.getBlockEntity(pos) instanceof TipJarBlockEntity jar
                && !jar.isOwner(player.getUUID())) {
            return 0.0f;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || stack.is(TipJarMod.TIP_JAR_ITEM)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof TipJarBlockEntity jar)) {
            return InteractionResult.PASS;
        }

        ItemStack tip = stack.copyWithCount(player.isShiftKeyDown() ? stack.getCount() : 1);
        int moved = jar.insert(tip);
        if (moved == 0) {
            player.sendOverlayMessage(Component.translatable("message.tipjar.full").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        Component itemName = stack.getHoverName();
        if (!player.hasInfiniteMaterials()) {
            stack.shrink(moved);
        }
        updateFill(level, pos, state, jar);

        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.4f);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                6, 0.2, 0.2, 0.2, 0.0);
        }

        boolean ownTip = jar.isOwner(player.getUUID());
        if (!ownTip) {
            Component ownerName = Component.literal(jar.getOwnerName()).withStyle(ChatFormatting.GOLD);
            player.sendOverlayMessage(Component.translatable("message.tipjar.tipped", ownerName, moved, itemName)
                .withStyle(ChatFormatting.GREEN));
            ServerPlayer owner = jar.getOwner() == null ? null : level.getServer().getPlayerList().getPlayer(jar.getOwner());
            if (owner != null) {
                owner.sendSystemMessage(Component.translatable("message.tipjar.received",
                    player.getName().copy().withStyle(ChatFormatting.GOLD), moved, itemName).withStyle(ChatFormatting.GREEN));
                owner.level().playSound(null, owner.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 1.0f, 1.2f);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof TipJarBlockEntity jar)) {
            return InteractionResult.PASS;
        }

        if (!jar.isOwner(player.getUUID())) {
            player.sendOverlayMessage(Component.translatable("message.tipjar.info",
                Component.literal(jar.getOwnerName()).withStyle(ChatFormatting.GOLD), jar.count()));
            return InteractionResult.SUCCESS;
        }

        int total = jar.count();
        if (total == 0) {
            player.sendOverlayMessage(Component.translatable("message.tipjar.empty"));
            return InteractionResult.SUCCESS;
        }
        for (ItemStack s : jar.getItems()) {
            if (!s.isEmpty()) {
                player.getInventory().placeItemBackInInventory(s.copy());
            }
        }
        jar.clear();
        updateFill(level, pos, state, jar);
        level.playSound(null, pos, SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.BLOCKS, 1.0f, 1.0f);
        player.sendOverlayMessage(Component.translatable("message.tipjar.collected", total).withStyle(ChatFormatting.GREEN));
        return InteractionResult.SUCCESS;
    }

    private static void updateFill(Level level, BlockPos pos, BlockState state, TipJarBlockEntity jar) {
        int used = jar.usedSlots();
        int fill = used == 0 ? 0 : used <= 3 ? 1 : used <= 9 ? 2 : 3;
        if (state.getValue(FILL) != fill) {
            level.setBlock(pos, state.setValue(FILL, fill), Block.UPDATE_ALL);
        }
    }
}
