package net.minecraft.world.level.chunk;

import javax.annotation.Nullable;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class EmptyLevelChunk extends LevelChunk {
    public EmptyLevelChunk(Level level, ChunkPos pos) {
        super(level, pos, new EmptyLevelChunk.EmptyChunkBiomeContainer(level));
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return Blocks.VOID_AIR.defaultBlockState();
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos pos, BlockState state, boolean isMoving) {
        return null;
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public int getLightEmission(BlockPos pos) {
        return 0;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos, LevelChunk.EntityCreationType creationMode) {
        return null;
    }

    @Override
    public void addAndRegisterBlockEntity(BlockEntity blockEntity) {
    }

    @Override
    public void setBlockEntity(BlockEntity blockEntity) {
    }

    @Override
    public void removeBlockEntity(BlockPos pos) {
    }

    /**
     * Sets the isModified flag for this Chunk
     */
    @Override
    public void markUnsaved() {
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    /**
     * Returns whether the ExtendedBlockStorages containing levels (in blocks) from arg 1 to arg 2 are fully empty (true) or not (false).
     */
    @Override
    public boolean isYSpaceEmpty(int startY, int endY) {
        return true;
    }

    @Override
    public ChunkHolder.FullChunkStatus getFullStatus() {
        return ChunkHolder.FullChunkStatus.BORDER;
    }

    static class EmptyChunkBiomeContainer extends ChunkBiomeContainer {
        private static final Biome[] EMPTY_BIOMES = new Biome[0];

        public EmptyChunkBiomeContainer(Level level) {
            super(level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY), level, EMPTY_BIOMES);
        }

        @Override
        public int[] writeBiomes() {
            throw new UnsupportedOperationException("Can not write biomes of an empty chunk");
        }

        @Override
        public Biome getNoiseBiome(int x, int y, int z) {
            return Biomes.PLAINS;
        }
    }
}

