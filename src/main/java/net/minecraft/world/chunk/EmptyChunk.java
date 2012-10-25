package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.predicate.EntityPredicate;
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
    public int getBlock(int var1, int var2, int var3) {
        return 0;
    }

    @Override
    public int getBlockOpacity(int var1, int var2, int var3) {
        return 255;
    }

    @Override
    public boolean method_3881(int var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public boolean method_3880(int var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public int getBlockData(int var1, int var2, int var3) {
        return 0;
    }

    @Override
    public boolean method_3900(int var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public int method_3890(LightType var1, int var2, int var3, int var4) {
        return 0;
    }

    @Override
    public void method_3891(LightType var1, int var2, int var3, int var4, int var5) {
    }

    @Override
    public int method_3905(int var1, int var2, int var3, int var4) {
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
    public boolean isAboveHighestBlock(int var1, int var2, int var3) {
        return false;
    }

    @Override
    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        return null;
    }

    @Override
    public void addBlockEntity(BlockEntity var1) {
    }

    @Override
    public void addBlockEntity(int var1, int var2, int var3, BlockEntity var4) {
    }

    @Override
    public void removeBlockEntity(int var1, int var2, int var3) {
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
    public void method_3889(Entity var1, Box var2, List var3) {
    }

    @Override
    public void getEntitiesInBox(Class var1, Box var2, List var3, EntityPredicate var4) {
    }

    @Override
    public boolean shouldSave(boolean var1) {
        return false;
    }

    @Override
    public Random getRandom(long var1) {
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
    public boolean areSectionsEmptyBetween(int var1, int var2) {
        return true;
    }
}

