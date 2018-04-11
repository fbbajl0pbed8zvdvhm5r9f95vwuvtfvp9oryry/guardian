package net.minecraft.world;

import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.WorldStorage;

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

    boolean hasScheduledTick(BlockPos blockPos, Block block);

    void tickBlock(BlockPos blockPos, BlockState blockState);

    void scheduleTick(BlockPos blockPos, Block block, int i);

    World getWorld();

    WorldData getData();

    LocalDifficulty getLocalDifficulty(BlockPos blockPos);

    @Nullable
    <T extends SavedData> T loadSavedData(Function<String, T> function, String string);

    void setSavedData(String string, SavedData savedData);

    default Difficulty getDifficulty() {
        return this.getData().getDifficulty();
    }

    ChunkSource getChunkSource();

    WorldStorage getStorage();

    Random getRandom();

    void onBlockChanged(BlockPos blockPos, Block block);

    BlockPos getSpawnPoint();

    int getHeight(HeightMap.Type type, int i, int j);

    int getHeight(int i, int j);

    void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g);

    void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i);
}

