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
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class RenderChunkRegion implements BlockAndTintGetter {
    private final int centerX;
    private final int centerZ;
    protected final RenderChunk[][] chunks;
    protected final Level level;

    RenderChunkRegion(Level level, int centerX, int centerZ, RenderChunk[][] chunks) {
        this.level = level;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.chunks = chunks;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int i = SectionPos.blockToSectionCoord(pos.getX()) - this.centerX;
        int j = SectionPos.blockToSectionCoord(pos.getZ()) - this.centerZ;
        return this.chunks[i][j].getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        int i = SectionPos.blockToSectionCoord(pos.getX()) - this.centerX;
        int j = SectionPos.blockToSectionCoord(pos.getZ()) - this.centerZ;
        return this.chunks[i][j].getBlockState(pos).getFluidState();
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
        int i = SectionPos.blockToSectionCoord(pos.getX()) - this.centerX;
        int j = SectionPos.blockToSectionCoord(pos.getZ()) - this.centerZ;
        return this.chunks[i][j].getBlockEntity(pos);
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

