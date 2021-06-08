package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProtoChunk implements ChunkAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkPos chunkPos;
    private volatile boolean isDirty;
    @Nullable
    private ChunkBiomeContainer biomes;
    @Nullable
    private volatile LevelLightEngine lightEngine;
    private final Map<Heightmap.Types, Heightmap> heightmaps = Maps.newEnumMap(Heightmap.Types.class);
    private volatile ChunkStatus status = ChunkStatus.EMPTY;
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final Map<BlockPos, CompoundTag> blockEntityNbts = Maps.newHashMap();
    private final LevelChunkSection[] sections;
    private final List<CompoundTag> entities = Lists.newArrayList();
    private final List<BlockPos> lights = Lists.newArrayList();
    private final ShortList[] postProcessing;
    private final Map<StructureFeature<?>, StructureStart<?>> structureStarts = Maps.newHashMap();
    private final Map<StructureFeature<?>, LongSet> structuresRefences = Maps.newHashMap();
    private final UpgradeData upgradeData;
    private final ProtoTickList<Block> blockTicks;
    private final ProtoTickList<Fluid> liquidTicks;
    private final LevelHeightAccessor levelHeightAccessor;
    private long inhabitedTime;
    private final Map<GenerationStep.Carving, BitSet> carvingMasks = new Object2ObjectArrayMap<>();
    private volatile boolean isLightCorrect;

    public ProtoChunk(ChunkPos pos, UpgradeData data, LevelHeightAccessor levelHeightAccessor) {
        this(
            pos,
            data,
            null,
            new ProtoTickList<>(block -> block == null || block.defaultBlockState().isAir(), pos, levelHeightAccessor),
            new ProtoTickList<>(fluid -> fluid == null || fluid == Fluids.EMPTY, pos, levelHeightAccessor),
            levelHeightAccessor
        );
    }

    public ProtoChunk(
        ChunkPos pos,
        UpgradeData data,
        @Nullable LevelChunkSection[] sections,
        ProtoTickList<Block> blockTicks,
        ProtoTickList<Fluid> liquidTicks,
        LevelHeightAccessor levelHeightAccessor
    ) {
        this.chunkPos = pos;
        this.upgradeData = data;
        this.blockTicks = blockTicks;
        this.liquidTicks = liquidTicks;
        this.levelHeightAccessor = levelHeightAccessor;
        this.sections = new LevelChunkSection[levelHeightAccessor.getSectionsCount()];
        if (sections != null) {
            if (this.sections.length == sections.length) {
                System.arraycopy(sections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", sections.length, this.sections.length);
            }
        }

        this.postProcessing = new ShortList[levelHeightAccessor.getSectionsCount()];
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int i = pos.getY();
        if (this.isOutsideBuildHeight(i)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }

        LevelChunkSection levelChunkSection = this.getSections()[this.getSectionIndex(i)];
        return LevelChunkSection.isEmpty(levelChunkSection)
            ? Blocks.AIR.defaultBlockState()
            : levelChunkSection.getBlockState(pos.getX() & 15, i & 15, pos.getZ() & 15);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        int i = pos.getY();
        if (this.isOutsideBuildHeight(i)) {
            return Fluids.EMPTY.defaultFluidState();
        }

        LevelChunkSection levelChunkSection = this.getSections()[this.getSectionIndex(i)];
        return LevelChunkSection.isEmpty(levelChunkSection)
            ? Fluids.EMPTY.defaultFluidState()
            : levelChunkSection.getFluidState(pos.getX() & 15, i & 15, pos.getZ() & 15);
    }

    @Override
    public Stream<BlockPos> getLights() {
        return this.lights.stream();
    }

    public ShortList[] getPackedLights() {
        ShortList[] shortLists = new ShortList[this.getSectionsCount()];

        for (BlockPos blockPos : this.lights) {
            ChunkAccess.getOrCreateOffsetList(shortLists, this.getSectionIndex(blockPos.getY())).add(packOffsetCoordinates(blockPos));
        }

        return shortLists;
    }

    public void addLight(short packedPosition, int lightValue) {
        this.addLight(unpackOffsetCoordinates(packedPosition, this.getSectionYFromSectionIndex(lightValue), this.chunkPos));
    }

    public void addLight(BlockPos lightPos) {
        this.lights.add(lightPos.immutable());
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos pos, BlockState state, boolean isMoving) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        if (j >= this.getMinBuildHeight() && j < this.getMaxBuildHeight()) {
            int l = this.getSectionIndex(j);
            if (this.sections[l] == LevelChunk.EMPTY_SECTION && state.is(Blocks.AIR)) {
                return state;
            }

            if (state.getLightEmission() > 0) {
                this.lights.add(new BlockPos((i & 15) + this.getPos().getMinBlockX(), j, (k & 15) + this.getPos().getMinBlockZ()));
            }

            LevelChunkSection levelChunkSection = this.getOrCreateSection(l);
            BlockState blockState = levelChunkSection.setBlockState(i & 15, j & 15, k & 15, state);
            if (this.status.isOrAfter(ChunkStatus.FEATURES)
                && state != blockState
                && (
                    state.getLightBlock(this, pos) != blockState.getLightBlock(this, pos)
                        || state.getLightEmission() != blockState.getLightEmission()
                        || state.useShapeForLightOcclusion()
                        || blockState.useShapeForLightOcclusion()
                )) {
                this.lightEngine.checkBlock(pos);
            }

            EnumSet<Heightmap.Types> enumSet = this.getStatus().heightmapsAfter();
            EnumSet<Heightmap.Types> enumSet2 = null;

            for (Heightmap.Types types : enumSet) {
                Heightmap heightmap = this.heightmaps.get(types);
                if (heightmap == null) {
                    if (enumSet2 == null) {
                        enumSet2 = EnumSet.noneOf(Heightmap.Types.class);
                    }

                    enumSet2.add(types);
                }
            }

            if (enumSet2 != null) {
                Heightmap.primeHeightmaps(this, enumSet2);
            }

            for (Heightmap.Types types2 : enumSet) {
                this.heightmaps.get(types2).update(i & 15, j, k & 15, state);
            }

            return blockState;
        } else {
            return Blocks.VOID_AIR.defaultBlockState();
        }
    }

    @Override
    public void setBlockEntity(BlockEntity blockEntity) {
        this.blockEntities.put(blockEntity.getBlockPos(), blockEntity);
    }

    @Override
    public Set<BlockPos> getBlockEntitiesPos() {
        Set<BlockPos> set = Sets.newHashSet(this.blockEntityNbts.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return this.blockEntities.get(pos);
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public void addEntity(CompoundTag entityCompound) {
        this.entities.add(entityCompound);
    }

    /**
     * Adds an entity to the chunk.
     */
    @Override
    public void addEntity(Entity entity) {
        if (!entity.isPassenger()) {
            CompoundTag compoundTag = new CompoundTag();
            entity.save(compoundTag);
            this.addEntity(compoundTag);
        }
    }

    public List<CompoundTag> getEntities() {
        return this.entities;
    }

    public void setBiomes(ChunkBiomeContainer biomes) {
        this.biomes = biomes;
    }

    @Nullable
    @Override
    public ChunkBiomeContainer getBiomes() {
        return this.biomes;
    }

    @Override
    public void setUnsaved(boolean modified) {
        this.isDirty = modified;
    }

    @Override
    public boolean isUnsaved() {
        return this.isDirty;
    }

    @Override
    public ChunkStatus getStatus() {
        return this.status;
    }

    public void setStatus(ChunkStatus status) {
        this.status = status;
        this.setUnsaved(true);
    }

    @Override
    public LevelChunkSection[] getSections() {
        return this.sections;
    }

    @Override
    public Collection<Entry<Heightmap.Types, Heightmap>> getHeightmaps() {
        return Collections.unmodifiableSet(this.heightmaps.entrySet());
    }

    @Override
    public Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types type) {
        return this.heightmaps.computeIfAbsent(type, types -> new Heightmap(this, types));
    }

    @Override
    public int getHeight(Heightmap.Types heightmapType, int x, int z) {
        Heightmap heightmap = this.heightmaps.get(heightmapType);
        if (heightmap == null) {
            Heightmap.primeHeightmaps(this, EnumSet.of(heightmapType));
            heightmap = this.heightmaps.get(heightmapType);
        }

        return heightmap.getFirstAvailable(x & 15, z & 15) - 1;
    }

    @Override
    public BlockPos getHeighestPosition(Heightmap.Types types) {
        int i = this.getMinBuildHeight();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int j = this.chunkPos.getMinBlockX(); j <= this.chunkPos.getMaxBlockX(); j++) {
            for (int k = this.chunkPos.getMinBlockZ(); k <= this.chunkPos.getMaxBlockZ(); k++) {
                int l = this.getHeight(types, j & 15, k & 15);
                if (l > i) {
                    i = l;
                    mutableBlockPos.set(j, i, k);
                }
            }
        }

        return mutableBlockPos.immutable();
    }

    /**
     * Gets a {@link ChunkPos} representing the x and z coordinates of this chunk.
     */
    @Override
    public ChunkPos getPos() {
        return this.chunkPos;
    }

    @Nullable
    @Override
    public StructureStart<?> getStartForFeature(StructureFeature<?> structure) {
        return this.structureStarts.get(structure);
    }

    @Override
    public void setStartForFeature(StructureFeature<?> structure, StructureStart<?> start) {
        this.structureStarts.put(structure, start);
        this.isDirty = true;
    }

    @Override
    public Map<StructureFeature<?>, StructureStart<?>> getAllStarts() {
        return Collections.unmodifiableMap(this.structureStarts);
    }

    @Override
    public void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> structureStarts) {
        this.structureStarts.clear();
        this.structureStarts.putAll(structureStarts);
        this.isDirty = true;
    }

    @Override
    public LongSet getReferencesForFeature(StructureFeature<?> structure) {
        return this.structuresRefences.computeIfAbsent(structure, structureFeature -> new LongOpenHashSet());
    }

    @Override
    public void addReferenceForFeature(StructureFeature<?> structure, long chunkValue) {
        this.structuresRefences.computeIfAbsent(structure, structureFeature -> new LongOpenHashSet()).add(chunkValue);
        this.isDirty = true;
    }

    @Override
    public Map<StructureFeature<?>, LongSet> getAllReferences() {
        return Collections.unmodifiableMap(this.structuresRefences);
    }

    @Override
    public void setAllReferences(Map<StructureFeature<?>, LongSet> structureReferences) {
        this.structuresRefences.clear();
        this.structuresRefences.putAll(structureReferences);
        this.isDirty = true;
    }

    public static short packOffsetCoordinates(BlockPos pos) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        int l = i & 15;
        int m = j & 15;
        int n = k & 15;
        return (short)(l | m << 4 | n << 8);
    }

    public static BlockPos unpackOffsetCoordinates(short packedPos, int yOffset, ChunkPos chunkPos) {
        int i = SectionPos.sectionToBlockCoord(chunkPos.x, packedPos & 15);
        int j = SectionPos.sectionToBlockCoord(yOffset, packedPos >>> 4 & 15);
        int k = SectionPos.sectionToBlockCoord(chunkPos.z, packedPos >>> 8 & 15);
        return new BlockPos(i, j, k);
    }

    @Override
    public void markPosForPostprocessing(BlockPos pos) {
        if (!this.isOutsideBuildHeight(pos)) {
            ChunkAccess.getOrCreateOffsetList(this.postProcessing, this.getSectionIndex(pos.getY())).add(packOffsetCoordinates(pos));
        }
    }

    @Override
    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    @Override
    public void addPackedPostProcess(short packedPosition, int index) {
        ChunkAccess.getOrCreateOffsetList(this.postProcessing, index).add(packedPosition);
    }

    public ProtoTickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public ProtoTickList<Fluid> getLiquidTicks() {
        return this.liquidTicks;
    }

    @Override
    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }

    @Override
    public void setInhabitedTime(long newInhabitedTime) {
        this.inhabitedTime = newInhabitedTime;
    }

    @Override
    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    @Override
    public void setBlockEntityNbt(CompoundTag nbt) {
        this.blockEntityNbts.put(new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z")), nbt);
    }

    public Map<BlockPos, CompoundTag> getBlockEntityNbts() {
        return Collections.unmodifiableMap(this.blockEntityNbts);
    }

    @Override
    public CompoundTag getBlockEntityNbt(BlockPos pos) {
        return this.blockEntityNbts.get(pos);
    }

    @Nullable
    @Override
    public CompoundTag getBlockEntityNbtForSaving(BlockPos pos) {
        BlockEntity blockEntity = this.getBlockEntity(pos);
        return blockEntity != null ? blockEntity.save(new CompoundTag()) : this.blockEntityNbts.get(pos);
    }

    @Override
    public void removeBlockEntity(BlockPos pos) {
        this.blockEntities.remove(pos);
        this.blockEntityNbts.remove(pos);
    }

    @Nullable
    public BitSet getCarvingMask(GenerationStep.Carving type) {
        return this.carvingMasks.get(type);
    }

    public BitSet getOrCreateCarvingMask(GenerationStep.Carving type) {
        return this.carvingMasks.computeIfAbsent(type, carving -> new BitSet(65536));
    }

    public void setCarvingMask(GenerationStep.Carving type, BitSet mask) {
        this.carvingMasks.put(type, mask);
    }

    public void setLightEngine(LevelLightEngine lightManager) {
        this.lightEngine = lightManager;
    }

    @Override
    public boolean isLightCorrect() {
        return this.isLightCorrect;
    }

    @Override
    public void setLightCorrect(boolean lightCorrect) {
        this.isLightCorrect = lightCorrect;
        this.setUnsaved(true);
    }

    @Override
    public int getMinBuildHeight() {
        return this.levelHeightAccessor.getMinBuildHeight();
    }

    @Override
    public int getHeight() {
        return this.levelHeightAccessor.getHeight();
    }
}

