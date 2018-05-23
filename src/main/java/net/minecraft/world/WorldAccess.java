package net.minecraft.world;

import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.tick.TickList;

public interface WorldAccess extends WorldView, ModifiableWorld {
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

    World getWorld();

    WorldData getData();

    LocalDifficulty getLocalDifficulty(BlockPos blockPos);

    @Nullable
    <T extends SavedData> T loadSavedData(Function<String, T> function, String string);

    @Nullable
    SavedDataStorage getSavedDataStorage();

    void setSavedData(String string, SavedData savedData);

    default Difficulty getDifficulty() {
        return this.getData().getDifficulty();
    }

    ChunkSource getChunkSource();

    WorldStorage getStorage();

    Random getRandom();

    void onBlockChanged(BlockPos blockPos, Block block);

    BlockPos getSpawnPoint();

    void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g);

    void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i);
}

