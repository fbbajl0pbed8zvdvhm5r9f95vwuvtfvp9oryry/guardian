package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class EmptyChunk extends WorldChunk {
    public EmptyChunk(World world, int i, int j) {
        super(world, i, j);
    }

    @Override
    public boolean isAt(int i, int j) {
        return i == this.chunkX && j == this.chunkZ;
    }

    @Override
    public int getHeight(int i, int j) {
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
    public Block getBlock(BlockPos blockPos) {
        return Blocks.AIR;
    }

    @Override
    public int getOpacity(BlockPos blockPos) {
        return 255;
    }

    @Override
    public int getBlockMetadata(BlockPos blockPos) {
        return 0;
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return lightType.defaultValue;
    }

    @Override
    public void setLight(LightType lightType, BlockPos blockPos, int i) {
    }

    @Override
    public int getLight(BlockPos blockPos, int i) {
        return 0;
    }

    @Override
    public void addEntity(Entity entity) {
    }

    @Override
    public void removeEntity(Entity entity) {
    }

    @Override
    public void removeEntity(Entity entity, int i) {
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return false;
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        return null;
    }

    @Override
    public void addBlockEntity(BlockEntity blockEntity) {
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
    }

    @Override
    public void removeBlockEntity(BlockPos blockPos) {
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
    public void getEntities(Entity entity, Box box, List<Entity> list, Predicate<? super Entity> predicate) {
    }

    @Override
    public <T extends Entity> void getEntitiesOfType(Class<? extends T> class_, Box box, List<T> list, Predicate<? super T> predicate) {
    }

    @Override
    public boolean shouldSave(boolean bl) {
        return false;
    }

    @Override
    public Random getRandomForSlime(long l) {
        return new Random(
            this.getWorld().getSeed()
                    + this.chunkX * this.chunkX * 4987142
                    + this.chunkX * 5947611
                    + this.chunkZ * this.chunkZ * 4392871L
                    + this.chunkZ * 389711
                ^ l
        );
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public boolean isEmpty(int i, int j) {
        return true;
    }
}

