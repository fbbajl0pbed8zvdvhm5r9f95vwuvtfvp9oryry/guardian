package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2251;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class EmptyChunk extends Chunk {
    public EmptyChunk(World var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean isChunkEqual(int var1, int var2) {
        return var1 == this.chunkX && var2 == this.chunkZ;
    }

    @Override
    public int getHighestBlockY(int var1, int var2) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void generateHeightmap() {
    }

    @Override
    public void calculateSkyLight() {
    }

    @Override
    public Block getBlockAtPos(BlockPos var1) {
        return Blocks.AIR;
    }

    @Override
    public int getBlockOpacityAtPos(BlockPos var1) {
        return 255;
    }

    @Override
    public int getBlockData(BlockPos var1) {
        return 0;
    }

    @Override
    public int getLightAtPos(LightType var1, BlockPos var2) {
        return var1.defaultValue;
    }

    @Override
    public void setLightAtPos(LightType var1, BlockPos var2, int var3) {
    }

    @Override
    public int getLightLevel(BlockPos var1, int var2) {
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
    public boolean hasDirectSunlight(BlockPos var1) {
        return false;
    }

    @Override
    public BlockEntity method_9138(BlockPos var1, class_2251 var2) {
        return null;
    }

    @Override
    public void addBlockEntity(BlockEntity var1) {
    }

    @Override
    public void method_9136(BlockPos var1, BlockEntity var2) {
    }

    @Override
    public void method_9150(BlockPos var1) {
    }

    @Override
    public void loadToWorld() {
    }

    @Override
    public void unloadFromWorld() {
    }

    @Override
    public void setModified() {
    }

    @Override
    public void method_9141(Entity var1, Box var2, List var3, Predicate var4) {
    }

    @Override
    public void method_9140(Class var1, Box var2, List var3, Predicate var4) {
    }

    @Override
    public boolean shouldSave(boolean var1) {
        return false;
    }

    @Override
    public Random getRandom(long var1) {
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
    public boolean areSectionsEmptyBetween(int var1, int var2) {
        return true;
    }
}

