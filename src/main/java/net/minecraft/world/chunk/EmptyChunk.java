package net.minecraft.world.chunk;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.ChunkHolder;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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
    public BlockState getBlockState(int i, int j, int k) {
        return Blocks.VOID_AIR.defaultState();
    }

    @Override
    public int getBlockOpacity(int i, int j, int k) {
        return this.getMaxLight();
    }

    @Nullable
    @Override
    public C_04050123 m_42073865() {
        return null;
    }

    @Override
    public int getBlockLight(int i, int j, int k) {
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
    public boolean isEmpty() {
        return true;
    }

    @Override
    public boolean isEmpty(int i, int j) {
        return true;
    }

    @Override
    public ChunkHolder.C_75441385 m_90749287() {
        return ChunkHolder.C_75441385.BORDER;
    }
}

