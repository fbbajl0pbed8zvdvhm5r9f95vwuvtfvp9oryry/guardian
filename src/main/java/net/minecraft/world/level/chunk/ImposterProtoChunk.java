package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class ImposterProtoChunk extends ProtoChunk {
    private final LevelChunk wrapped;

    public ImposterProtoChunk(LevelChunk levelChunk) {
        super(levelChunk.getPos(), UpgradeData.EMPTY);
        this.wrapped = levelChunk;
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.wrapped.getBlockEntity(blockPos);
    }

    @Nullable
    public BlockState getBlockState(BlockPos blockPos) {
        return this.wrapped.getBlockState(blockPos);
    }

    public FluidState getFluidState(BlockPos blockPos) {
        return this.wrapped.getFluidState(blockPos);
    }

    public int getMaxLightLevel() {
        return this.wrapped.getMaxLightLevel();
    }

    @Nullable
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        return null;
    }

    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
    }

    public void addEntity(Entity entity) {
    }

    public void setStatus(ChunkStatus chunkStatus) {
    }

    public LevelChunkSection[] getSections() {
        return this.wrapped.getSections();
    }

    @Nullable
    public LevelLightEngine getLightEngine() {
        return this.wrapped.getLightEngine();
    }

    public void setHeightmap(Heightmap.Types types, long[] ls) {
    }

    private Heightmap.Types fixType(Heightmap.Types types) {
        if (types == Heightmap.Types.WORLD_SURFACE_WG) {
            return Heightmap.Types.WORLD_SURFACE;
        } else {
            return types == Heightmap.Types.OCEAN_FLOOR_WG ? Heightmap.Types.OCEAN_FLOOR : types;
        }
    }

    public int getHeight(Heightmap.Types types, int i, int j) {
        return this.wrapped.getHeight(this.fixType(types), i, j);
    }

    public ChunkPos getPos() {
        return this.wrapped.getPos();
    }

    public void setLastSaveTime(long l) {
    }

    @Nullable
    public StructureStart<?> getStartForFeature(StructureFeature<?> structureFeature) {
        return this.wrapped.getStartForFeature(structureFeature);
    }

    public void setStartForFeature(StructureFeature<?> structureFeature, StructureStart<?> structureStart) {
    }

    public Map<StructureFeature<?>, StructureStart<?>> getAllStarts() {
        return this.wrapped.getAllStarts();
    }

    public void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> map) {
    }

    public LongSet getReferencesForFeature(StructureFeature<?> structureFeature) {
        return this.wrapped.getReferencesForFeature(structureFeature);
    }

    public void addReferenceForFeature(StructureFeature<?> structureFeature, long l) {
    }

    public Map<StructureFeature<?>, LongSet> getAllReferences() {
        return this.wrapped.getAllReferences();
    }

    public void setAllReferences(Map<StructureFeature<?>, LongSet> map) {
    }

    public ChunkBiomeContainer getBiomes() {
        return this.wrapped.getBiomes();
    }

    public void setUnsaved(boolean bl) {
    }

    public boolean isUnsaved() {
        return false;
    }

    public ChunkStatus getStatus() {
        return this.wrapped.getStatus();
    }

    public void removeBlockEntity(BlockPos blockPos) {
    }

    public void markPosForPostprocessing(BlockPos blockPos) {
    }

    public void setBlockEntityNbt(CompoundTag compoundTag) {
    }

    @Nullable
    public CompoundTag getBlockEntityNbt(BlockPos blockPos) {
        return this.wrapped.getBlockEntityNbt(blockPos);
    }

    @Nullable
    public CompoundTag getBlockEntityNbtForSaving(BlockPos blockPos) {
        return this.wrapped.getBlockEntityNbtForSaving(blockPos);
    }

    public void setBiomes(ChunkBiomeContainer chunkBiomeContainer) {
    }

    public Stream<BlockPos> getLights() {
        return this.wrapped.getLights();
    }

    public ProtoTickList<Block> getBlockTicks() {
        return new ProtoTickList((block) -> {
            return block.defaultBlockState().isAir();
        }, this.getPos());
    }

    public ProtoTickList<Fluid> getLiquidTicks() {
        return new ProtoTickList((fluid) -> {
            return fluid == Fluids.EMPTY;
        }, this.getPos());
    }

    public BitSet getCarvingMask(GenerationStep.Carving carving) {
        throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
    }

    public BitSet getOrCreateCarvingMask(GenerationStep.Carving carving) {
        throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
    }

    public LevelChunk getWrapped() {
        return this.wrapped;
    }

    public boolean isLightCorrect() {
        return this.wrapped.isLightCorrect();
    }

    public void setLightCorrect(boolean bl) {
        this.wrapped.setLightCorrect(bl);
    }
}

