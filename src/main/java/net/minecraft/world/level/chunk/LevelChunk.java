package net.minecraft.world.level.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.EmptyTickList;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.EuclideanGameEventDispatcher;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LevelChunk implements ChunkAccess {
    static final Logger LOGGER = LogManager.getLogger();
    private static final TickingBlockEntity NULL_TICKER = new TickingBlockEntity() {
        @Override
        public void tick() {
        }

        @Override
        public boolean isRemoved() {
            return true;
        }

        @Override
        public BlockPos getPos() {
            return BlockPos.ZERO;
        }

        @Override
        public String getType() {
            return "<null>";
        }
    };
    @Nullable
    public static final LevelChunkSection EMPTY_SECTION = null;
    private final LevelChunkSection[] sections;
    private ChunkBiomeContainer biomes;
    private final Map<BlockPos, CompoundTag> pendingBlockEntities = Maps.newHashMap();
    private final Map<BlockPos, LevelChunk.RebindableTickingBlockEntityWrapper> tickersInLevel = Maps.newHashMap();
    private boolean loaded;
    final Level level;
    private final Map<Heightmap.Types, Heightmap> heightmaps = Maps.newEnumMap(Heightmap.Types.class);
    private final UpgradeData upgradeData;
    /**
     * A Map of ChunkPositions to TileEntities in this chunk
     */
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final Map<StructureFeature<?>, StructureStart<?>> structureStarts = Maps.newHashMap();
    private final Map<StructureFeature<?>, LongSet> structuresRefences = Maps.newHashMap();
    private final ShortList[] postProcessing;
    private TickList<Block> blockTicks;
    private TickList<Fluid> liquidTicks;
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
    private final Int2ObjectMap<GameEventDispatcher> gameEventDispatcherSections;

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
        this.level = level;
        this.chunkPos = pos;
        this.upgradeData = data;
        this.gameEventDispatcherSections = new Int2ObjectOpenHashMap<>();

        for (Heightmap.Types types : Heightmap.Types.values()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(types)) {
                this.heightmaps.put(types, new Heightmap(this, types));
            }
        }

        this.biomes = biomes;
        this.blockTicks = blockTicks;
        this.liquidTicks = liquidTicks;
        this.inhabitedTime = inhabitedTime;
        this.postLoad = postLoad;
        this.sections = new LevelChunkSection[level.getSectionsCount()];
        if (sections != null) {
            if (this.sections.length == sections.length) {
                System.arraycopy(sections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", sections.length, this.sections.length);
            }
        }

        this.postProcessing = new ShortList[level.getSectionsCount()];
    }

    public LevelChunk(ServerLevel level, ProtoChunk chunk, @Nullable Consumer<LevelChunk> postLoad) {
        this(
            level,
            chunk.getPos(),
            chunk.getBiomes(),
            chunk.getUpgradeData(),
            chunk.getBlockTicks(),
            chunk.getLiquidTicks(),
            chunk.getInhabitedTime(),
            chunk.getSections(),
            postLoad
        );

        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            this.setBlockEntity(blockEntity);
        }

        this.pendingBlockEntities.putAll(chunk.getBlockEntityNbts());

        for (int i = 0; i < chunk.getPostProcessing().length; i++) {
            this.postProcessing[i] = chunk.getPostProcessing()[i];
        }

        this.setAllStarts(chunk.getAllStarts());
        this.setAllReferences(chunk.getAllReferences());

        for (Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(entry.getKey())) {
                this.setHeightmap(entry.getKey(), entry.getValue().getRawData());
            }
        }

        this.setLightCorrect(chunk.isLightCorrect());
        this.unsaved = true;
    }

    @Override
    public GameEventDispatcher getEventDispatcher(int sectionY) {
        return this.gameEventDispatcherSections.computeIfAbsent(sectionY, i -> new EuclideanGameEventDispatcher(this.level));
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
                int l = this.getSectionIndex(j);
                if (l >= 0 && l < this.sections.length) {
                    LevelChunkSection levelChunkSection = this.sections[l];
                    if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                        return levelChunkSection.getBlockState(i & 15, j & 15, k & 15);
                    }
                }

                return Blocks.AIR.defaultBlockState();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Getting block state");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
                crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation(this, i, j, k));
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
            int i = this.getSectionIndex(by);
            if (i >= 0 && i < this.sections.length) {
                LevelChunkSection levelChunkSection = this.sections[i];
                if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                    return levelChunkSection.getFluidState(bx & 15, by & 15, bz & 15);
                }
            }

            return Fluids.EMPTY.defaultFluidState();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Getting fluid state");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
            crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation(this, bx, by, bz));
            throw new ReportedException(crashReport);
        }
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos pos, BlockState state, boolean isMoving) {
        int i = pos.getY();
        int j = this.getSectionIndex(i);
        LevelChunkSection levelChunkSection = this.sections[j];
        if (levelChunkSection == EMPTY_SECTION) {
            if (state.isAir()) {
                return null;
            }

            levelChunkSection = new LevelChunkSection(SectionPos.blockToSectionCoord(i));
            this.sections[j] = levelChunkSection;
        }

        boolean bl = levelChunkSection.isEmpty();
        int k = pos.getX() & 15;
        int l = i & 15;
        int m = pos.getZ() & 15;
        BlockState blockState = levelChunkSection.setBlockState(k, l, m, state);
        if (blockState == state) {
            return null;
        }

        Block block = state.getBlock();
        this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING).update(k, i, m, state);
        this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES).update(k, i, m, state);
        this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR).update(k, i, m, state);
        this.heightmaps.get(Heightmap.Types.WORLD_SURFACE).update(k, i, m, state);
        boolean bl2 = levelChunkSection.isEmpty();
        if (bl != bl2) {
            this.level.getChunkSource().getLightEngine().updateSectionStatus(pos, bl2);
        }

        boolean bl3 = blockState.hasBlockEntity();
        if (!this.level.isClientSide) {
            blockState.onRemove(this.level, pos, state, isMoving);
        } else if (!blockState.is(block) && bl3) {
            this.removeBlockEntity(pos);
        }

        if (!levelChunkSection.getBlockState(k, l, m).is(block)) {
            return null;
        }

        if (!this.level.isClientSide) {
            state.onPlace(this.level, pos, blockState, isMoving);
        }

        if (state.hasBlockEntity()) {
            BlockEntity blockEntity = this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
            if (blockEntity == null) {
                blockEntity = ((EntityBlock)block).newBlockEntity(pos, state);
                if (blockEntity != null) {
                    this.addAndRegisterBlockEntity(blockEntity);
                }
            } else {
                blockEntity.setBlockState(state);
                this.updateBlockEntityTicker(blockEntity);
            }
        }

        this.unsaved = true;
        return blockState;
    }

    /**
     * Adds an entity to the chunk.
     */
    @Deprecated
    @Override
    public void addEntity(Entity entity) {
    }

    @Override
    public int getHeight(Heightmap.Types heightmapType, int x, int z) {
        return this.heightmaps.get(heightmapType).getFirstAvailable(x & 15, z & 15) - 1;
    }

    @Override
    public BlockPos getHeighestPosition(Heightmap.Types types) {
        ChunkPos chunkPos = this.getPos();
        int i = this.getMinBuildHeight();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int j = chunkPos.getMinBlockX(); j <= chunkPos.getMaxBlockX(); j++) {
            for (int k = chunkPos.getMinBlockZ(); k <= chunkPos.getMaxBlockZ(); k++) {
                int l = this.getHeight(types, j & 15, k & 15);
                if (l > i) {
                    i = l;
                    mutableBlockPos.set(j, i, k);
                }
            }
        }

        return mutableBlockPos.immutable();
    }

    @Nullable
    private BlockEntity createBlockEntity(BlockPos pos) {
        BlockState blockState = this.getBlockState(pos);
        return !blockState.hasBlockEntity() ? null : ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState);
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
                if (blockEntity != null) {
                    this.addAndRegisterBlockEntity(blockEntity);
                }
            }
        } else if (blockEntity.isRemoved()) {
            this.blockEntities.remove(pos);
            return null;
        }

        return blockEntity;
    }

    public void addAndRegisterBlockEntity(BlockEntity blockEntity) {
        this.setBlockEntity(blockEntity);
        if (this.isInLevel()) {
            this.addGameEventListener(blockEntity);
            this.updateBlockEntityTicker(blockEntity);
        }
    }

    private boolean isInLevel() {
        return this.loaded || this.level.isClientSide();
    }

    boolean isTicking(BlockPos pos) {
        if (!this.level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        } else {
            return !(this.level instanceof ServerLevel)
                ? true
                : this.getFullStatus().isOrAfter(ChunkHolder.FullChunkStatus.TICKING) && ((ServerLevel)this.level).areEntitiesLoaded(ChunkPos.asLong(pos));
        }
    }

    @Override
    public void setBlockEntity(BlockEntity blockEntity) {
        BlockPos blockPos = blockEntity.getBlockPos();
        if (this.getBlockState(blockPos).hasBlockEntity()) {
            blockEntity.setLevel(this.level);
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
        if (this.isInLevel()) {
            BlockEntity blockEntity = this.blockEntities.remove(pos);
            if (blockEntity != null) {
                this.removeGameEventListener(blockEntity);
                blockEntity.setRemoved();
            }
        }

        this.removeBlockEntityTicker(pos);
    }

    private <T extends BlockEntity> void removeGameEventListener(T blockEntity) {
        if (!this.level.isClientSide) {
            Block block = blockEntity.getBlockState().getBlock();
            if (block instanceof EntityBlock) {
                GameEventListener gameEventListener = ((EntityBlock)block).getListener(this.level, blockEntity);
                if (gameEventListener != null) {
                    int i = SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY());
                    GameEventDispatcher gameEventDispatcher = this.getEventDispatcher(i);
                    gameEventDispatcher.unregister(gameEventListener);
                    if (gameEventDispatcher.isEmpty()) {
                        this.gameEventDispatcherSections.remove(i);
                    }
                }
            }
        }
    }

    private void removeBlockEntityTicker(BlockPos pos) {
        LevelChunk.RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper = this.tickersInLevel.remove(pos);
        if (rebindableTickingBlockEntityWrapper != null) {
            rebindableTickingBlockEntityWrapper.rebind(NULL_TICKER);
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

    public void replaceWithPacketData(@Nullable ChunkBiomeContainer container, FriendlyByteBuf buffer, CompoundTag tag, BitSet bits) {
        boolean bl = container != null;
        if (bl) {
            this.blockEntities.values().forEach(this::onBlockEntityRemove);
            this.blockEntities.clear();
        } else {
            this.blockEntities.values().removeIf(blockEntity -> {
                int ix = this.getSectionIndex(blockEntity.getBlockPos().getY());
                if (bits.get(ix)) {
                    blockEntity.setRemoved();
                    return true;
                } else {
                    return false;
                }
            });
        }

        for (int i = 0; i < this.sections.length; i++) {
            LevelChunkSection levelChunkSection = this.sections[i];
            if (!bits.get(i)) {
                if (bl && levelChunkSection != EMPTY_SECTION) {
                    this.sections[i] = EMPTY_SECTION;
                }
            } else {
                if (levelChunkSection == EMPTY_SECTION) {
                    levelChunkSection = new LevelChunkSection(this.getSectionYFromSectionIndex(i));
                    this.sections[i] = levelChunkSection;
                }

                levelChunkSection.read(buffer);
            }
        }

        if (container != null) {
            this.biomes = container;
        }

        for (Heightmap.Types types : Heightmap.Types.values()) {
            String string = types.getSerializationKey();
            if (tag.contains(string, 12)) {
                this.setHeightmap(types, tag.getLongArray(string));
            }
        }
    }

    private void onBlockEntityRemove(BlockEntity blockEntity) {
        blockEntity.setRemoved();
        this.tickersInLevel.remove(blockEntity.getBlockPos());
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

    @Override
    public CompoundTag getBlockEntityNbt(BlockPos pos) {
        return this.pendingBlockEntities.get(pos);
    }

    @Override
    public Stream<BlockPos> getLights() {
        return StreamSupport.stream(
                BlockPos.betweenClosed(
                        this.chunkPos.getMinBlockX(),
                        this.getMinBuildHeight(),
                        this.chunkPos.getMinBlockZ(),
                        this.chunkPos.getMaxBlockX(),
                        this.getMaxBuildHeight() - 1,
                        this.chunkPos.getMaxBlockZ()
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
        return this.unsaved;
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
                    BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(short_, this.getSectionYFromSectionIndex(i), chunkPos);
                    BlockState blockState = this.getBlockState(blockPos);
                    BlockState blockState2 = Block.updateFromNeighbourShapes(blockState, this.level, blockPos);
                    this.level.setBlock(blockPos, blockState2, 20);
                }

                this.postProcessing[i].clear();
            }
        }

        this.unpackTicks();

        for (BlockPos blockPos2 : ImmutableList.copyOf(this.pendingBlockEntities.keySet())) {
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
            if (blockState.hasBlockEntity()) {
                blockEntity = ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState);
            } else {
                blockEntity = null;
                LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", pos, blockState);
            }
        } else {
            blockEntity = BlockEntity.loadStatic(pos, blockState, compound);
        }

        if (blockEntity != null) {
            blockEntity.setLevel(this.level);
            this.addAndRegisterBlockEntity(blockEntity);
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
    public int getMinBuildHeight() {
        return this.level.getMinBuildHeight();
    }

    @Override
    public int getHeight() {
        return this.level.getHeight();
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

    public void invalidateAllBlockEntities() {
        this.blockEntities.values().forEach(this::onBlockEntityRemove);
    }

    public void registerAllBlockEntitiesAfterLevelLoad() {
        this.blockEntities.values().forEach(blockEntity -> {
            this.addGameEventListener(blockEntity);
            this.updateBlockEntityTicker(blockEntity);
        });
    }

    private <T extends BlockEntity> void addGameEventListener(T blockEntity) {
        if (!this.level.isClientSide) {
            Block block = blockEntity.getBlockState().getBlock();
            if (block instanceof EntityBlock) {
                GameEventListener gameEventListener = ((EntityBlock)block).getListener(this.level, blockEntity);
                if (gameEventListener != null) {
                    GameEventDispatcher gameEventDispatcher = this.getEventDispatcher(SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY()));
                    gameEventDispatcher.register(gameEventListener);
                }
            }
        }
    }

    private <T extends BlockEntity> void updateBlockEntityTicker(T blockEntity) {
        BlockState blockState = blockEntity.getBlockState();
        BlockEntityTicker<T> blockEntityTicker = blockState.getTicker(this.level, (BlockEntityType<T>)blockEntity.getType());
        if (blockEntityTicker == null) {
            this.removeBlockEntityTicker(blockEntity.getBlockPos());
        } else {
            this.tickersInLevel
                .compute(
                    blockEntity.getBlockPos(),
                    (blockPos, rebindableTickingBlockEntityWrapper) -> {
                        TickingBlockEntity tickingBlockEntity = this.createTicker(blockEntity, blockEntityTicker);
                        if (rebindableTickingBlockEntityWrapper != null) {
                            rebindableTickingBlockEntityWrapper.rebind(tickingBlockEntity);
                            return (LevelChunk.RebindableTickingBlockEntityWrapper)rebindableTickingBlockEntityWrapper;
                        } else if (this.isInLevel()) {
                            LevelChunk.RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper2 = new LevelChunk.RebindableTickingBlockEntityWrapper(
                                tickingBlockEntity
                            );
                            this.level.addBlockEntityTicker(rebindableTickingBlockEntityWrapper2);
                            return rebindableTickingBlockEntityWrapper2;
                        } else {
                            return null;
                        }
                    }
                );
        }
    }

    private <T extends BlockEntity> TickingBlockEntity createTicker(T blockEntity, BlockEntityTicker<T> ticker) {
        return new LevelChunk.BoundTickingBlockEntity<>(blockEntity, ticker);
    }

    class BoundTickingBlockEntity<T extends BlockEntity> implements TickingBlockEntity {
        private final T blockEntity;
        private final BlockEntityTicker<T> ticker;
        private boolean loggedInvalidBlockState;

        BoundTickingBlockEntity(T blockEntity, BlockEntityTicker<T> ticker) {
            this.blockEntity = blockEntity;
            this.ticker = ticker;
        }

        @Override
        public void tick() {
            if (!this.blockEntity.isRemoved() && this.blockEntity.hasLevel()) {
                BlockPos blockPos = this.blockEntity.getBlockPos();
                if (LevelChunk.this.isTicking(blockPos)) {
                    try {
                        ProfilerFiller profilerFiller = LevelChunk.this.level.getProfiler();
                        profilerFiller.push(this::getType);
                        BlockState blockState = LevelChunk.this.getBlockState(blockPos);
                        if (this.blockEntity.getType().isValid(blockState)) {
                            this.ticker.tick(LevelChunk.this.level, this.blockEntity.getBlockPos(), blockState, this.blockEntity);
                            this.loggedInvalidBlockState = false;
                        } else if (!this.loggedInvalidBlockState) {
                            this.loggedInvalidBlockState = true;
                            LevelChunk.LOGGER.warn("Block entity {} @ {} state {} invalid for ticking:", this::getType, this::getPos, () -> blockState);
                        }

                        profilerFiller.pop();
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.forThrowable(throwable, "Ticking block entity");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Block entity being ticked");
                        this.blockEntity.fillCrashReportCategory(crashReportCategory);
                        throw new ReportedException(crashReport);
                    }
                }
            }
        }

        @Override
        public boolean isRemoved() {
            return this.blockEntity.isRemoved();
        }

        @Override
        public BlockPos getPos() {
            return this.blockEntity.getBlockPos();
        }

        @Override
        public String getType() {
            return BlockEntityType.getKey(this.blockEntity.getType()).toString();
        }

        @Override
        public String toString() {
            return "Level ticker for " + this.getType() + "@" + this.getPos();
        }
    }

    public enum EntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }

    class RebindableTickingBlockEntityWrapper implements TickingBlockEntity {
        private TickingBlockEntity ticker;

        RebindableTickingBlockEntityWrapper(TickingBlockEntity ticker) {
            this.ticker = ticker;
        }

        void rebind(TickingBlockEntity ticker) {
            this.ticker = ticker;
        }

        @Override
        public void tick() {
            this.ticker.tick();
        }

        @Override
        public boolean isRemoved() {
            return this.ticker.isRemoved();
        }

        @Override
        public BlockPos getPos() {
            return this.ticker.getPos();
        }

        @Override
        public String getType() {
            return this.ticker.getType();
        }

        @Override
        public String toString() {
            return this.ticker.toString() + " <wrapped>";
        }
    }
}

