package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

public interface WorldEventListener {
    void notifyBlockChanged(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i);

    void notifyLightChanged(BlockPos blockPos);

    void notifyRegionChanged(int i, int j, int k, int l, int m, int n);

    void playSound(@Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, double d, double e, double f, float g, float h);

    void playGlobalSound(SoundEvent soundEvent, BlockPos blockPos);

    void addParticle(int i, boolean bl, double d, double e, double f, double g, double h, double j, int... is);

    void addParticle(int i, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double j, int... is);

    void notifyEntityAdded(Entity entity);

    void notifyEntityRemoved(Entity entity);

    void doGlobalEvent(int i, BlockPos blockPos, int j);

    void doEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j);

    void updateBlockMiningProgress(int i, BlockPos blockPos, int j);
}

