package net.minecraft.world.level.chunk;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.biome.Biomes;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class EmptyLevelChunk extends LevelChunk {
    private static final Biome[] BIOMES;

    public EmptyLevelChunk(Level level, ChunkPos chunkPos) {
        super(level, chunkPos, new ChunkBiomeContainer(level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY), BIOMES));
    }

    public BlockState getBlockState(BlockPos blockPos) {
        return Blocks.VOID_AIR.defaultBlockState();
    }

    @Nullable
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        return null;
    }

    public FluidState getFluidState(BlockPos blockPos) {
        return Fluids.EMPTY.defaultFluidState();
    }

    @Nullable
    public LevelLightEngine getLightEngine() {
        return null;
    }

    public int getLightEmission(BlockPos blockPos) {
        return 0;
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos, LevelChunk.EntityCreationType entityCreationType) {
        return null;
    }

    public void addAndRegisterBlockEntity(BlockEntity blockEntity) {
    }

    public void setBlockEntity(BlockEntity blockEntity) {
    }

    public void removeBlockEntity(BlockPos blockPos) {
    }

    public void markUnsaved() {
    }

    public boolean isEmpty() {
        return true;
    }

    public boolean isYSpaceEmpty(int i, int j) {
        return true;
    }

    public ChunkHolder.FullChunkStatus getFullStatus() {
        return ChunkHolder.FullChunkStatus.BORDER;
    }

    static {
        BIOMES = (Biome[])Util.make(new Biome[ChunkBiomeContainer.BIOMES_SIZE], (biomes) -> {
            Arrays.fill(biomes, Biomes.PLAINS);
        });
    }
}

