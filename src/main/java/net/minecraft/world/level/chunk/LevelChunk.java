package net.minecraft.world.level.chunk;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.EmptyTickList;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LevelChunk implements ChunkAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    public static final LevelChunkSection EMPTY_SECTION = null;
    private final LevelChunkSection[] sections = new LevelChunkSection[16];
    private ChunkBiomeContainer biomes;
    private final Map<BlockPos, CompoundTag> pendingBlockEntities = Maps.newHashMap();
    private boolean loaded;
    private final Level level;
    private final Map<Heightmap.Types, Heightmap> heightmaps = Maps.newEnumMap(Heightmap.Types.class);
    private final UpgradeData upgradeData;
    /**
     * A Map of ChunkPositions to TileEntities in this chunk
     */
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final ClassInstanceMultiMap<Entity>[] entitySections;
    private final Map<StructureFeature<?>, StructureStart<?>> structureStarts = Maps.newHashMap();
    private final Map<StructureFeature<?>, LongSet> structuresRefences = Maps.newHashMap();
    private final ShortList[] postProcessing = new ShortList[16];
    private TickList<Block> blockTicks;
    private TickList<Fluid> liquidTicks;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private volatile boolean unsaved;
    /**
     * the cumulative number of ticks players have been in this chunk
     */
    private long inhabitedTime;
    @Nullable
    private Supplier<ChunkHolder.FullChunkStatus> fullStatus;
    @Nullable
    private Consumer<LevelChunk> postLoad;
    private final ChunkPos chunkPos;
    private volatile boolean isLightCorrect;

    public LevelChunk(Level level, ChunkPos pos, ChunkBiomeContainer biomes) {
        this(level, pos, biomes, UpgradeData.EMPTY, EmptyTickList.empty(), EmptyTickList.empty(), 0L, null, null);
    }

    public LevelChunk(
        Level level,
        ChunkPos pos,
        ChunkBiomeContainer biomes,
        UpgradeData data,
        TickList<Block> blockTicks,
        TickList<Fluid> liquidTicks,
        long inhabitedTime,
        @Nullable LevelChunkSection[] sections,
        @Nullable Consumer<LevelChunk> postLoad
    ) {
        this.entitySections = new ClassInstanceMultiMap[16];
        this.level = level;
        this.chunkPos = pos;
        this.upgradeData = data;

        for (Heightmap.Types types : Heightmap.Types.values()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(types)) {
                this.heightmaps.put(types, new Heightmap(this, types));
            }
        }

        for (int i = 0; i < this.entitySections.length; i++) {
            this.entitySections[i] = new ClassInstanceMultiMap<>(Entity.class);
        }

        this.biomes = biomes;
        this.blockTicks = blockTicks;
        this.liquidTicks = liquidTicks;
        this.inhabitedTime = inhabitedTime;
        this.postLoad = postLoad;
        if (sections != null) {
            if (this.sections.length == sections.length) {
                System.arraycopy(sections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", sections.length, this.sections.length);
            }
        }
    }

    public LevelChunk(Level level, ProtoChunk protoChunk) {
        this(
            level,
            protoChunk.getPos(),
            protoChunk.getBiomes(),
            protoChunk.getUpgradeData(),
            protoChunk.getBlockTicks(),
            protoChunk.getLiquidTicks(),
            protoChunk.getInhabitedTime(),
            protoChunk.getSections(),
            null
        );

        for (CompoundTag compoundTag : protoChunk.getEntities()) {
            EntityType.loadEntityRecursive(compoundTag, level, entity -> {
                this.addEntity(entity);
                return entity;
            });
        }

        for (BlockEntity blockEntity : protoChunk.getBlockEntities().values()) {
            this.addBlockEntity(blockEntity);
        }

        this.pendingBlockEntities.putAll(protoChunk.getBlockEntityNbts());

        for (int i = 0; i < protoChunk.getPostProcessing().length; i++) {
            this.postProcessing[i] = protoChunk.getPostProcessing()[i];
        }

        this.setAllStarts(protoChunk.getAllStarts());
        this.setAllReferences(protoChunk.getAllReferences());

        for (Entry<Heightmap.Types, Heightmap> entry : protoChunk.getHeightmaps()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(entry.getKey())) {
                this.getOrCreateHeightmapUnprimed(entry.getKey()).setRawData(entry.getValue().getRawData());
            }
        }

        this.setLightCorrect(protoChunk.isLightCorrect());
        this.unsaved = true;
    }

    @Override
    public Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types type) {
        return this.heightmaps.computeIfAbsent(type, types -> new Heightmap(this, types));
    }

    @Override
    public Set<BlockPos> getBlockEntitiesPos() {
        Set<BlockPos> set = Sets.newHashSet(this.pendingBlockEntities.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    @Override
    public LevelChunkSection[] getSections() {
        return this.sections;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        if (this.level.isDebug()) {
            BlockState blockState = null;
            if (j == 60) {
                blockState = Blocks.BARRIER.defaultBlockState();
            }

            if (j == 70) {
                blockState = DebugLevelSource.getBlockStateFor(i, k);
            }

            return blockState == null ? Blocks.AIR.defaultBlockState() : blockState;
        } else {
            try {
                if (j >= 0 && j >> 4 < this.sections.length) {
                    LevelChunkSection levelChunkSection = this.sections[j >> 4];
                    if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                        return levelChunkSection.getBlockState(i & 15, j & 15, k & 15);
                    }
                }

                return Blocks.AIR.defaultBlockState();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Getting block state");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
                crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation(i, j, k));
                throw new ReportedException(crashReport);
            }
        }
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getFluidState(pos.getX(), pos.getY(), pos.getZ());
    }

    public FluidState getFluidState(int bx, int by, int bz) {
        try {
            if (by >= 0 && by >> 4 < this.sections.length) {
                LevelChunkSection levelChunkSection = this.sections[by >> 4];
                if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                    return levelChunkSection.getFluidState(bx & 15, by & 15, bz & 15);
                }
            }

            return Fluids.EMPTY.defaultFluidState();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Getting fluid state");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
            crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation(bx, by, bz));
            throw new ReportedException(crashReport);
        }
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos pos, BlockState state, boolean isMoving) {
        int i = pos.getX() & 15;
        int j = pos.getY();
        int k = pos.getZ() & 15;
        LevelChunkSection levelChunkSection = this.sections[j >> 4];
        if (levelChunkSection == EMPTY_SECTION) {
            if (state.isAir()) {
                return null;
            }

            levelChunkSection = new LevelChunkSection(j >> 4 << 4);
            this.sections[j >> 4] = levelChunkSection;
        }

        boolean bl = levelChunkSection.isEmpty();
        BlockState blockState = levelChunkSection.setBlockState(i, j & 15, k, state);
        if (blockState == state) {
            return null;
        }

        Block block = state.getBlock();
        Block block2 = blockState.getBlock();
        this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING).update(i, j, k, state);
        this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES).update(i, j, k, state);
        this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR).update(i, j, k, state);
        this.heightmaps.get(Heightmap.Types.WORLD_SURFACE).update(i, j, k, state);
        boolean bl2 = levelChunkSection.isEmpty();
        if (bl != bl2) {
            this.level.getChunkSource().getLightEngine().updateSectionStatus(pos, bl2);
        }

        if (!this.level.isClientSide) {
            blockState.onRemove(this.level, pos, state, isMoving);
        } else if (block2 != block && block2 instanceof EntityBlock) {
            this.level.removeBlockEntity(pos);
        }

        if (!levelChunkSection.getBlockState(i, j & 15, k).is(block)) {
            return null;
        }

        if (block2 instanceof EntityBlock) {
            BlockEntity blockEntity = this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
            if (blockEntity != null) {
                blockEntity.clearCache();
            }
        }

        if (!this.level.isClientSide) {
            state.onPlace(this.level, pos, blockState, isMoving);
        }

        if (block instanceof EntityBlock) {
            BlockEntity blockEntity2 = this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
            if (blockEntity2 == null) {
                blockEntity2 = ((EntityBlock)block).newBlockEntity(this.level);
                this.level.setBlockEntity(pos, blockEntity2);
            } else {
                blockEntity2.clearCache();
            }
        }

        this.unsaved = true;
        return blockState;
    }

    @Nullable
    public LevelLightEngine getLightEngine() {
        return this.level.getChunkSource().getLightEngine();
    }

    /**
     * Adds an entity to the chunk.
     */
    @Override
    public void addEntity(Entity entity) {
        this.lastSaveHadEntities = true;
        int i = Mth.floor(entity.getX() / 16.0);
        int j = Mth.floor(entity.getZ() / 16.0);
        if (i != this.chunkPos.x || j != this.chunkPos.z) {
            LOGGER.warn("Wrong location! ({}, {}) should be ({}, {}), {}", i, j, this.chunkPos.x, this.chunkPos.z, entity);
            entity.removed = true;
        }

        int k = Mth.floor(entity.getY() / 16.0);
        if (k < 0) {
            k = 0;
        }

        if (k >= this.entitySections.length) {
            k = this.entitySections.length - 1;
        }

        entity.inChunk = true;
        entity.xChunk = this.chunkPos.x;
        entity.yChunk = k;
        entity.zChunk = this.chunkPos.z;
        this.entitySections[k].add(entity);
    }

    @Override
    public void setHeightmap(Heightmap.Types type, long[] data) {
        this.heightmaps.get(type).setRawData(data);
    }

    public void removeEntity(Entity entity) {
        this.removeEntity(entity, entity.yChunk);
    }

    public void removeEntity(Entity entity, int i) {
        if (i < 0) {
            i = 0;
        }

        if (i >= this.entitySections.length) {
            i = this.entitySections.length - 1;
        }

        this.entitySections[i].remove(entity);
    }

    @Override
    public int getHeight(Heightmap.Types heightmapType, int x, int z) {
        return this.heightmaps.get(heightmapType).getFirstAvailable(x & 15, z & 15) - 1;
    }

    @Nullable
    private BlockEntity createBlockEntity(BlockPos pos) {
        BlockState blockState = this.getBlockState(pos);
        Block block = blockState.getBlock();
        return !block.isEntityBlock() ? null : ((EntityBlock)block).newBlockEntity(this.level);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos pos, LevelChunk.EntityCreationType creationMode) {
        BlockEntity blockEntity = this.blockEntities.get(pos);
        if (blockEntity == null) {
            CompoundTag compoundTag = this.pendingBlockEntities.remove(pos);
            if (compoundTag != null) {
                BlockEntity blockEntity2 = this.promotePendingBlockEntity(pos, compoundTag);
                if (blockEntity2 != null) {
                    return blockEntity2;
                }
            }
        }

        if (blockEntity == null) {
            if (creationMode == LevelChunk.EntityCreationType.IMMEDIATE) {
                blockEntity = this.createBlockEntity(pos);
                this.level.setBlockEntity(pos, blockEntity);
            }
        } else if (blockEntity.isRemoved()) {
            this.blockEntities.remove(pos);
            return null;
        }

        return blockEntity;
    }

    public void addBlockEntity(BlockEntity blockEntity) {
        this.setBlockEntity(blockEntity.getBlockPos(), blockEntity);
        if (this.loaded || this.level.isClientSide()) {
            this.level.setBlockEntity(blockEntity.getBlockPos(), blockEntity);
        }
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        if (this.getBlockState(blockPos).getBlock() instanceof EntityBlock) {
            blockEntity.setLevelAndPosition(this.level, blockPos);
            blockEntity.clearRemoved();
            BlockEntity blockEntity2 = this.blockEntities.put(blockPos.immutable(), blockEntity);
            if (blockEntity2 != null && blockEntity2 != blockEntity) {
                blockEntity2.setRemoved();
            }
        }
    }

    @Override
    public void setBlockEntityNbt(CompoundTag nbt) {
        this.pendingBlockEntities.put(new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z")), nbt);
    }

    @Nullable
    @Override
    public CompoundTag getBlockEntityNbtForSaving(BlockPos pos) {
        BlockEntity blockEntity = this.getBlockEntity(pos);
        if (blockEntity != null && !blockEntity.isRemoved()) {
            CompoundTag compoundTag = blockEntity.save(new CompoundTag());
            compoundTag.putBoolean("keepPacked", false);
            return compoundTag;
        }

        CompoundTag compoundTag2 = this.pendingBlockEntities.get(pos);
        if (compoundTag2 != null) {
            compoundTag2 = compoundTag2.copy();
            compoundTag2.putBoolean("keepPacked", true);
        }

        return compoundTag2;
    }

    @Override
    public void removeBlockEntity(BlockPos pos) {
        if (this.loaded || this.level.isClientSide()) {
            BlockEntity blockEntity = this.blockEntities.remove(pos);
            if (blockEntity != null) {
                blockEntity.setRemoved();
            }
        }
    }

    public void runPostLoad() {
        if (this.postLoad != null) {
            this.postLoad.accept(this);
            this.postLoad = null;
        }
    }

    /**
     * Sets the isModified flag for this Chunk
     */
    public void markUnsaved() {
        this.unsaved = true;
    }

    public void getEntities(@Nullable Entity entity, AABB aABB, List<Entity> list, @Nullable Predicate<? super Entity> predicate) {
        int i = Mth.floor((aABB.minY - 2.0) / 16.0);
        int j = Mth.floor((aABB.maxY + 2.0) / 16.0);
        i = Mth.clamp(i, 0, this.entitySections.length - 1);
        j = Mth.clamp(j, 0, this.entitySections.length - 1);

        for (int k = i; k <= j; k++) {
            ClassInstanceMultiMap<Entity> classInstanceMultiMap = this.entitySections[k];
            List<Entity> list2 = classInstanceMultiMap.getAllInstances();
            int l = list2.size();

            for (int m = 0; m < l; m++) {
                Entity entity2 = list2.get(m);
                if (entity2.getBoundingBox().intersects(aABB) && entity2 != entity) {
                    if (predicate == null || predicate.test(entity2)) {
                        list.add(entity2);
                    }

                    if (entity2 instanceof EnderDragon) {
                        for (EnderDragonPart enderDragonPart : ((EnderDragon)entity2).getSubEntities()) {
                            if (enderDragonPart != entity
                                && enderDragonPart.getBoundingBox().intersects(aABB)
                                && (predicate == null || predicate.test(enderDragonPart))) {
                                list.add(enderDragonPart);
                            }
                        }
                    }
                }
            }
        }
    }

    public <T extends Entity> void getEntities(@Nullable EntityType<?> entityType, AABB aABB, List<? super T> list, Predicate<? super T> predicate) {
        int i = Mth.floor((aABB.minY - 2.0) / 16.0);
        int j = Mth.floor((aABB.maxY + 2.0) / 16.0);
        i = Mth.clamp(i, 0, this.entitySections.length - 1);
        j = Mth.clamp(j, 0, this.entitySections.length - 1);

        for (int k = i; k <= j; k++) {
            for (Entity entity : this.entitySections[k].find(Entity.class)) {
                if (entityType == null || entity.getType() == entityType) {
                    T entity2 = (T)entity;
                    if (entity.getBoundingBox().intersects(aABB) && predicate.test(entity2)) {
                        list.add(entity2);
                    }
                }
            }
        }
    }

    public <T extends Entity> void getEntitiesOfClass(Class<? extends T> class_, AABB aABB, List<T> list, @Nullable Predicate<? super T> predicate) {
        int i = Mth.floor((aABB.minY - 2.0) / 16.0);
        int j = Mth.floor((aABB.maxY + 2.0) / 16.0);
        i = Mth.clamp(i, 0, this.entitySections.length - 1);
        j = Mth.clamp(j, 0, this.entitySections.length - 1);

        for (int k = i; k <= j; k++) {
            for (T entity : this.entitySections[k].find(class_)) {
                if (entity.getBoundingBox().intersects(aABB) && (predicate == null || predicate.test(entity))) {
                    list.add(entity);
                }
            }
        }
    }

    public boolean isEmpty() {
        return false;
    }

    /**
     * Gets a {@link ChunkPos} representing the x and z coordinates of this chunk.
     */
    @Override
    public ChunkPos getPos() {
        return this.chunkPos;
    }

    @Environment(EnvType.CLIENT)
    public void replaceWithPacketData(@Nullable ChunkBiomeContainer chunkBiomeContainer, FriendlyByteBuf friendlyByteBuf, CompoundTag compoundTag, int i) {
        boolean bl = chunkBiomeContainer != null;
        Predicate<BlockPos> predicate = bl ? blockPos -> true : blockPos -> (i & 1 << (blockPos.getY() >> 4)) != 0;
        Sets.newHashSet(this.blockEntities.keySet()).stream().filter(predicate).forEach(this.level::removeBlockEntity);

        for (int j = 0; j < this.sections.length; j++) {
            LevelChunkSection levelChunkSection = this.sections[j];
            if ((i & 1 << j) == 0) {
                if (bl && levelChunkSection != EMPTY_SECTION) {
                    this.sections[j] = EMPTY_SECTION;
                }
            } else {
                if (levelChunkSection == EMPTY_SECTION) {
                    levelChunkSection = new LevelChunkSection(j << 4);
                    this.sections[j] = levelChunkSection;
                }

                levelChunkSection.read(friendlyByteBuf);
            }
        }

        if (chunkBiomeContainer != null) {
            this.biomes = chunkBiomeContainer;
        }

        for (Heightmap.Types types : Heightmap.Types.values()) {
            String string = types.getSerializationKey();
            if (compoundTag.contains(string, 12)) {
                this.setHeightmap(types, compoundTag.getLongArray(string));
            }
        }

        for (BlockEntity blockEntity : this.blockEntities.values()) {
            blockEntity.clearCache();
        }
    }

    @Override
    public ChunkBiomeContainer getBiomes() {
        return this.biomes;
    }

    public void setLoaded(boolean loaded) {
        this.loaded = loaded;
    }

    public Level getLevel() {
        return this.level;
    }

    @Override
    public Collection<Entry<Heightmap.Types, Heightmap>> getHeightmaps() {
        return Collections.unmodifiableSet(this.heightmaps.entrySet());
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public ClassInstanceMultiMap<Entity>[] getEntitySections() {
        return this.entitySections;
    }

    @Override
    public CompoundTag getBlockEntityNbt(BlockPos pos) {
        return this.pendingBlockEntities.get(pos);
    }

    @Override
    public Stream<BlockPos> getLights() {
        return StreamSupport.stream(
                BlockPos.betweenClosed(
                        this.chunkPos.getMinBlockX(), 0, this.chunkPos.getMinBlockZ(), this.chunkPos.getMaxBlockX(), 255, this.chunkPos.getMaxBlockZ()
                    )
                    .spliterator(),
                false
            )
            .filter(blockPos -> this.getBlockState(blockPos).getLightEmission() != 0);
    }

    @Override
    public TickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override
    public TickList<Fluid> getLiquidTicks() {
        return this.liquidTicks;
    }

    @Override
    public void setUnsaved(boolean modified) {
        this.unsaved = modified;
    }

    @Override
    public boolean isUnsaved() {
        return this.unsaved || this.lastSaveHadEntities && this.level.getGameTime() != this.lastSaveTime;
    }

    public void setLastSaveHadEntities(boolean bl) {
        this.lastSaveHadEntities = bl;
    }

    @Override
    public void setLastSaveTime(long l) {
        this.lastSaveTime = l;
    }

    @Nullable
    @Override
    public StructureStart<?> getStartForFeature(StructureFeature<?> structure) {
        return this.structureStarts.get(structure);
    }

    @Override
    public void setStartForFeature(StructureFeature<?> structure, StructureStart<?> start) {
        this.structureStarts.put(structure, start);
    }

    @Override
    public Map<StructureFeature<?>, StructureStart<?>> getAllStarts() {
        return this.structureStarts;
    }

    @Override
    public void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> structureStarts) {
        this.structureStarts.clear();
        this.structureStarts.putAll(structureStarts);
    }

    @Override
    public LongSet getReferencesForFeature(StructureFeature<?> structure) {
        return this.structuresRefences.computeIfAbsent(structure, structureFeature -> new LongOpenHashSet());
    }

    @Override
    public void addReferenceForFeature(StructureFeature<?> structure, long chunkValue) {
        this.structuresRefences.computeIfAbsent(structure, structureFeature -> new LongOpenHashSet()).add(chunkValue);
    }

    @Override
    public Map<StructureFeature<?>, LongSet> getAllReferences() {
        return this.structuresRefences;
    }

    @Override
    public void setAllReferences(Map<StructureFeature<?>, LongSet> structureReferences) {
        this.structuresRefences.clear();
        this.structuresRefences.putAll(structureReferences);
    }

    @Override
    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    @Override
    public void setInhabitedTime(long newInhabitedTime) {
        this.inhabitedTime = newInhabitedTime;
    }

    public void postProcessGeneration() {
        ChunkPos chunkPos = this.getPos();

        for (int i = 0; i < this.postProcessing.length; i++) {
            if (this.postProcessing[i] != null) {
                for (Short short_ : this.postProcessing[i]) {
                    BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(short_, i, chunkPos);
                    BlockState blockState = this.getBlockState(blockPos);
                    BlockState blockState2 = Block.updateFromNeighbourShapes(blockState, this.level, blockPos);
                    this.level.setBlock(blockPos, blockState2, 20);
                }

                this.postProcessing[i].clear();
            }
        }

        this.unpackTicks();

        for (BlockPos blockPos2 : Sets.newHashSet(this.pendingBlockEntities.keySet())) {
            this.getBlockEntity(blockPos2);
        }

        this.pendingBlockEntities.clear();
        this.upgradeData.upgrade(this);
    }

    /**
     * Sets up or deserializes a {@link TileEntity} at the desired location from the given compound. If the compound's TileEntity id is {@code "DUMMY"}, the TileEntity may be created by the {@link ITileProvider} instance if the {@link Block} at the given position is in fact a provider. Otherwise, the TileEntity is deserialized at the given position.
     */
    @Nullable
    private BlockEntity promotePendingBlockEntity(BlockPos pos, CompoundTag compound) {
        BlockState blockState = this.getBlockState(pos);
        BlockEntity blockEntity;
        if ("DUMMY".equals(compound.getString("id"))) {
            Block block = blockState.getBlock();
            if (block instanceof EntityBlock) {
                blockEntity = ((EntityBlock)block).newBlockEntity(this.level);
            } else {
                blockEntity = null;
                LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", pos, blockState);
            }
        } else {
            blockEntity = BlockEntity.loadStatic(blockState, compound);
        }

        if (blockEntity != null) {
            blockEntity.setLevelAndPosition(this.level, pos);
            this.addBlockEntity(blockEntity);
        } else {
            LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", blockState, pos);
        }

        return blockEntity;
    }

    @Override
    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }

    @Override
    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    /**
     * Reschedule all serialized scheduled ticks this chunk had
     */
    public void unpackTicks() {
        if (this.blockTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.blockTicks).copyOut(this.level.getBlockTicks(), blockPos -> this.getBlockState(blockPos).getBlock());
            this.blockTicks = EmptyTickList.empty();
        } else if (this.blockTicks instanceof ChunkTickList) {
            ((ChunkTickList)this.blockTicks).copyOut(this.level.getBlockTicks());
            this.blockTicks = EmptyTickList.empty();
        }

        if (this.liquidTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.liquidTicks).copyOut(this.level.getLiquidTicks(), blockPos -> this.getFluidState(blockPos).getType());
            this.liquidTicks = EmptyTickList.empty();
        } else if (this.liquidTicks instanceof ChunkTickList) {
            ((ChunkTickList)this.liquidTicks).copyOut(this.level.getLiquidTicks());
            this.liquidTicks = EmptyTickList.empty();
        }
    }

    /**
     * Remove scheduled ticks belonging to this chunk from the world and keep it locally for incoming serialization
     */
    public void packTicks(ServerLevel serverLevel) {
        if (this.blockTicks == EmptyTickList.empty()) {
            this.blockTicks = new ChunkTickList<>(
                Registry.BLOCK::getKey, serverLevel.getBlockTicks().fetchTicksInChunk(this.chunkPos, true, false), serverLevel.getGameTime()
            );
            this.setUnsaved(true);
        }

        if (this.liquidTicks == EmptyTickList.empty()) {
            this.liquidTicks = new ChunkTickList<>(
                Registry.FLUID::getKey, serverLevel.getLiquidTicks().fetchTicksInChunk(this.chunkPos, true, false), serverLevel.getGameTime()
            );
            this.setUnsaved(true);
        }
    }

    @Override
    public ChunkStatus getStatus() {
        return ChunkStatus.FULL;
    }

    public ChunkHolder.FullChunkStatus getFullStatus() {
        return this.fullStatus == null ? ChunkHolder.FullChunkStatus.BORDER : this.fullStatus.get();
    }

    public void setFullStatus(Supplier<ChunkHolder.FullChunkStatus> locationType) {
        this.fullStatus = locationType;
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

    public enum EntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }
}

