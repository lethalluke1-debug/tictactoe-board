package com.pricepads;

import com.mojang.math.Transformation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/** Remembers a pad's price, and owns the display entities that draw them on top. */
public class PricePadBlockEntity extends BlockEntity {
    private static final String DISPLAY_TAG = "pricepads_display";
    private static final float TILT = (float) Math.sqrt(0.5); // -90 degrees around X = lying flat, facing up

    private int price = PricePadsMod.MIN_PRICE;

    public PricePadBlockEntity(BlockPos pos, BlockState state) {
        super(PricePadsMod.PRICE_PAD_ENTITY, pos, state);
    }

    public int price() {
        return price;
    }

    void configure(ServerLevel level, int price) {
        this.price = price;
        setChanged();
        removeDisplays(level);
        spawnDisplays(level);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("price", price);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        price = input.getIntOr("price", PricePadsMod.MIN_PRICE);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) {
            removeDisplays(server);
        }
    }

    private String posTag() {
        return "pricepads_" + worldPosition.getX() + "_" + worldPosition.getY() + "_" + worldPosition.getZ();
    }

    private void removeDisplays(ServerLevel level) {
        String mine = posTag();
        for (Entity e : level.getEntities((Entity) null, new AABB(worldPosition).inflate(0.5),
                e -> e.entityTags().contains(mine))) {
            e.discard();
        }
    }

    private void spawnDisplays(ServerLevel level) {
        RegistryOps<Tag> ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        float yaw = getBlockState().getValue(PricePadBlock.FACING).toYRot();
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 2 / 16.0, z = worldPosition.getZ() + 0.5;

        // "$price" in the Minecraft font, centred on the pad, with a black outline made of 8 shadow copies
        String text = "$" + price;
        float scale = text.length() >= 4 ? 1.15f : 1.3f;
        float centre = 0.125f * scale;   // the text grows "up" (away from the reader) from its origin, so shift it back by half its height
        float px = 0.025f * scale;       // one font pixel
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                spawn(level, EntityTypes.TEXT_DISPLAY, text(ops, Component.literal(text).withStyle(ChatFormatting.BLACK),
                    dx * px, 0.012f, centre + dz * px, scale), x, y, z, yaw);
            }
        }
        spawn(level, EntityTypes.TEXT_DISPLAY, text(ops, Component.literal(text).withStyle(ChatFormatting.WHITE),
            0, 0.018f, centre, scale), x, y, z, yaw);
    }

    private CompoundTag text(RegistryOps<Tag> ops, Component text, float tx, float ty, float tz, float scale) {
        CompoundTag tag = base(tx, ty, tz, scale);
        ComponentSerialization.CODEC.encodeStart(ops, text).result().ifPresent(t -> tag.put("text", t));
        tag.putInt("background", 0);
        tag.putBoolean("shadow", false);
        tag.putInt("line_width", 200);
        return tag;
    }

    private static CompoundTag base(float tx, float ty, float tz, float scale) {
        CompoundTag tag = new CompoundTag();
        CompoundTag transform = new CompoundTag();
        transform.put("left_rotation", floats(-TILT, 0, 0, TILT));
        transform.put("right_rotation", floats(0, 0, 0, 1));
        transform.put("translation", floats(tx, ty, tz));
        transform.put("scale", floats(scale, scale, scale));
        tag.put("transformation", transform);
        tag.putString("billboard", "fixed");
        CompoundTag light = new CompoundTag();
        light.putInt("sky", 15);
        light.putInt("block", 15);
        tag.put("brightness", light);
        tag.putFloat("view_range", 0.6f);
        return tag;
    }

    private static ListTag floats(float... values) {
        ListTag list = new ListTag();
        for (float v : values) list.add(FloatTag.valueOf(v));
        return list;
    }

    private void spawn(ServerLevel level, EntityType<? extends Display> type, CompoundTag tag,
                       double x, double y, double z, float yaw) {
        Entity entity = EntityType.loadEntityRecursive(type, tag, level, EntitySpawnReason.TRIGGERED, EntityProcessor.NOP);
        if (entity == null) return;
        entity.snapTo(x, y, z, yaw, 0);
        entity.addTag(DISPLAY_TAG);
        entity.addTag(posTag());
        level.addFreshEntity(entity);
    }
}
