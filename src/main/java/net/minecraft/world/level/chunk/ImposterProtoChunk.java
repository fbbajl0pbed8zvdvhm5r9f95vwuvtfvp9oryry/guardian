package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.TickContainerAccess;

public class ImposterProtoChunk extends ProtoChunk {
    private final LevelChunk wrapped;
    private final boolean allowWrites;

    public ImposterProtoChunk(LevelChunk levelChunk, boolean bl) {
        super(levelChunk.getPos(), UpgradeData.EMPTY, levelChunk.levelHeightAccessor, levelChunk.getLevel().registryAccess().registryOrThrow(Registries.BIOME), levelChunk.getBlendingData());
        this.wrapped = levelChunk;
        this.allowWrites = bl;
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.wrapped.getBlockEntity(blockPos);
    }

    public BlockState getBlockState(BlockPos blockPos) {
        return this.wrapped.getBlockState(blockPos);
    }

    public FluidState getFluidState(BlockPos blockPos) {
        return this.wrapped.getFluidState(blockPos);
    }

    public int getMaxLightLevel() {
        return this.wrapped.getMaxLightLevel();
    }

    public LevelChunkSection getSection(int i) {
        return this.allowWrites ? this.wrapped.getSection(i) : super.getSection(i);
    }

    @Nullable
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        return this.allowWrites ? this.wrapped.setBlockState(blockPos, blockState, bl) : null;
    }

    public void setBlockEntity(BlockEntity blockEntity) {
        if (this.allowWrites) {
            this.wrapped.setBlockEntity(blockEntity);
        }

    }

    public void addEntity(Entity entity) {
        if (this.allowWrites) {
            this.wrapped.addEntity(entity);
        }

    }

    public void setStatus(ChunkStatus chunkStatus) {
        if (this.allowWrites) {
            super.setStatus(chunkStatus);
        }

    }

    public LevelChunkSection[] getSections() {
        return this.wrapped.getSections();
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

    public Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types types) {
        return this.wrapped.getOrCreateHeightmapUnprimed(types);
    }

    public int getHeight(Heightmap.Types types, int i, int j) {
        return this.wrapped.getHeight(this.fixType(types), i, j);
    }

    public Holder<Biome> getNoiseBiome(int i, int j, int k) {
        return this.wrapped.getNoiseBiome(i, j, k);
    }

    public ChunkPos getPos() {
        return this.wrapped.getPos();
    }

    @Nullable
    public StructureStart getStartForStructure(Structure structure) {
        return this.wrapped.getStartForStructure(structure);
    }

    public void setStartForStructure(Structure structure, StructureStart structureStart) {
    }

    public Map<Structure, StructureStart> getAllStarts() {
        return this.wrapped.getAllStarts();
    }

    public void setAllStarts(Map<Structure, StructureStart> map) {
    }

    public LongSet getReferencesForStructure(Structure structure) {
        return this.wrapped.getReferencesForStructure(structure);
    }

    public void addReferenceForStructure(Structure structure, long l) {
    }

    public Map<Structure, LongSet> getAllReferences() {
        return this.wrapped.getAllReferences();
    }

    public void setAllReferences(Map<Structure, LongSet> map) {
    }

    public void setUnsaved(boolean bl) {
        this.wrapped.setUnsaved(bl);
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

    public void findBlocks(Predicate<BlockState> predicate, BiConsumer<BlockPos, BlockState> biConsumer) {
        this.wrapped.findBlocks(predicate, biConsumer);
    }

    public TickContainerAccess<Block> getBlockTicks() {
        return this.allowWrites ? this.wrapped.getBlockTicks() : BlackholeTickAccess.emptyContainer();
    }

    public TickContainerAccess<Fluid> getFluidTicks() {
        return this.allowWrites ? this.wrapped.getFluidTicks() : BlackholeTickAccess.emptyContainer();
    }

    public ChunkAccess.TicksToSave getTicksForSerialization() {
        return this.wrapped.getTicksForSerialization();
    }

    @Nullable
    public BlendingData getBlendingData() {
        return this.wrapped.getBlendingData();
    }

    public void setBlendingData(BlendingData blendingData) {
        this.wrapped.setBlendingData(blendingData);
    }

    public CarvingMask getCarvingMask(GenerationStep.Carving carving) {
        if (this.allowWrites) {
            return super.getCarvingMask(carving);
        } else {
            throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
        }
    }

    public CarvingMask getOrCreateCarvingMask(GenerationStep.Carving carving) {
        if (this.allowWrites) {
            return super.getOrCreateCarvingMask(carving);
        } else {
            throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
        }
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

    public void fillBiomesFromNoise(BiomeResolver biomeResolver, Climate.Sampler sampler) {
        if (this.allowWrites) {
            this.wrapped.fillBiomesFromNoise(biomeResolver, sampler);
        }

    }

    public void initializeLightSources() {
        this.wrapped.initializeLightSources();
    }

    public ChunkSkyLightSources getSkyLightSources() {
        return this.wrapped.getSkyLightSources();
    }
}

