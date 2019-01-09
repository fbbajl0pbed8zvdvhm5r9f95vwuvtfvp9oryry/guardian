package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;

public class WorldRegion implements BlockBiomeView {
    protected final int chunkX;
    protected final int chunkZ;
    protected final WorldChunk[][] chunks;
    protected boolean empty;
    protected final World world;

    public WorldRegion(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
        this.world = world;
        this.chunkX = blockPos.getX() - i >> 4;
        this.chunkZ = blockPos.getZ() - i >> 4;
        int j = blockPos2.getX() + i >> 4;
        int k = blockPos2.getZ() + i >> 4;
        this.chunks = new WorldChunk[j - this.chunkX + 1][k - this.chunkZ + 1];
        this.empty = true;

        for (int l = this.chunkX; l <= j; l++) {
            for (int m = this.chunkZ; m <= k; m++) {
                this.chunks[l - this.chunkX][m - this.chunkZ] = world.m_27928573(l, m);
            }
        }

        for (int n = blockPos.getX() >> 4; n <= blockPos2.getX() >> 4; n++) {
            for (int o = blockPos.getZ() >> 4; o <= blockPos2.getZ() >> 4; o++) {
                WorldChunk worldChunk = this.chunks[n - this.chunkX][o - this.chunkZ];
                if (worldChunk != null && !worldChunk.isEmpty(blockPos.getY(), blockPos2.getY())) {
                    this.empty = false;
                }
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        int i = (blockPos.getX() >> 4) - this.chunkX;
        int j = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunks[i][j].getBlockEntity(blockPos, blockEntityCreationType);
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (!World.isOutsideWorldHeight(blockPos)) {
            int i = (blockPos.getX() >> 4) - this.chunkX;
            int j = (blockPos.getZ() >> 4) - this.chunkZ;
            if (i >= 0 && i < this.chunks.length && j >= 0 && j < this.chunks[i].length) {
                WorldChunk worldChunk = this.chunks[i][j];
                if (worldChunk != null) {
                    return worldChunk.getBlockState(blockPos);
                }
            }
        }

        return Blocks.AIR.defaultState();
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int i = (blockPos.getX() >> 4) - this.chunkX;
            int j = (blockPos.getZ() >> 4) - this.chunkZ;
            if (i >= 0 && i < this.chunks.length && j >= 0 && j < this.chunks[i].length) {
                WorldChunk worldChunk = this.chunks[i][j];
                if (worldChunk != null) {
                    return worldChunk.getFluidState(blockPos);
                }
            }
        }

        return Fluids.EMPTY.defaultState();
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.chunkX;
        int j = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunks[i][j].m_60829861(blockPos);
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.world.getLight(lightType, blockPos);
    }
}

