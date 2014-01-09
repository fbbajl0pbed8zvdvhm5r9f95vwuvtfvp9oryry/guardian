package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class EmptyChunk extends WorldChunk {
    public EmptyChunk(World var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean isAt(int var1, int var2) {
        return var1 == this.chunkX && var2 == this.chunkZ;
    }

    @Override
    public int getHeight(int var1, int var2) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void populateHeightMapOnly() {
    }

    @Override
    public void populateHeightMap() {
    }

    @Override
    public Block getBlock(BlockPos var1) {
        return Blocks.AIR;
    }

    @Override
    public int getOpacity(BlockPos var1) {
        return 255;
    }

    @Override
    public boolean setBlockWithMetadata(BlockPos var1, Block var2, int var3) {
        return true;
    }

    @Override
    public int getBlockMetadata(BlockPos var1) {
        return 0;
    }

    @Override
    public boolean setBlockMetadata(BlockPos var1, int var2) {
        return false;
    }

    @Override
    public int getLight(LightType var1, BlockPos var2) {
        return 0;
    }

    @Override
    public void setLight(LightType var1, BlockPos var2, int var3) {
    }

    @Override
    public int getLight(BlockPos var1, int var2) {
        return 0;
    }

    @Override
    public void addEntity(Entity var1) {
    }

    @Override
    public void removeEntity(Entity var1) {
    }

    @Override
    public void removeEntity(Entity var1, int var2) {
    }

    @Override
    public boolean hasSkyAccess(BlockPos var1) {
        return false;
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        return null;
    }

    @Override
    public void addBlockEntity(BlockEntity var1) {
    }

    @Override
    public void setBlockEntity(BlockPos var1, BlockEntity var2) {
    }

    @Override
    public void removeBlockEntity(BlockPos var1) {
    }

    @Override
    public void load() {
    }

    @Override
    public void unload() {
    }

    @Override
    public void markDirty() {
    }

    @Override
    public void getEntities(Entity var1, Box var2, List var3, EntityFilter var4) {
    }

    @Override
    public void getEntitiesOfType(Class var1, Box var2, List var3, EntityFilter var4) {
    }

    @Override
    public boolean shouldSave(boolean var1) {
        return false;
    }

    @Override
    public Random getRandomForSlime(long var1) {
        return new Random(
            this.getWorld().getSeed()
                    + this.chunkX * this.chunkX * 4987142
                    + this.chunkX * 5947611
                    + this.chunkZ * this.chunkZ * 4392871L
                    + this.chunkZ * 389711
                ^ var1
        );
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public boolean isEmpty(int var1, int var2) {
        return true;
    }
}

