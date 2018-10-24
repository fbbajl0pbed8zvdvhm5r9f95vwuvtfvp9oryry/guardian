package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.ProtoTickList;

public class ImposterProtoChunk extends ProtoChunk {
    private final WorldChunk delegate;

    public ImposterProtoChunk(WorldChunk worldChunk) {
        super(worldChunk.getPos(), UpgradeData.EMPTY);
        this.delegate = worldChunk;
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

    @Nullable
    @Override
    public C_04050123 m_42073865() {
        return this.delegate.m_42073865();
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
    public Stream<BlockPos> getLights() {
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
    public boolean hasNoiseMask() {
        return this.delegate.hasNoiseMask();
    }

    @Override
    public BitSet getNoiseMask() {
        return this.delegate.getNoiseMask();
    }

    @Override
    public void removeNoiseMask() {
        this.delegate.removeNoiseMask();
    }

    @Override
    public BitSet getCarvingMask(GenerationStep.Carving carving) {
        return this.delegate.getCarvingMask(carving);
    }

    public WorldChunk m_89760510() {
        return this.delegate;
    }

    @Override
    public boolean updatesHeightMaps() {
        return this.delegate.updatesHeightMaps();
    }

    @Override
    public void setUpdateHeightMaps(boolean bl) {
        this.delegate.setUpdateHeightMaps(bl);
    }
}

