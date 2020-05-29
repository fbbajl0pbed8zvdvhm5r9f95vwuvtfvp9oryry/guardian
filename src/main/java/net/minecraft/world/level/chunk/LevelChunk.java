package net.minecraft.world.level.chunk;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    public static final LevelChunkSection EMPTY_SECTION = null;
    private final LevelChunkSection[] sections;
    private ChunkBiomeContainer biomes;
    private final Map<BlockPos, CompoundTag> pendingBlockEntities;
    private boolean loaded;
    private final Level level;
    private final Map<Heightmap.Types, Heightmap> heightmaps;
    private final UpgradeData upgradeData;
    private final Map<BlockPos, BlockEntity> blockEntities;
    private final ClassInstanceMultiMap<Entity>[] entitySections;
    private final Map<StructureFeature<?>, StructureStart<?>> structureStarts;
    private final Map<StructureFeature<?>, LongSet> structuresRefences;
    private final ShortList[] postProcessing;
    private TickList<Block> blockTicks;
    private TickList<Fluid> liquidTicks;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private volatile boolean unsaved;
    private long inhabitedTime;
    @Nullable
    private Supplier<ChunkHolder.FullChunkStatus> fullStatus;
    @Nullable
    private Consumer<LevelChunk> postLoad;
    private final ChunkPos chunkPos;
    private volatile boolean isLightCorrect;

    public LevelChunk(Level level, ChunkPos chunkPos, ChunkBiomeContainer chunkBiomeContainer) {
        this(level, chunkPos, chunkBiomeContainer, UpgradeData.EMPTY, EmptyTickList.empty(), EmptyTickList.empty(), 0L, (LevelChunkSection[])null, (Consumer)null);
    }

    public LevelChunk(Level level, ChunkPos chunkPos, ChunkBiomeContainer chunkBiomeContainer, UpgradeData upgradeData, TickList<Block> tickList, TickList<Fluid> tickList2, long l, @Nullable LevelChunkSection[] levelChunkSections, @Nullable Consumer<LevelChunk> consumer) {
        this.sections = new LevelChunkSection[16];
        this.pendingBlockEntities = Maps.newHashMap();
        this.heightmaps = Maps.newEnumMap(Heightmap.Types.class);
        this.blockEntities = Maps.newHashMap();
        this.structureStarts = Maps.newHashMap();
        this.structuresRefences = Maps.newHashMap();
        this.postProcessing = new ShortList[16];
        this.entitySections = (ClassInstanceMultiMap[])(new ClassInstanceMultiMap[16]);
        this.level = level;
        this.chunkPos = chunkPos;
        this.upgradeData = upgradeData;
        Heightmap.Types[] var11 = Heightmap.Types.values();
        int var12 = var11.length;

        for(int var13 = 0; var13 < var12; ++var13) {
            Heightmap.Types types = var11[var13];
            if (ChunkStatus.FULL.heightmapsAfter().contains(types)) {
                this.heightmaps.put(types, new Heightmap(this, types));
            }
        }

        for(int i = 0; i < this.entitySections.length; ++i) {
            this.entitySections[i] = new ClassInstanceMultiMap(Entity.class);
        }

        this.biomes = chunkBiomeContainer;
        this.blockTicks = tickList;
        this.liquidTicks = tickList2;
        this.inhabitedTime = l;
        this.postLoad = consumer;
        if (levelChunkSections != null) {
            if (this.sections.length == levelChunkSections.length) {
                System.arraycopy(levelChunkSections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn((String)"Could not set level chunk sections, array length is {} instead of {}", (Object)levelChunkSections.length, (Object)this.sections.length);
            }
        }

    }

    public LevelChunk(Level level, ProtoChunk protoChunk) {
        this(level, protoChunk.getPos(), protoChunk.getBiomes(), protoChunk.getUpgradeData(), protoChunk.getBlockTicks(), protoChunk.getLiquidTicks(), protoChunk.getInhabitedTime(), protoChunk.getSections(), (Consumer)null);
        Iterator var3 = protoChunk.getEntities().iterator();

        while(var3.hasNext()) {
            CompoundTag compoundTag = (CompoundTag)var3.next();
            EntityType.loadEntityRecursive(compoundTag, level, (entity) -> {
                this.addEntity(entity);
                return entity;
            });
        }

        var3 = protoChunk.getBlockEntities().values().iterator();

        while(var3.hasNext()) {
            BlockEntity blockEntity = (BlockEntity)var3.next();
            this.addBlockEntity(blockEntity);
        }

        this.pendingBlockEntities.putAll(protoChunk.getBlockEntityNbts());

        for(int i = 0; i < protoChunk.getPostProcessing().length; ++i) {
            this.postProcessing[i] = protoChunk.getPostProcessing()[i];
        }

        this.setAllStarts(protoChunk.getAllStarts());
        this.setAllReferences(protoChunk.getAllReferences());
        var3 = protoChunk.getHeightmaps().iterator();

        while(var3.hasNext()) {
            Map.Entry<Heightmap.Types, Heightmap> entry = (Map.Entry)var3.next();
            if (ChunkStatus.FULL.heightmapsAfter().contains(entry.getKey())) {
                this.getOrCreateHeightmapUnprimed((Heightmap.Types)entry.getKey()).setRawData(((Heightmap)entry.getValue()).getRawData());
            }
        }

        this.setLightCorrect(protoChunk.isLightCorrect());
        this.unsaved = true;
    }

    public Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types types) {
        return (Heightmap)this.heightmaps.computeIfAbsent(types, (typesx) -> {
            return new Heightmap(this, typesx);
        });
    }

    public Set<BlockPos> getBlockEntitiesPos() {
        Set<BlockPos> set = Sets.newHashSet((Iterable)this.pendingBlockEntities.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    public LevelChunkSection[] getSections() {
        return this.sections;
    }

    public BlockState getBlockState(BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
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
            } catch (Throwable var8) {
                CrashReport crashReport = CrashReport.forThrowable(var8, "Getting block state");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
                crashReportCategory.setDetail("Location", () -> {
                    return CrashReportCategory.formatLocation(i, j, k);
                });
                throw new ReportedException(crashReport);
            }
        }
    }

    public FluidState getFluidState(BlockPos blockPos) {
        return this.getFluidState(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public FluidState getFluidState(int i, int j, int k) {
        try {
            if (j >= 0 && j >> 4 < this.sections.length) {
                LevelChunkSection levelChunkSection = this.sections[j >> 4];
                if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                    return levelChunkSection.getFluidState(i & 15, j & 15, k & 15);
                }
            }

            return Fluids.EMPTY.defaultFluidState();
        } catch (Throwable var7) {
            CrashReport crashReport = CrashReport.forThrowable(var7, "Getting fluid state");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
            crashReportCategory.setDetail("Location", () -> {
                return CrashReportCategory.formatLocation(i, j, k);
            });
            throw new ReportedException(crashReport);
        }
    }

    @Nullable
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        LevelChunkSection levelChunkSection = this.sections[j >> 4];
        if (levelChunkSection == EMPTY_SECTION) {
            if (blockState.isAir()) {
                return null;
            }

            levelChunkSection = new LevelChunkSection(j >> 4 << 4);
            this.sections[j >> 4] = levelChunkSection;
        }

        boolean bl2 = levelChunkSection.isEmpty();
        BlockState blockState2 = levelChunkSection.setBlockState(i, j & 15, k, blockState);
        if (blockState2 == blockState) {
            return null;
        } else {
            Block block = blockState.getBlock();
            Block block2 = blockState2.getBlock();
            ((Heightmap)this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING)).update(i, j, k, blockState);
            ((Heightmap)this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES)).update(i, j, k, blockState);
            ((Heightmap)this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR)).update(i, j, k, blockState);
            ((Heightmap)this.heightmaps.get(Heightmap.Types.WORLD_SURFACE)).update(i, j, k, blockState);
            boolean bl3 = levelChunkSection.isEmpty();
            if (bl2 != bl3) {
                this.level.getChunkSource().getLightEngine().updateSectionStatus(blockPos, bl3);
            }

            if (!this.level.isClientSide) {
                blockState2.onRemove(this.level, blockPos, blockState, bl);
            } else if (block2 != block && block2 instanceof EntityBlock) {
                this.level.removeBlockEntity(blockPos);
            }

            if (!levelChunkSection.getBlockState(i, j & 15, k).is(block)) {
                return null;
            } else {
                BlockEntity blockEntity2;
                if (block2 instanceof EntityBlock) {
                    blockEntity2 = this.getBlockEntity(blockPos, LevelChunk.EntityCreationType.CHECK);
                    if (blockEntity2 != null) {
                        blockEntity2.clearCache();
                    }
                }

                if (!this.level.isClientSide) {
                    blockState.onPlace(this.level, blockPos, blockState2, bl);
                }

                if (block instanceof EntityBlock) {
                    blockEntity2 = this.getBlockEntity(blockPos, LevelChunk.EntityCreationType.CHECK);
                    if (blockEntity2 == null) {
                        blockEntity2 = ((EntityBlock)block).newBlockEntity(this.level);
                        this.level.setBlockEntity(blockPos, blockEntity2);
                    } else {
                        blockEntity2.clearCache();
                    }
                }

                this.unsaved = true;
                return blockState2;
            }
        }
    }

    @Nullable
    public LevelLightEngine getLightEngine() {
        return this.level.getChunkSource().getLightEngine();
    }

    public void addEntity(Entity entity) {
        this.lastSaveHadEntities = true;
        int i = Mth.floor(entity.getX() / 16.0);
        int j = Mth.floor(entity.getZ() / 16.0);
        if (i != this.chunkPos.x || j != this.chunkPos.z) {
            LOGGER.warn((String)"Wrong location! ({}, {}) should be ({}, {}), {}", (Object)i, j, this.chunkPos.x, this.chunkPos.z, entity);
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

    public void setHeightmap(Heightmap.Types types, long[] ls) {
        ((Heightmap)this.heightmaps.get(types)).setRawData(ls);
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

    public int getHeight(Heightmap.Types types, int i, int j) {
        return ((Heightmap)this.heightmaps.get(types)).getFirstAvailable(i & 15, j & 15) - 1;
    }

    @Nullable
    private BlockEntity createBlockEntity(BlockPos blockPos) {
        BlockState blockState = this.getBlockState(blockPos);
        Block block = blockState.getBlock();
        return !block.isEntityBlock() ? null : ((EntityBlock)block).newBlockEntity(this.level);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.getBlockEntity(blockPos, LevelChunk.EntityCreationType.CHECK);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos, EntityCreationType entityCreationType) {
        BlockEntity blockEntity = (BlockEntity)this.blockEntities.get(blockPos);
        if (blockEntity == null) {
            CompoundTag compoundTag = (CompoundTag)this.pendingBlockEntities.remove(blockPos);
            if (compoundTag != null) {
                BlockEntity blockEntity2 = this.promotePendingBlockEntity(blockPos, compoundTag);
                if (blockEntity2 != null) {
                    return blockEntity2;
                }
            }
        }

        if (blockEntity == null) {
            if (entityCreationType == LevelChunk.EntityCreationType.IMMEDIATE) {
                blockEntity = this.createBlockEntity(blockPos);
                this.level.setBlockEntity(blockPos, blockEntity);
            }
        } else if (blockEntity.isRemoved()) {
            this.blockEntities.remove(blockPos);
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

    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        if (this.getBlockState(blockPos).getBlock() instanceof EntityBlock) {
            blockEntity.setLevelAndPosition(this.level, blockPos);
            blockEntity.clearRemoved();
            BlockEntity blockEntity2 = (BlockEntity)this.blockEntities.put(blockPos.immutable(), blockEntity);
            if (blockEntity2 != null && blockEntity2 != blockEntity) {
                blockEntity2.setRemoved();
            }

        }
    }

    public void setBlockEntityNbt(CompoundTag compoundTag) {
        this.pendingBlockEntities.put(new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z")), compoundTag);
    }

    @Nullable
    public CompoundTag getBlockEntityNbtForSaving(BlockPos blockPos) {
        BlockEntity blockEntity = this.getBlockEntity(blockPos);
        CompoundTag compoundTag2;
        if (blockEntity != null && !blockEntity.isRemoved()) {
            compoundTag2 = blockEntity.save(new CompoundTag());
            compoundTag2.putBoolean("keepPacked", false);
            return compoundTag2;
        } else {
            compoundTag2 = (CompoundTag)this.pendingBlockEntities.get(blockPos);
            if (compoundTag2 != null) {
                compoundTag2 = compoundTag2.copy();
                compoundTag2.putBoolean("keepPacked", true);
            }

            return compoundTag2;
        }
    }

    public void removeBlockEntity(BlockPos blockPos) {
        if (this.loaded || this.level.isClientSide()) {
            BlockEntity blockEntity = (BlockEntity)this.blockEntities.remove(blockPos);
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

    public void markUnsaved() {
        this.unsaved = true;
    }

    public void getEntities(@Nullable Entity entity, AABB aABB, List<Entity> list, @Nullable Predicate<? super Entity> predicate) {
        int i = Mth.floor((aABB.minY - 2.0) / 16.0);
        int j = Mth.floor((aABB.maxY + 2.0) / 16.0);
        i = Mth.clamp(i, 0, this.entitySections.length - 1);
        j = Mth.clamp(j, 0, this.entitySections.length - 1);

        label68:
        for(int k = i; k <= j; ++k) {
            if (!this.entitySections[k].isEmpty()) {
                Iterator var8 = this.entitySections[k].iterator();

                while(true) {
                    Entity entity2;
                    do {
                        do {
                            do {
                                if (!var8.hasNext()) {
                                    continue label68;
                                }

                                entity2 = (Entity)var8.next();
                            } while(!entity2.getBoundingBox().intersects(aABB));
                        } while(entity2 == entity);

                        if (predicate == null || predicate.test(entity2)) {
                            list.add(entity2);
                        }
                    } while(!(entity2 instanceof EnderDragon));

                    EnderDragonPart[] var10 = ((EnderDragon)entity2).getSubEntities();
                    int var11 = var10.length;

                    for(int var12 = 0; var12 < var11; ++var12) {
                        EnderDragonPart enderDragonPart = var10[var12];
                        if (enderDragonPart != entity && enderDragonPart.getBoundingBox().intersects(aABB) && (predicate == null || predicate.test(enderDragonPart))) {
                            list.add(enderDragonPart);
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

        label33:
        for(int k = i; k <= j; ++k) {
            Iterator var8 = this.entitySections[k].find(Entity.class).iterator();

            while(true) {
                Entity entity;
                do {
                    if (!var8.hasNext()) {
                        continue label33;
                    }

                    entity = (Entity)var8.next();
                } while(entityType != null && entity.getType() != entityType);

                if (entity.getBoundingBox().intersects(aABB) && predicate.test(entity)) {
                    list.add(entity);
                }
            }
        }

    }

    public <T extends Entity> void getEntitiesOfClass(Class<? extends T> class_, AABB aABB, List<T> list, @Nullable Predicate<? super T> predicate) {
        int i = Mth.floor((aABB.minY - 2.0) / 16.0);
        int j = Mth.floor((aABB.maxY + 2.0) / 16.0);
        i = Mth.clamp(i, 0, this.entitySections.length - 1);
        j = Mth.clamp(j, 0, this.entitySections.length - 1);

        label33:
        for(int k = i; k <= j; ++k) {
            Iterator var8 = this.entitySections[k].find(class_).iterator();

            while(true) {
                Entity entity;
                do {
                    do {
                        if (!var8.hasNext()) {
                            continue label33;
                        }

                        entity = (Entity)var8.next();
                    } while(!entity.getBoundingBox().intersects(aABB));
                } while(predicate != null && !predicate.test(entity));

                list.add(entity);
            }
        }

    }

    public boolean isEmpty() {
        return false;
    }

    public ChunkPos getPos() {
        return this.chunkPos;
    }

    @Environment(EnvType.CLIENT)
    public void replaceWithPacketData(@Nullable ChunkBiomeContainer chunkBiomeContainer, FriendlyByteBuf friendlyByteBuf, CompoundTag compoundTag, int i) {
        boolean bl = chunkBiomeContainer != null;
        Predicate<BlockPos> predicate = bl ? (blockPos) -> {
            return true;
        } : (blockPos) -> {
            return (i & 1 << (blockPos.getY() >> 4)) != 0;
        };
        Stream var10000 = Sets.newHashSet((Iterable)this.blockEntities.keySet()).stream().filter(predicate);
        Level var10001 = this.level;
        var10000.forEach(var10001::removeBlockEntity);

        for(int j = 0; j < this.sections.length; ++j) {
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

        Heightmap.Types[] var12 = Heightmap.Types.values();
        int var14 = var12.length;

        for(int var9 = 0; var9 < var14; ++var9) {
            Heightmap.Types types = var12[var9];
            String string = types.getSerializationKey();
            if (compoundTag.contains(string, 12)) {
                this.setHeightmap(types, compoundTag.getLongArray(string));
            }
        }

        Iterator var13 = this.blockEntities.values().iterator();

        while(var13.hasNext()) {
            BlockEntity blockEntity = (BlockEntity)var13.next();
            blockEntity.clearCache();
        }

    }

    public ChunkBiomeContainer getBiomes() {
        return this.biomes;
    }

    public void setLoaded(boolean bl) {
        this.loaded = bl;
    }

    public Level getLevel() {
        return this.level;
    }

    public Collection<Map.Entry<Heightmap.Types, Heightmap>> getHeightmaps() {
        return Collections.unmodifiableSet(this.heightmaps.entrySet());
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public ClassInstanceMultiMap<Entity>[] getEntitySections() {
        return this.entitySections;
    }

    public CompoundTag getBlockEntityNbt(BlockPos blockPos) {
        return (CompoundTag)this.pendingBlockEntities.get(blockPos);
    }

    public Stream<BlockPos> getLights() {
        return StreamSupport.stream(BlockPos.betweenClosed(this.chunkPos.getMinBlockX(), 0, this.chunkPos.getMinBlockZ(), this.chunkPos.getMaxBlockX(), 255, this.chunkPos.getMaxBlockZ()).spliterator(), false).filter((blockPos) -> {
            return this.getBlockState(blockPos).getLightEmission() != 0;
        });
    }

    public TickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public TickList<Fluid> getLiquidTicks() {
        return this.liquidTicks;
    }

    public void setUnsaved(boolean bl) {
        this.unsaved = bl;
    }

    public boolean isUnsaved() {
        return this.unsaved || this.lastSaveHadEntities && this.level.getGameTime() != this.lastSaveTime;
    }

    public void setLastSaveHadEntities(boolean bl) {
        this.lastSaveHadEntities = bl;
    }

    public void setLastSaveTime(long l) {
        this.lastSaveTime = l;
    }

    @Nullable
    public StructureStart<?> getStartForFeature(StructureFeature<?> structureFeature) {
        return (StructureStart)this.structureStarts.get(structureFeature);
    }

    public void setStartForFeature(StructureFeature<?> structureFeature, StructureStart<?> structureStart) {
        this.structureStarts.put(structureFeature, structureStart);
    }

    public Map<StructureFeature<?>, StructureStart<?>> getAllStarts() {
        return this.structureStarts;
    }

    public void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> map) {
        this.structureStarts.clear();
        this.structureStarts.putAll(map);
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
    }

    public Map<StructureFeature<?>, LongSet> getAllReferences() {
        return this.structuresRefences;
    }

    public void setAllReferences(Map<StructureFeature<?>, LongSet> map) {
        this.structuresRefences.clear();
        this.structuresRefences.putAll(map);
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    public void postProcessGeneration() {
        ChunkPos chunkPos = this.getPos();

        for(int i = 0; i < this.postProcessing.length; ++i) {
            if (this.postProcessing[i] != null) {
                ShortListIterator var3 = this.postProcessing[i].iterator();

                while(var3.hasNext()) {
                    Short short_ = (Short)var3.next();
                    BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(short_, i, chunkPos);
                    BlockState blockState = this.getBlockState(blockPos);
                    BlockState blockState2 = Block.updateFromNeighbourShapes(blockState, this.level, blockPos);
                    this.level.setBlock(blockPos, blockState2, 20);
                }

                this.postProcessing[i].clear();
            }
        }

        this.unpackTicks();
        Iterator var8 = Sets.newHashSet((Iterable)this.pendingBlockEntities.keySet()).iterator();

        while(var8.hasNext()) {
            BlockPos blockPos2 = (BlockPos)var8.next();
            this.getBlockEntity(blockPos2);
        }

        this.pendingBlockEntities.clear();
        this.upgradeData.upgrade(this);
    }

    @Nullable
    private BlockEntity promotePendingBlockEntity(BlockPos blockPos, CompoundTag compoundTag) {
        BlockState blockState = this.getBlockState(blockPos);
        BlockEntity blockEntity3;
        if ("DUMMY".equals(compoundTag.getString("id"))) {
            Block block = blockState.getBlock();
            if (block instanceof EntityBlock) {
                blockEntity3 = ((EntityBlock)block).newBlockEntity(this.level);
            } else {
                blockEntity3 = null;
                LOGGER.warn((String)"Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", (Object)blockPos, (Object)blockState);
            }
        } else {
            blockEntity3 = BlockEntity.loadStatic(blockState, compoundTag);
        }

        if (blockEntity3 != null) {
            blockEntity3.setLevelAndPosition(this.level, blockPos);
            this.addBlockEntity(blockEntity3);
        } else {
            LOGGER.warn((String)"Tried to load a block entity for block {} but failed at location {}", (Object)blockState, (Object)blockPos);
        }

        return blockEntity3;
    }

    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }

    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    public void unpackTicks() {
        if (this.blockTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.blockTicks).copyOut(this.level.getBlockTicks(), (blockPos) -> {
                return this.getBlockState(blockPos).getBlock();
            });
            this.blockTicks = EmptyTickList.empty();
        } else if (this.blockTicks instanceof ChunkTickList) {
            ((ChunkTickList)this.blockTicks).copyOut(this.level.getBlockTicks());
            this.blockTicks = EmptyTickList.empty();
        }

        if (this.liquidTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.liquidTicks).copyOut(this.level.getLiquidTicks(), (blockPos) -> {
                return this.getFluidState(blockPos).getType();
            });
            this.liquidTicks = EmptyTickList.empty();
        } else if (this.liquidTicks instanceof ChunkTickList) {
            ((ChunkTickList)this.liquidTicks).copyOut(this.level.getLiquidTicks());
            this.liquidTicks = EmptyTickList.empty();
        }

    }

    public void packTicks(ServerLevel serverLevel) {
        if (this.blockTicks == EmptyTickList.empty()) {
            this.blockTicks = new ChunkTickList(Registry.BLOCK::getKey, serverLevel.getBlockTicks().fetchTicksInChunk(this.chunkPos, true, false), serverLevel.getGameTime());
            this.setUnsaved(true);
        }

        if (this.liquidTicks == EmptyTickList.empty()) {
            this.liquidTicks = new ChunkTickList(Registry.FLUID::getKey, serverLevel.getLiquidTicks().fetchTicksInChunk(this.chunkPos, true, false), serverLevel.getGameTime());
            this.setUnsaved(true);
        }

    }

    public ChunkStatus getStatus() {
        return ChunkStatus.FULL;
    }

    public ChunkHolder.FullChunkStatus getFullStatus() {
        return this.fullStatus == null ? ChunkHolder.FullChunkStatus.BORDER : (ChunkHolder.FullChunkStatus)this.fullStatus.get();
    }

    public void setFullStatus(Supplier<ChunkHolder.FullChunkStatus> supplier) {
        this.fullStatus = supplier;
    }

    public boolean isLightCorrect() {
        return this.isLightCorrect;
    }

    public void setLightCorrect(boolean bl) {
        this.isLightCorrect = bl;
        this.setUnsaved(true);
    }

    public static enum EntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }
}

