package com.treasurethrones;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Plays the beat and moves the dancers. Runs on the server only. */
public class DjBoothBlockEntity extends BlockEntity {
    /** Mannequins with this tag dance when a DJ booth within 12 blocks is playing. */
    public static final String DANCER_TAG = "treasurethrones_dancer";
    private static final int BEAT = 10; // ticks per beat (120 BPM)
    // a bass line in semitones above F#3, one note per half beat
    private static final int[] BASS = {6, 6, 13, 6, 9, 9, 11, 13, 4, 4, 11, 4, 6, 8, 9, 11};
    private static final int[] BELL = {18, 21, 23, 21, 18, 16, 18, -1};

    private List<Mannequin> dancers = List.of();

    public DjBoothBlockEntity(BlockPos pos, BlockState state) {
        super(TreasureThronesMod.DJ_BOOTH_ENTITY, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DjBoothBlockEntity booth) {
        if (!state.getValue(DjBoothBlock.PLAYING)) {
            return;
        }
        long t = level.getGameTime();
        playBeat(level, pos, t);

        if (t % 20 == 0) {
            booth.dancers = findDancers(level, pos);
        }
        Direction facing = state.getValue(DjBoothBlock.FACING);
        for (int i = 0; i < booth.dancers.size(); i++) {
            Mannequin dancer = booth.dancers.get(i);
            if (dancer.isAlive()) {
                dance(dancer, t, i, facing.toYRot());
            }
        }
    }

    void stopDancing() {
        if (level == null) return;
        for (Mannequin dancer : findDancers(level, worldPosition)) {
            dancer.setPose(Pose.STANDING);
        }
    }

    private static List<Mannequin> findDancers(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(Mannequin.class, new AABB(pos).inflate(12, 4, 12),
            m -> m.entityTags().contains(DANCER_TAG));
    }

    /** Each dancer gets one of three styles: spinning, swaying, or turning on the beat. */
    private static void dance(Mannequin dancer, long t, int i, float roomYaw) {
        long beat = t / BEAT;
        float yaw = switch (i % 3) {
            case 0 -> (t * 14 + i * 70) % 360;                                   // spin
            case 1 -> roomYaw + Mth.sin((t + i * 7) * 0.25f) * 40;               // sway
            default -> roomYaw + ((beat + i) % 4) * 90;                          // turn on the beat
        };
        dancer.setYRot(yaw);
        dancer.setYBodyRot(yaw);
        dancer.setYHeadRot(yaw + Mth.sin(t * 0.5f) * 20);

        if (t % BEAT == 0) {
            boolean down = (beat + i) % 2 == 0;
            dancer.setPose(down ? Pose.CROUCHING : Pose.STANDING);
        }
        if (t % (BEAT / 2) == 0) {
            dancer.swing(((t / (BEAT / 2)) + i) % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, true);
        }
    }

    private static void playBeat(Level level, BlockPos pos, long t) {
        long half = t / (BEAT / 2);
        if (t % BEAT == 0) {
            play(level, pos, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.0f, 0);
        }
        if (t % (BEAT * 2) == BEAT) {
            play(level, pos, SoundEvents.NOTE_BLOCK_SNARE.value(), 0.7f, 0);
        }
        if (t % BEAT == BEAT / 2) {
            play(level, pos, SoundEvents.NOTE_BLOCK_HAT.value(), 0.5f, 12);
        }
        if (t % (BEAT / 2) == 0) {
            play(level, pos, SoundEvents.NOTE_BLOCK_BASS.value(), 0.9f, BASS[(int) (half % BASS.length)]);
        }
        if (t % (BEAT * 2) == 0) {
            int note = BELL[(int) ((t / (BEAT * 2)) % BELL.length)];
            if (note >= 0) play(level, pos, SoundEvents.NOTE_BLOCK_BELL.value(), 0.45f, note - 12);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5,
                    0, ((t / (BEAT * 2)) % 24) / 24.0, 0, 0, 1);
            }
        }
    }

    /** Note block pitch: 0 = F#3 ... 24 = F#5. */
    private static void play(Level level, BlockPos pos, SoundEvent sound, float volume, int note) {
        float pitch = (float) Math.pow(2.0, (note - 12) / 12.0);
        level.playSound(null, pos, sound, SoundSource.RECORDS, volume * 1.5f, pitch);
    }
}
