package net.minecraft.client.renderer.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class RenderChunkRegion implements BlockAndTintGetter {
    protected final int centerX;
    protected final int centerZ;
    protected final BlockPos start;
    protected final int xLength;
    protected final int yLength;
    protected final int zLength;
    protected final LevelChunk[][] chunks;
    protected final BlockState[] blockStates;
    protected final FluidState[] fluidStates;
    protected final Level level;

    /**
     * generates a RenderChunkCache, but returns null if the chunk is empty (contains only air)
     */
    @Nullable
    public static RenderChunkRegion createIfNotEmpty(Level level, BlockPos from, BlockPos to, int padding) {
        int i = from.getX() - padding >> 4;
        int j = from.getZ() - padding >> 4;
        int k = to.getX() + padding >> 4;
        int l = to.getZ() + padding >> 4;
        LevelChunk[][] levelChunks = new LevelChunk[k - i + 1][l - j + 1];

        for (int m = i; m <= k; m++) {
            for (int n = j; n <= l; n++) {
                levelChunks[m - i][n - j] = level.getChunk(m, n);
            }
        }

        if (isAllEmpty(from, to, i, j, levelChunks)) {
            return null;
        }

        int o = 1;
        BlockPos blockPos = from.offset(-1, -1, -1);
        BlockPos blockPos2 = to.offset(1, 1, 1);
        return new RenderChunkRegion(level, i, j, levelChunks, blockPos, blockPos2);
    }

    public static boolean isAllEmpty(BlockPos blockPos, BlockPos blockPos2, int i, int j, LevelChunk[][] levelChunks) {
        for (int k = blockPos.getX() >> 4; k <= blockPos2.getX() >> 4; k++) {
            for (int l = blockPos.getZ() >> 4; l <= blockPos2.getZ() >> 4; l++) {
                LevelChunk levelChunk = levelChunks[k - i][l - j];
                if (!levelChunk.isYSpaceEmpty(blockPos.getY(), blockPos2.getY())) {
                    return false;
                }
            }
        }

        return true;
    }

    public RenderChunkRegion(Level level, int i, int j, LevelChunk[][] levelChunks, BlockPos blockPos, BlockPos blockPos2) {
        this.level = level;
        this.centerX = i;
        this.centerZ = j;
        this.chunks = levelChunks;
        this.start = blockPos;
        this.xLength = blockPos2.getX() - blockPos.getX() + 1;
        this.yLength = blockPos2.getY() - blockPos.getY() + 1;
        this.zLength = blockPos2.getZ() - blockPos.getZ() + 1;
        this.blockStates = new BlockState[this.xLength * this.yLength * this.zLength];
        this.fluidStates = new FluidState[this.xLength * this.yLength * this.zLength];

        for (BlockPos blockPos3 : BlockPos.betweenClosed(blockPos, blockPos2)) {
            int k = (blockPos3.getX() >> 4) - i;
            int l = (blockPos3.getZ() >> 4) - j;
            LevelChunk levelChunk = levelChunks[k][l];
            int m = this.index(blockPos3);
            this.blockStates[m] = levelChunk.getBlockState(blockPos3);
            this.fluidStates[m] = levelChunk.getFluidState(blockPos3);
        }
    }

    protected final int index(BlockPos pos) {
        return this.index(pos.getX(), pos.getY(), pos.getZ());
    }

    protected int index(int x, int y, int z) {
        int i = x - this.start.getX();
        int j = y - this.start.getY();
        int k = z - this.start.getZ();
        return k * this.xLength * this.yLength + j * this.xLength + i;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return this.blockStates[this.index(pos)];
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.fluidStates[this.index(pos)];
    }

    @Override
    public float getShade(Direction direction, boolean isShade) {
        return this.level.getShade(direction, isShade);
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.level.getLightEngine();
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return this.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos pos, LevelChunk.EntityCreationType creationType) {
        int i = (pos.getX() >> 4) - this.centerX;
        int j = (pos.getZ() >> 4) - this.centerZ;
        return this.chunks[i][j].getBlockEntity(pos, creationType);
    }

    @Override
    public int getBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
        return this.level.getBlockTint(blockPos, colorResolver);
    }
}

