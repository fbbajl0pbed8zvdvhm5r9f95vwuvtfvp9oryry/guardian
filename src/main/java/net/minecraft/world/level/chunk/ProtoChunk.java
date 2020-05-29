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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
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
    private final Map<Heightmap.Types, Heightmap> heightmaps;
    private volatile ChunkStatus status;
    private final Map<BlockPos, BlockEntity> blockEntities;
    private final Map<BlockPos, CompoundTag> blockEntityNbts;
    private final LevelChunkSection[] sections;
    private final List<CompoundTag> entities;
    private final List<BlockPos> lights;
    private final ShortList[] postProcessing;
    private final Map<StructureFeature<?>, StructureStart<?>> structureStarts;
    private final Map<StructureFeature<?>, LongSet> structuresRefences;
    private final UpgradeData upgradeData;
    private final ProtoTickList<Block> blockTicks;
    private final ProtoTickList<Fluid> liquidTicks;
    private long inhabitedTime;
    private final Map<GenerationStep.Carving, BitSet> carvingMasks;
    private volatile boolean isLightCorrect;

    public ProtoChunk(ChunkPos chunkPos, UpgradeData upgradeData) {
        this(chunkPos, upgradeData, (LevelChunkSection[])null, new ProtoTickList((block) -> {
            return block == null || block.defaultBlockState().isAir();
        }, chunkPos), new ProtoTickList((fluid) -> {
            return fluid == null || fluid == Fluids.EMPTY;
        }, chunkPos));
    }

    public ProtoChunk(ChunkPos chunkPos, UpgradeData upgradeData, @Nullable LevelChunkSection[] levelChunkSections, ProtoTickList<Block> protoTickList, ProtoTickList<Fluid> protoTickList2) {
        this.heightmaps = Maps.newEnumMap(Heightmap.Types.class);
        this.status = ChunkStatus.EMPTY;
        this.blockEntities = Maps.newHashMap();
        this.blockEntityNbts = Maps.newHashMap();
        this.sections = new LevelChunkSection[16];
        this.entities = Lists.newArrayList();
        this.lights = Lists.newArrayList();
        this.postProcessing = new ShortList[16];
        this.structureStarts = Maps.newHashMap();
        this.structuresRefences = Maps.newHashMap();
        this.carvingMasks = new Object2ObjectArrayMap();
        this.chunkPos = chunkPos;
        this.upgradeData = upgradeData;
        this.blockTicks = protoTickList;
        this.liquidTicks = protoTickList2;
        if (levelChunkSections != null) {
            if (this.sections.length == levelChunkSections.length) {
                System.arraycopy(levelChunkSections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn((String)"Could not set level chunk sections, array length is {} instead of {}", (Object)levelChunkSections.length, (Object)this.sections.length);
            }
        }

    }

    public BlockState getBlockState(BlockPos blockPos) {
        int i = blockPos.getY();
        if (Level.isOutsideBuildHeight(i)) {
            return Blocks.VOID_AIR.defaultBlockState();
        } else {
            LevelChunkSection levelChunkSection = this.getSections()[i >> 4];
            return LevelChunkSection.isEmpty(levelChunkSection) ? Blocks.AIR.defaultBlockState() : levelChunkSection.getBlockState(blockPos.getX() & 15, i & 15, blockPos.getZ() & 15);
        }
    }

    public FluidState getFluidState(BlockPos blockPos) {
        int i = blockPos.getY();
        if (Level.isOutsideBuildHeight(i)) {
            return Fluids.EMPTY.defaultFluidState();
        } else {
            LevelChunkSection levelChunkSection = this.getSections()[i >> 4];
            return LevelChunkSection.isEmpty(levelChunkSection) ? Fluids.EMPTY.defaultFluidState() : levelChunkSection.getFluidState(blockPos.getX() & 15, i & 15, blockPos.getZ() & 15);
        }
    }

    public Stream<BlockPos> getLights() {
        return this.lights.stream();
    }

    public ShortList[] getPackedLights() {
        ShortList[] shortLists = new ShortList[16];
        Iterator var2 = this.lights.iterator();

        while(var2.hasNext()) {
            BlockPos blockPos = (BlockPos)var2.next();
            ChunkAccess.getOrCreateOffsetList(shortLists, blockPos.getY() >> 4).add(packOffsetCoordinates(blockPos));
        }

        return shortLists;
    }

    public void addLight(short s, int i) {
        this.addLight(unpackOffsetCoordinates(s, i, this.chunkPos));
    }

    public void addLight(BlockPos blockPos) {
        this.lights.add(blockPos.immutable());
    }

    @Nullable
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (j >= 0 && j < 256) {
            if (this.sections[j >> 4] == LevelChunk.EMPTY_SECTION && blockState.is(Blocks.AIR)) {
                return blockState;
            } else {
                if (blockState.getLightEmission() > 0) {
                    this.lights.add(new BlockPos((i & 15) + this.getPos().getMinBlockX(), j, (k & 15) + this.getPos().getMinBlockZ()));
                }

                LevelChunkSection levelChunkSection = this.getOrCreateSection(j >> 4);
                BlockState blockState2 = levelChunkSection.setBlockState(i & 15, j & 15, k & 15, blockState);
                if (this.status.isOrAfter(ChunkStatus.FEATURES) && blockState != blockState2 && (blockState.getLightBlock(this, blockPos) != blockState2.getLightBlock(this, blockPos) || blockState.getLightEmission() != blockState2.getLightEmission() || blockState.useShapeForLightOcclusion() || blockState2.useShapeForLightOcclusion())) {
                    LevelLightEngine levelLightEngine = this.getLightEngine();
                    levelLightEngine.checkBlock(blockPos);
                }

                EnumSet<Heightmap.Types> enumSet = this.getStatus().heightmapsAfter();
                EnumSet<Heightmap.Types> enumSet2 = null;
                Iterator var11 = enumSet.iterator();

                Heightmap.Types types2;
                while(var11.hasNext()) {
                    types2 = (Heightmap.Types)var11.next();
                    Heightmap heightmap = (Heightmap)this.heightmaps.get(types2);
                    if (heightmap == null) {
                        if (enumSet2 == null) {
                            enumSet2 = EnumSet.noneOf(Heightmap.Types.class);
                        }

                        enumSet2.add(types2);
                    }
                }

                if (enumSet2 != null) {
                    Heightmap.primeHeightmaps(this, enumSet2);
                }

                var11 = enumSet.iterator();

                while(var11.hasNext()) {
                    types2 = (Heightmap.Types)var11.next();
                    ((Heightmap)this.heightmaps.get(types2)).update(i & 15, j, k & 15, blockState);
                }

                return blockState2;
            }
        } else {
            return Blocks.VOID_AIR.defaultBlockState();
        }
    }

    public LevelChunkSection getOrCreateSection(int i) {
        if (this.sections[i] == LevelChunk.EMPTY_SECTION) {
            this.sections[i] = new LevelChunkSection(i << 4);
        }

        return this.sections[i];
    }

    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        blockEntity.setPosition(blockPos);
        this.blockEntities.put(blockPos, blockEntity);
    }

    public Set<BlockPos> getBlockEntitiesPos() {
        Set<BlockPos> set = Sets.newHashSet((Iterable)this.blockEntityNbts.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return (BlockEntity)this.blockEntities.get(blockPos);
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public void addEntity(CompoundTag compoundTag) {
        this.entities.add(compoundTag);
    }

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

    public void setBiomes(ChunkBiomeContainer chunkBiomeContainer) {
        this.biomes = chunkBiomeContainer;
    }

    @Nullable
    public ChunkBiomeContainer getBiomes() {
        return this.biomes;
    }

    public void setUnsaved(boolean bl) {
        this.isDirty = bl;
    }

    public boolean isUnsaved() {
        return this.isDirty;
    }

    public ChunkStatus getStatus() {
        return this.status;
    }

    public void setStatus(ChunkStatus chunkStatus) {
        this.status = chunkStatus;
        this.setUnsaved(true);
    }

    public LevelChunkSection[] getSections() {
        return this.sections;
    }

    @Nullable
    public LevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    public Collection<Map.Entry<Heightmap.Types, Heightmap>> getHeightmaps() {
        return Collections.unmodifiableSet(this.heightmaps.entrySet());
    }

    public void setHeightmap(Heightmap.Types types, long[] ls) {
        this.getOrCreateHeightmapUnprimed(types).setRawData(ls);
    }

    public Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types types) {
        return (Heightmap)this.heightmaps.computeIfAbsent(types, (typesx) -> {
            return new Heightmap(this, typesx);
        });
    }

    public int getHeight(Heightmap.Types types, int i, int j) {
        Heightmap heightmap = (Heightmap)this.heightmaps.get(types);
        if (heightmap == null) {
            Heightmap.primeHeightmaps(this, EnumSet.of(types));
            heightmap = (Heightmap)this.heightmaps.get(types);
        }

        return heightmap.getFirstAvailable(i & 15, j & 15) - 1;
    }

    public ChunkPos getPos() {
        return this.chunkPos;
    }

    public void setLastSaveTime(long l) {
    }

    @Nullable
    public StructureStart<?> getStartForFeature(StructureFeature<?> structureFeature) {
        return (StructureStart)this.structureStarts.get(structureFeature);
    }

    public void setStartForFeature(StructureFeature<?> structureFeature, StructureStart<?> structureStart) {
        this.structureStarts.put(structureFeature, structureStart);
        this.isDirty = true;
    }

    public Map<StructureFeature<?>, StructureStart<?>> getAllStarts() {
        return Collections.unmodifiableMap(this.structureStarts);
    }

    public void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> map) {
        this.structureStarts.clear();
        this.structureStarts.putAll(map);
        this.isDirty = true;
    }

    public LongSet getReferencesForFeature(StructureFeature<?> structureFeature) {
        return (LongSet)this.structuresRefences.computeIfAbsent(structureFeature, (structureFeaturex) -> {
            return new LongOpenHashSet();
        });
    }

    public void addReferenceForFeature(StructureFeature<?> structureFeature, long l) {
        ((LongSet)this.structuresRefences.computeIfAbsent(structureFeature, (structureFeaturex) -> {
            return new LongOpenHashSet();
        })).add(l);
        this.isDirty = true;
    }

    public Map<StructureFeature<?>, LongSet> getAllReferences() {
        return Collections.unmodifiableMap(this.structuresRefences);
    }

    public void setAllReferences(Map<StructureFeature<?>, LongSet> map) {
        this.structuresRefences.clear();
        this.structuresRefences.putAll(map);
        this.isDirty = true;
    }

    public static short packOffsetCoordinates(BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        int l = i & 15;
        int m = j & 15;
        int n = k & 15;
        return (short)(l | m << 4 | n << 8);
    }

    public static BlockPos unpackOffsetCoordinates(short s, int i, ChunkPos chunkPos) {
        int j = (s & 15) + (chunkPos.x << 4);
        int k = (s >>> 4 & 15) + (i << 4);
        int l = (s >>> 8 & 15) + (chunkPos.z << 4);
        return new BlockPos(j, k, l);
    }

    public void markPosForPostprocessing(BlockPos blockPos) {
        if (!Level.isOutsideBuildHeight(blockPos)) {
            ChunkAccess.getOrCreateOffsetList(this.postProcessing, blockPos.getY() >> 4).add(packOffsetCoordinates(blockPos));
        }

    }

    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    public void addPackedPostProcess(short s, int i) {
        ChunkAccess.getOrCreateOffsetList(this.postProcessing, i).add(s);
    }

    public ProtoTickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public ProtoTickList<Fluid> getLiquidTicks() {
        return this.liquidTicks;
    }

    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }

    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setBlockEntityNbt(CompoundTag compoundTag) {
        this.blockEntityNbts.put(new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z")), compoundTag);
    }

    public Map<BlockPos, CompoundTag> getBlockEntityNbts() {
        return Collections.unmodifiableMap(this.blockEntityNbts);
    }

    public CompoundTag getBlockEntityNbt(BlockPos blockPos) {
        return (CompoundTag)this.blockEntityNbts.get(blockPos);
    }

    @Nullable
    public CompoundTag getBlockEntityNbtForSaving(BlockPos blockPos) {
        BlockEntity blockEntity = this.getBlockEntity(blockPos);
        return blockEntity != null ? blockEntity.save(new CompoundTag()) : (CompoundTag)this.blockEntityNbts.get(blockPos);
    }

    public void removeBlockEntity(BlockPos blockPos) {
        this.blockEntities.remove(blockPos);
        this.blockEntityNbts.remove(blockPos);
    }

    @Nullable
    public BitSet getCarvingMask(GenerationStep.Carving carving) {
        return (BitSet)this.carvingMasks.get(carving);
    }

    public BitSet getOrCreateCarvingMask(GenerationStep.Carving carving) {
        return (BitSet)this.carvingMasks.computeIfAbsent(carving, (carvingx) -> {
            return new BitSet(65536);
        });
    }

    public void setCarvingMask(GenerationStep.Carving carving, BitSet bitSet) {
        this.carvingMasks.put(carving, bitSet);
    }

    public void setLightEngine(LevelLightEngine levelLightEngine) {
        this.lightEngine = levelLightEngine;
    }

    public boolean isLightCorrect() {
        return this.isLightCorrect;
    }

    public void setLightCorrect(boolean bl) {
        this.isLightCorrect = bl;
        this.setUnsaved(true);
    }
}

