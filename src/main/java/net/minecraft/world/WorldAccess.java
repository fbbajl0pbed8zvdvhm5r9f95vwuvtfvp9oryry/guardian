package net.minecraft.world;

import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.unmapped.C_97772630;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.tick.TickList;

public interface WorldAccess extends EntityView, WorldView, C_97772630 {
    long getSeed();

    default float getMoonSize() {
        return Dimension.MOON_PHASE_TO_SIZE[this.getDimension().getMoonPhase(this.getData().getTimeOfDay())];
    }

    default float getTimeOfDay(float f) {
        return this.getDimension().getTimeOfDay(this.getData().getTimeOfDay(), f);
    }

    @Environment(EnvType.CLIENT)
    default int getMoonPhase() {
        return this.getDimension().getMoonPhase(this.getData().getTimeOfDay());
    }

    TickList<Block> getBlockTicks();

    TickList<Fluid> getFluidTicks();

    World getWorld();

    WorldData getData();

    LocalDifficulty getLocalDifficulty(BlockPos blockPos);

    default Difficulty getDifficulty() {
        return this.getData().getDifficulty();
    }

    ChunkSource getChunkSource();

    @Override
    default boolean isChunkLoaded(int i, int j) {
        return this.getChunkSource().m_78010890(i, j);
    }

    Random getRandom();

    void onBlockChanged(BlockPos blockPos, Block block);

    @Environment(EnvType.CLIENT)
    BlockPos getSpawnPoint();

    void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g);

    void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i);

    void m_92696259(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j);

    default void m_19194712(int i, BlockPos blockPos, int j) {
        this.m_92696259(null, i, blockPos, j);
    }

    @Override
    default Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, VoxelShape voxelShape, Set<Entity> set) {
        return EntityView.super.getEntityCollisions(entity, voxelShape, set);
    }

    @Override
    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return EntityView.super.isUnobstructed(entity, voxelShape);
    }
}

