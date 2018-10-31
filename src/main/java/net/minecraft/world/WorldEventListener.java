package net.minecraft.world;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

public interface WorldEventListener {
    void notifyBlockChanged(BlockView blockView, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i);

    default void m_60734416(int i, int j, int k, int l, int m, int n) {
        for (int o = k - 1; o <= n + 1; o++) {
            for (int p = i - 1; p <= l + 1; p++) {
                for (int q = j - 1; q <= m + 1; q++) {
                    this.notifyRegionChanged(p >> 4, q >> 4, o >> 4);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    default void m_10105722(int i, int j, int k) {
        for (int l = k - 1; l <= k + 1; l++) {
            for (int m = i - 1; m <= i + 1; m++) {
                for (int n = j - 1; n <= j + 1; n++) {
                    this.notifyRegionChanged(m, n, l);
                }
            }
        }
    }

    default void notifyRegionChanged(int i, int j, int k) {
    }

    void playSound(@Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, double d, double e, double f, float g, float h);

    void playSound(@Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, Entity entity, float f, float g);

    void playGlobalSound(SoundEvent soundEvent, BlockPos blockPos);

    void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i);

    void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i);

    void notifyEntityAdded(Entity entity);

    void notifyEntityRemoved(Entity entity);

    void doGlobalEvent(int i, BlockPos blockPos, int j);

    void doEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j);

    void updateBlockMiningProgress(int i, BlockPos blockPos, int j);
}

