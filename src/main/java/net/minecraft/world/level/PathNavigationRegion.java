package net.minecraft.world.level;

import com.google.common.base.Suppliers;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PathNavigationRegion implements BlockGetter, CollisionGetter {
    protected final int centerX;
    protected final int centerZ;
    protected final ChunkAccess[][] chunks;
    protected boolean allEmpty;
    protected final Level level;
    private final Supplier<Holder<Biome>> plains;

    public PathNavigationRegion(Level level, BlockPos blockPos, BlockPos blockPos2) {
        this.level = level;
        this.plains = Suppliers.memoize(() -> {
            return level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        });
        this.centerX = SectionPos.blockToSectionCoord(blockPos.getX());
        this.centerZ = SectionPos.blockToSectionCoord(blockPos.getZ());
        int i = SectionPos.blockToSectionCoord(blockPos2.getX());
        int j = SectionPos.blockToSectionCoord(blockPos2.getZ());
        this.chunks = new ChunkAccess[i - this.centerX + 1][j - this.centerZ + 1];
        ChunkSource chunkSource = level.getChunkSource();
        this.allEmpty = true;

        int m;
        int n;
        for(m = this.centerX; m <= i; ++m) {
            for(n = this.centerZ; n <= j; ++n) {
                this.chunks[m - this.centerX][n - this.centerZ] = chunkSource.getChunkNow(m, n);
            }
        }

        for(m = SectionPos.blockToSectionCoord(blockPos.getX()); m <= SectionPos.blockToSectionCoord(blockPos2.getX()); ++m) {
            for(n = SectionPos.blockToSectionCoord(blockPos.getZ()); n <= SectionPos.blockToSectionCoord(blockPos2.getZ()); ++n) {
                ChunkAccess chunkAccess = this.chunks[m - this.centerX][n - this.centerZ];
                if (chunkAccess != null && !chunkAccess.isYSpaceEmpty(blockPos.getY(), blockPos2.getY())) {
                    this.allEmpty = false;
                    return;
                }
            }
        }

    }

    private ChunkAccess getChunk(BlockPos blockPos) {
        return this.getChunk(SectionPos.blockToSectionCoord(blockPos.getX()), SectionPos.blockToSectionCoord(blockPos.getZ()));
    }

    private ChunkAccess getChunk(int i, int j) {
        int k = i - this.centerX;
        int l = j - this.centerZ;
        if (k >= 0 && k < this.chunks.length && l >= 0 && l < this.chunks[k].length) {
            ChunkAccess chunkAccess = this.chunks[k][l];
            return (ChunkAccess)(chunkAccess != null ? chunkAccess : new EmptyLevelChunk(this.level, new ChunkPos(i, j), (Holder)this.plains.get()));
        } else {
            return new EmptyLevelChunk(this.level, new ChunkPos(i, j), (Holder)this.plains.get());
        }
    }

    public WorldBorder getWorldBorder() {
        return this.level.getWorldBorder();
    }

    public BlockGetter getChunkForCollisions(int i, int j) {
        return this.getChunk(i, j);
    }

    public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB aABB) {
        return List.of();
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.getChunk(blockPos);
        return chunkAccess.getBlockEntity(blockPos);
    }

    public BlockState getBlockState(BlockPos blockPos) {
        if (this.isOutsideBuildHeight(blockPos)) {
            return Blocks.AIR.defaultBlockState();
        } else {
            ChunkAccess chunkAccess = this.getChunk(blockPos);
            return chunkAccess.getBlockState(blockPos);
        }
    }

    public FluidState getFluidState(BlockPos blockPos) {
        if (this.isOutsideBuildHeight(blockPos)) {
            return Fluids.EMPTY.defaultFluidState();
        } else {
            ChunkAccess chunkAccess = this.getChunk(blockPos);
            return chunkAccess.getFluidState(blockPos);
        }
    }

    public int getMinBuildHeight() {
        return this.level.getMinBuildHeight();
    }

    public int getHeight() {
        return this.level.getHeight();
    }

    public ProfilerFiller getProfiler() {
        return this.level.getProfiler();
    }
}

