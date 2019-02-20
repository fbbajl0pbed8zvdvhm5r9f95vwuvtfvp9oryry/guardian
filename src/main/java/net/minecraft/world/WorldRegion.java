package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;

public class WorldRegion implements BlockBiomeView {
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

    @Nullable
    private ChunkAccess m_65544352(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.chunkX;
        int j = (blockPos.getZ() >> 4) - this.chunkZ;
        return i >= 0 && i < this.chunks.length && j >= 0 && j < this.chunks[i].length ? this.chunks[i][j] : null;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.m_65544352(blockPos);
        return chunkAccess == null ? null : chunkAccess.getBlockEntity(blockPos);
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (World.isOutsideWorldHeight(blockPos)) {
            return Blocks.AIR.defaultState();
        }

        ChunkAccess chunkAccess = this.m_65544352(blockPos);
        return chunkAccess != null ? chunkAccess.getBlockState(blockPos) : Blocks.BEDROCK.defaultState();
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        if (World.isOutsideWorldHeight(blockPos)) {
            return Fluids.EMPTY.defaultState();
        }

        ChunkAccess chunkAccess = this.m_65544352(blockPos);
        return chunkAccess != null ? chunkAccess.getFluidState(blockPos) : Fluids.EMPTY.defaultState();
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.m_65544352(blockPos);
        return chunkAccess == null ? Biomes.PLAINS : chunkAccess.m_60829861(blockPos);
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.world.getLight(lightType, blockPos);
    }
}

