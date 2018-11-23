package net.minecraft.world;

import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.unmapped.C_97772630;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.tick.TickList;

public interface WorldAccess extends WorldView, C_97772630, SavedDataAccess {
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

    default ChunkAccess getChunk(BlockPos blockPos) {
        return this.getChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    ChunkAccess getChunkAt(int i, int j);

    ChunkAccess getChunkAt(int i, int j, ChunkStatus chunkStatus);

    default <T extends Entity> List<T> getEntities(Class<? extends T> class_, Box box) {
        return this.getEntities(class_, box, EntityFilter.NOT_SPECTATOR);
    }

    <T extends Entity> List<T> getEntities(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate);

    World getWorld();

    WorldData getData();

    LocalDifficulty getLocalDifficulty(BlockPos blockPos);

    default Difficulty getDifficulty() {
        return this.getData().getDifficulty();
    }

    ChunkSource getChunkSource();

    default boolean hasChunkAt(int i, int j) {
        return this.getChunkSource().m_78010890(i, j);
    }

    WorldStorage getStorage();

    Random getRandom();

    void onBlockChanged(BlockPos blockPos, Block block);

    BlockPos getSpawnPoint();

    void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g);

    void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i);
}

