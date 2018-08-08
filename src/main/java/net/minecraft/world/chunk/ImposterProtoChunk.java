package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.ProtoTickList;

public class ImposterProtoChunk extends ProtoChunk {
    private final ChunkAccess delegate;

    public ImposterProtoChunk(ChunkAccess chunkAccess) {
        super(chunkAccess.getPos(), UpgradeData.EMPTY);
        this.delegate = chunkAccess;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.delegate.getBlockEntity(blockPos);
    }

    @Nullable
    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.delegate.getBlockState(blockPos);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.delegate.getFluidState(blockPos);
    }

    @Override
    public int getMaxLight() {
        return this.delegate.getMaxLight();
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        return null;
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
    }

    @Override
    public void addEntity(Entity entity) {
    }

    @Override
    public void setStatus(ChunkStatus chunkStatus) {
    }

    @Override
    public WorldChunkSection[] getSections() {
        return this.delegate.getSections();
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos, boolean bl) {
        return this.delegate.getLight(lightType, blockPos, bl);
    }

    @Override
    public int getLight(BlockPos blockPos, int i, boolean bl) {
        return this.delegate.getLight(blockPos, i, bl);
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return this.delegate.hasSkyAccess(blockPos);
    }

    @Override
    public void setHeightMap(HeightMap.Type type, long[] ls) {
    }

    private HeightMap.Type getHeightMap(HeightMap.Type type) {
        if (type == HeightMap.Type.WORLD_SURFACE_WORLDGEN) {
            return HeightMap.Type.WORLD_SURFACE;
        } else {
            return type == HeightMap.Type.OCEAN_FLOOR_WORLDGEN ? HeightMap.Type.OCEAN_FLOOR : type;
        }
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        return this.delegate.getHeight(this.getHeightMap(type), i, j);
    }

    @Override
    public ChunkPos getPos() {
        return this.delegate.getPos();
    }

    @Override
    public void setLastSaveTime(long l) {
    }

    @Nullable
    @Override
    public StructureStart getStructureStart(String string) {
        return this.delegate.getStructureStart(string);
    }

    @Override
    public void setStructureStart(String string, StructureStart structureStart) {
    }

    @Override
    public Map<String, StructureStart> getStructureStarts() {
        return this.delegate.getStructureStarts();
    }

    @Override
    public void setStructures(Map<String, StructureStart> map) {
    }

    @Nullable
    @Override
    public LongSet getStructureReferences(String string) {
        return this.delegate.getStructureReferences(string);
    }

    @Override
    public void addStructureReference(String string, long l) {
    }

    @Override
    public Map<String, LongSet> getStructureReferences() {
        return this.delegate.getStructureReferences();
    }

    @Override
    public void setStructureReferences(Map<String, LongSet> map) {
    }

    @Override
    public Biome[] getBiomes() {
        return this.delegate.getBiomes();
    }

    @Override
    public void setDirty(boolean bl) {
    }

    @Override
    public boolean isDirty() {
        return false;
    }

    @Override
    public ChunkStatus getStatus() {
        return this.delegate.getStatus();
    }

    @Override
    public void removeBlockEntity(BlockPos blockPos) {
    }

    @Override
    public void setLight(LightType lightType, boolean bl, BlockPos blockPos, int i) {
        this.delegate.setLight(lightType, bl, blockPos, i);
    }

    @Override
    public void markForPostProcessing(BlockPos blockPos) {
    }

    @Override
    public void loadBlockEntity(NbtCompound nbtCompound) {
    }

    @Nullable
    @Override
    public NbtCompound getPendingBlockEntity(BlockPos blockPos) {
        return this.delegate.getPendingBlockEntity(blockPos);
    }

    @Override
    public void setBiomes(Biome[] biomes) {
    }

    @Override
    public void addHeightMaps(HeightMap.Type... types) {
    }

    @Override
    public List<BlockPos> getLights() {
        return this.delegate.getLights();
    }

    @Override
    public ProtoTickList<Block> getBlockTicks() {
        return new ProtoTickList<>(block -> block.defaultState().isAir(), Registry.BLOCK::getKey, Registry.BLOCK::getOrDefault, this.getPos());
    }

    @Override
    public ProtoTickList<Fluid> getFluidTicks() {
        return new ProtoTickList<>(fluid -> fluid == Fluids.EMPTY, Registry.FLUID::getKey, Registry.FLUID::getOrDefault, this.getPos());
    }

    @Override
    public BitSet getCarvingMask(GenerationStep.Carving carving) {
        return this.delegate.getCarvingMask(carving);
    }

    @Override
    public void setUpdateHeightMaps(boolean bl) {
    }
}

