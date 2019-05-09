package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.dimension.Dimension;

public class WorldRegion implements WorldView {
    protected final int chunkX;
    protected final int chunkZ;
    protected final ChunkAccess[][] chunks;
    protected boolean empty;
    protected final World world;

    public WorldRegion(World world, BlockPos blockPos, BlockPos blockPos2) {
        this.world = world;
        this.chunkX = blockPos.getX() >> 4;
        this.chunkZ = blockPos.getZ() >> 4;
        int i = blockPos2.getX() >> 4;
        int j = blockPos2.getZ() >> 4;
        this.chunks = new ChunkAccess[i - this.chunkX + 1][j - this.chunkZ + 1];
        this.empty = true;

        for (int k = this.chunkX; k <= i; k++) {
            for (int l = this.chunkZ; l <= j; l++) {
                this.chunks[k - this.chunkX][l - this.chunkZ] = world.m_62555072(k, l, ChunkStatus.FULL_CHUNK, false);
            }
        }

        for (int m = blockPos.getX() >> 4; m <= blockPos2.getX() >> 4; m++) {
            for (int n = blockPos.getZ() >> 4; n <= blockPos2.getZ() >> 4; n++) {
                ChunkAccess chunkAccess = this.chunks[m - this.chunkX][n - this.chunkZ];
                if (chunkAccess != null && !chunkAccess.m_90247949(blockPos.getY(), blockPos2.getY())) {
                    this.empty = false;
                    return;
                }
            }
        }
    }

    @Override
    public int getLight(BlockPos blockPos, int i) {
        return this.world.getLight(blockPos, i);
    }

    @Nullable
    @Override
    public ChunkAccess m_62555072(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        int k = i - this.chunkX;
        int l = j - this.chunkZ;
        if (k >= 0 && k < this.chunks.length && l >= 0 && l < this.chunks[k].length) {
            ChunkAccess chunkAccess = this.chunks[k][l];
            return chunkAccess != null ? chunkAccess : new EmptyChunk(this.world, new ChunkPos(i, j));
        } else {
            return new EmptyChunk(this.world, new ChunkPos(i, j));
        }
    }

    @Override
    public boolean isChunkLoaded(int i, int j) {
        int k = i - this.chunkX;
        int l = j - this.chunkZ;
        return k >= 0 && k < this.chunks.length && l >= 0 && l < this.chunks[k].length;
    }

    @Override
    public BlockPos getHeight(HeightMap.Type type, BlockPos blockPos) {
        return this.world.getHeight(type, blockPos);
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        return this.world.getHeight(type, i, j);
    }

    @Override
    public int getAmbientDarkness() {
        return this.world.getAmbientDarkness();
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.world.getWorldBorder();
    }

    @Override
    public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return true;
    }

    @Override
    public boolean isClient() {
        return false;
    }

    @Override
    public int getSeaLevel() {
        return this.world.getSeaLevel();
    }

    @Override
    public Dimension getDimension() {
        return this.world.getDimension();
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.m_13730734(blockPos);
        return chunkAccess.getBlockEntity(blockPos);
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (World.isOutsideWorldHeight(blockPos)) {
            return Blocks.AIR.defaultState();
        }

        ChunkAccess chunkAccess = this.m_13730734(blockPos);
        return chunkAccess.getBlockState(blockPos);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        if (World.isOutsideWorldHeight(blockPos)) {
            return Fluids.EMPTY.defaultState();
        }

        ChunkAccess chunkAccess = this.m_13730734(blockPos);
        return chunkAccess.getFluidState(blockPos);
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.m_13730734(blockPos);
        return chunkAccess.m_60829861(blockPos);
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.world.getLight(lightType, blockPos);
    }
}

