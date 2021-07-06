package net.minecraft.client.renderer.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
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
    protected final Level level;

    /**
     * @return a new {@code RenderChunkRegion}, or {@code null} if the chunk is empty (only contains air)
     */
    @Nullable
    public static RenderChunkRegion createIfNotEmpty(Level level, BlockPos from, BlockPos to, int padding) {
        int i = SectionPos.blockToSectionCoord(from.getX() - padding);
        int j = SectionPos.blockToSectionCoord(from.getZ() - padding);
        int k = SectionPos.blockToSectionCoord(to.getX() + padding);
        int l = SectionPos.blockToSectionCoord(to.getZ() + padding);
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

    public static boolean isAllEmpty(BlockPos from, BlockPos to, int x, int z, LevelChunk[][] chunks) {
        for (int i = SectionPos.blockToSectionCoord(from.getX()); i <= SectionPos.blockToSectionCoord(to.getX()); i++) {
            for (int j = SectionPos.blockToSectionCoord(from.getZ()); j <= SectionPos.blockToSectionCoord(to.getZ()); j++) {
                LevelChunk levelChunk = chunks[i - x][j - z];
                if (!levelChunk.isYSpaceEmpty(from.getY(), to.getY())) {
                    return false;
                }
            }
        }

        return true;
    }

    public RenderChunkRegion(Level level, int centerX, int centerZ, LevelChunk[][] chunks, BlockPos start, BlockPos end) {
        this.level = level;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.chunks = chunks;
        this.start = start;
        this.xLength = end.getX() - start.getX() + 1;
        this.yLength = end.getY() - start.getY() + 1;
        this.zLength = end.getZ() - start.getZ() + 1;
        this.blockStates = new BlockState[this.xLength * this.yLength * this.zLength];

        for (BlockPos blockPos : BlockPos.betweenClosed(start, end)) {
            int i = SectionPos.blockToSectionCoord(blockPos.getX()) - centerX;
            int j = SectionPos.blockToSectionCoord(blockPos.getZ()) - centerZ;
            LevelChunk levelChunk = chunks[i][j];
            int k = this.index(blockPos);
            this.blockStates[k] = levelChunk.getBlockState(blockPos);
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
        return this.blockStates[this.index(pos)].getFluidState();
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        return this.level.getShade(direction, shade);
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
        int i = SectionPos.blockToSectionCoord(pos.getX()) - this.centerX;
        int j = SectionPos.blockToSectionCoord(pos.getZ()) - this.centerZ;
        return this.chunks[i][j].getBlockEntity(pos, creationType);
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
        return this.level.getBlockTint(pos, colorResolver);
    }

    @Override
    public int getMinBuildHeight() {
        return this.level.getMinBuildHeight();
    }

    @Override
    public int getHeight() {
        return this.level.getHeight();
    }
}

