package net.minecraft.world.chunk;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

@Environment(EnvType.CLIENT)
public class EmptyChunk extends WorldChunk {
    private static final Biome[] BIOMES = Utils.make(new Biome[256], biomes -> Arrays.fill(biomes, Biomes.PLAINS));

    public EmptyChunk(World world, int i, int j) {
        super(world, i, j, BIOMES);
    }

    @Override
    public boolean isAt(int i, int j) {
        return i == this.chunkX && j == this.chunkZ;
    }

    @Override
    public int getHeight(int i, int j) {
        return 0;
    }

    @Override
    public void populateHeightMapOnly() {
    }

    @Override
    public void populateHeightMap() {
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return Blocks.VOID_AIR.defaultState();
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos, boolean bl) {
        return lightType.defaultValue;
    }

    @Override
    public void setLight(LightType lightType, boolean bl, BlockPos blockPos, int i) {
    }

    @Override
    public int getLight(BlockPos blockPos, int i, boolean bl) {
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

    @Nullable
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
    public void getEntities(@Nullable Entity entity, Box box, List<Entity> list, Predicate<? super Entity> predicate) {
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

