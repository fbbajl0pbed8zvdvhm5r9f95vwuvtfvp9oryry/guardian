package net.minecraft.world.level;

import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.dimension.Dimension;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface LevelAccessor extends EntityGetter, LevelReader, LevelSimulatedRW {
    long getSeed();

    default float getMoonBrightness() {
        return Dimension.MOON_BRIGHTNESS_PER_PHASE[this.getDimension().getMoonPhase(this.getLevelData().getDayTime())];
    }

    default float getTimeOfDay(float f) {
        return this.getDimension().getTimeOfDay(this.getLevelData().getDayTime(), f);
    }

    @Environment(EnvType.CLIENT)
    default int getMoonPhase() {
        return this.getDimension().getMoonPhase(this.getLevelData().getDayTime());
    }

    TickList<Block> getBlockTicks();

    TickList<Fluid> getLiquidTicks();

    Level getLevel();

    LevelData getLevelData();

    DifficultyInstance getCurrentDifficultyAt(BlockPos var1);

    default Difficulty getDifficulty() {
        return this.getLevelData().getDifficulty();
    }

    ChunkSource getChunkSource();

    default boolean hasChunk(int i, int j) {
        return this.getChunkSource().hasChunk(i, j);
    }

    Random getRandom();

    default void blockUpdated(BlockPos blockPos, Block block) {
    }

    @Environment(EnvType.CLIENT)
    BlockPos getSharedSpawnPos();

    void playSound(@Nullable Player var1, BlockPos var2, SoundEvent var3, SoundSource var4, float var5, float var6);

    void addParticle(ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12);

    void levelEvent(@Nullable Player var1, int var2, BlockPos var3, int var4);

    default int getHeight() {
        return this.getDimension().isHasCeiling() ? 128 : 256;
    }

    default void levelEvent(int i, BlockPos blockPos, int j) {
        this.levelEvent((Player)null, i, blockPos, j);
    }

    default Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB aABB, Set<Entity> set) {
        return EntityGetter.super.getEntityCollisions(entity, aABB, set);
    }

    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return EntityGetter.super.isUnobstructed(entity, voxelShape);
    }

    default BlockPos getHeightmapPos(Heightmap.Types types, BlockPos blockPos) {
        return LevelReader.super.getHeightmapPos(types, blockPos);
    }
}

