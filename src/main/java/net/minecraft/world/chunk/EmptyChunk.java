package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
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
    public int getBlockAt(int var1, int var2, int var3) {
        return 0;
    }

    @Override
    public int getOpacityAt(int var1, int var2, int var3) {
        return 255;
    }

    @Override
    public boolean setBlockWithMetadataAt(int var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public boolean setBlockAt(int var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public int getBlockMetadataAt(int var1, int var2, int var3) {
        return 0;
    }

    @Override
    public boolean setBlockMetadataAt(int var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public int getLightAt(LightType var1, int var2, int var3, int var4) {
        return 0;
    }

    @Override
    public void setLightAt(LightType var1, int var2, int var3, int var4, int var5) {
    }

    @Override
    public int getActualLightAt(int var1, int var2, int var3, int var4) {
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
    public boolean hasSkyAccessAt(int var1, int var2, int var3) {
        return false;
    }

    @Override
    public BlockEntity getBlockEntityAt(int var1, int var2, int var3) {
        return null;
    }

    @Override
    public void addBlockEntity(BlockEntity var1) {
    }

    @Override
    public void setBlockEntityAt(int var1, int var2, int var3, BlockEntity var4) {
    }

    @Override
    public void removeBlockEntityAt(int var1, int var2, int var3) {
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
    public void getEntities(Entity var1, Box var2, List var3) {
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
            this.world.getSeed() + this.chunkX * this.chunkX * 4987142 + this.chunkX * 5947611 + this.chunkZ * this.chunkZ * 4392871L + this.chunkZ * 389711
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

