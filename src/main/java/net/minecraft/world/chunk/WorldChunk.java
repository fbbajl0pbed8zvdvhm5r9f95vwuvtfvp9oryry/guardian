package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.ChunkHolder;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.DebugChunkGenerator;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.EmptyTickList;
import net.minecraft.world.tick.ProtoTickList;
import net.minecraft.world.tick.TickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldChunk implements ChunkAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final WorldChunkSection EMPTY = null;
    private final WorldChunkSection[] sections = new WorldChunkSection[16];
    private final Biome[] biomes;
    private final Map<BlockPos, NbtCompound> pendingBlockEntities = Maps.newHashMap();
    private boolean loaded;
    private final World world;
    private final Map<HeightMap.Type, HeightMap> heightMaps = Maps.newEnumMap(HeightMap.Type.class);
    public final int chunkX;
    public final int chunkZ;
    private final UpgradeData upgradeData;
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final TypeInstanceMultiMap<Entity>[] entities;
    private final Map<String, StructureStart> structureStarts = Maps.newHashMap();
    private final Map<String, LongSet> structureReferences = Maps.newHashMap();
    private final ShortList[] postProcessing = new ShortList[16];
    private final TickList<Block> blockTicks;
    private final TickList<Fluid> fluidTicks;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private boolean dirty;
    private long inhabitedTime;
    private Supplier<ChunkHolder.C_75441385> f_96991779;
    private Consumer<WorldChunk> f_91239202;
    private final ChunkPos pos;
    private boolean updateHeightMaps;

    @Environment(EnvType.CLIENT)
    public WorldChunk(World world, int i, int j, Biome[] biomes) {
        this(world, i, j, biomes, UpgradeData.EMPTY, EmptyTickList.getInstance(), EmptyTickList.getInstance(), 0L, null);
    }

    public WorldChunk(
        World world,
        int i,
        int j,
        Biome[] biomes,
        UpgradeData upgradeData,
        TickList<Block> tickList,
        TickList<Fluid> tickList2,
        long l,
        @Nullable Consumer<WorldChunk> consumer
    ) {
        this(world, i, j, biomes, upgradeData, tickList, tickList2, l, null, consumer);
    }

    public WorldChunk(
        World world,
        int i,
        int j,
        Biome[] biomes,
        UpgradeData upgradeData,
        TickList<Block> tickList,
        TickList<Fluid> tickList2,
        long l,
        @Nullable WorldChunkSection[] worldChunkSections,
        @Nullable Consumer<WorldChunk> consumer
    ) {
        this.entities = new TypeInstanceMultiMap[16];
        this.world = world;
        this.chunkX = i;
        this.chunkZ = j;
        this.pos = new ChunkPos(i, j);
        this.upgradeData = upgradeData;

        for (HeightMap.Type type : HeightMap.Type.values()) {
            if (type.m_00067108()) {
                this.heightMaps.put(type, new HeightMap(this, type));
            }
        }

        for (int k = 0; k < this.entities.length; k++) {
            this.entities[k] = new TypeInstanceMultiMap<>(Entity.class);
        }

        this.biomes = biomes;
        this.blockTicks = tickList;
        this.fluidTicks = tickList2;
        this.inhabitedTime = l;
        this.f_91239202 = consumer;
        if (worldChunkSections != null) {
            if (this.sections.length == worldChunkSections.length) {
                System.arraycopy(worldChunkSections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", worldChunkSections.length, this.sections.length);
            }
        }
    }

    public WorldChunk(World world, ProtoChunk protoChunk, int i, int j) {
        this(
            world,
            i,
            j,
            protoChunk.getBiomes(),
            protoChunk.getUpgradeData(),
            protoChunk.getBlockTicks(),
            protoChunk.getFluidTicks(),
            protoChunk.getInhabitedTime(),
            null
        );

        for (int k = 0; k < this.sections.length; k++) {
            this.sections[k] = protoChunk.getSections()[k];
        }

        for (NbtCompound nbtCompound : protoChunk.getEntities()) {
            AnvilChunkStorage.loadEntity(nbtCompound, world, this);
        }

        for (BlockEntity blockEntity : protoChunk.getBlockEntities().values()) {
            this.addBlockEntity(blockEntity);
        }

        this.pendingBlockEntities.putAll(protoChunk.getPendingBlockEntities());

        for (int l = 0; l < protoChunk.getPostProcessing().length; l++) {
            this.postProcessing[l] = protoChunk.getPostProcessing()[l];
        }

        this.setStructures(protoChunk.getStructureStarts());
        this.setStructureReferences(protoChunk.getStructureReferences());

        for (Entry<HeightMap.Type, HeightMap> entry : protoChunk.getHeightMapTypes()) {
            if (entry.getKey().m_00067108()) {
                this.heightMaps.computeIfAbsent(entry.getKey(), type -> new HeightMap(this, type)).setRawData(entry.getValue().getRawData());
            }
        }

        this.dirty = true;
    }

    @Override
    public Set<BlockPos> getBlockEntityPositions() {
        Set<BlockPos> set = Sets.newHashSet(this.pendingBlockEntities.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    @Override
    public WorldChunkSection[] getSections() {
        return this.sections;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (this.world.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            BlockState blockState = null;
            if (j == 60) {
                blockState = Blocks.BARRIER.defaultState();
            }

            if (j == 70) {
                blockState = DebugChunkGenerator.getBlockState(i, k);
            }

            return blockState == null ? Blocks.AIR.defaultState() : blockState;
        } else {
            try {
                if (j >= 0 && j >> 4 < this.sections.length) {
                    WorldChunkSection worldChunkSection = this.sections[j >> 4];
                    if (worldChunkSection != EMPTY) {
                        return worldChunkSection.getBlockState(i & 15, j & 15, k & 15);
                    }
                }

                return Blocks.AIR.defaultState();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Getting block state");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
                crashReportCategory.add("Location", () -> CrashReportCategory.formatPosition(i, j, k));
                throw new CrashException(crashReport);
            }
        }
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.getFluidState(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public FluidState getFluidState(int i, int j, int k) {
        try {
            if (j >= 0 && j >> 4 < this.sections.length) {
                WorldChunkSection worldChunkSection = this.sections[j >> 4];
                if (worldChunkSection != EMPTY) {
                    return worldChunkSection.getFluidState(i & 15, j & 15, k & 15);
                }
            }

            return Fluids.EMPTY.defaultState();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Getting fluid state");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
            crashReportCategory.add("Location", () -> CrashReportCategory.formatPosition(i, j, k));
            throw new CrashException(crashReport);
        }
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        WorldChunkSection worldChunkSection = this.sections[j >> 4];
        if (worldChunkSection == EMPTY) {
            if (blockState.isAir()) {
                return null;
            }

            worldChunkSection = new WorldChunkSection(j >> 4 << 4);
            this.sections[j >> 4] = worldChunkSection;
        }

        boolean bl2 = worldChunkSection.isEmpty();
        BlockState blockState2 = worldChunkSection.setBlockState(i, j & 15, k, blockState);
        if (blockState2 == blockState) {
            return null;
        }

        Block block = blockState.getBlock();
        Block block2 = blockState2.getBlock();
        this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING).update(i, j, k, blockState);
        this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES).update(i, j, k, blockState);
        this.heightMaps.get(HeightMap.Type.OCEAN_FLOOR).update(i, j, k, blockState);
        this.heightMaps.get(HeightMap.Type.WORLD_SURFACE).update(i, j, k, blockState);
        boolean bl3 = worldChunkSection.isEmpty();
        if (bl2 != bl3) {
            this.world.getChunkSource().m_42492483().m_66981175(blockPos, bl3);
        }

        if (!this.world.isClient) {
            blockState2.onRemoved(this.world, blockPos, blockState, bl);
        } else if (block2 != block && block2 instanceof BlockEntityProvider) {
            this.world.removeBlockEntity(blockPos);
        }

        if (worldChunkSection.getBlockState(i, j & 15, k).getBlock() != block) {
            return null;
        }

        if (block2 instanceof BlockEntityProvider) {
            BlockEntity blockEntity = this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK);
            if (blockEntity != null) {
                blockEntity.clearBlockCache();
            }
        }

        if (!this.world.isClient) {
            blockState.onAdded(this.world, blockPos, blockState2);
        }

        if (block instanceof BlockEntityProvider) {
            BlockEntity blockEntity2 = this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK);
            if (blockEntity2 == null) {
                blockEntity2 = ((BlockEntityProvider)block).createBlockEntity(this.world);
                this.world.setBlockEntity(blockPos, blockEntity2);
            } else {
                blockEntity2.clearBlockCache();
            }
        }

        this.dirty = true;
        return blockState2;
    }

    @Nullable
    @Override
    public C_04050123 m_42073865() {
        return this.world.getChunkSource().m_42492483();
    }

    @Override
    public int getBlockLight(BlockPos blockPos) {
        return this.getBlockState(blockPos).getLight();
    }

    public int getLight(BlockPos blockPos, int i) {
        return this.m_78488376(blockPos, i, this.world.getDimension().hasSkyLight());
    }

    @Override
    public void addEntity(Entity entity) {
        this.lastSaveHadEntities = true;
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        if (i != this.chunkX || j != this.chunkZ) {
            LOGGER.warn("Wrong location! ({}, {}) should be ({}, {}), {}", i, j, this.chunkX, this.chunkZ, entity);
            entity.remove();
        }

        int k = MathHelper.floor(entity.y / 16.0);
        if (k < 0) {
            k = 0;
        }

        if (k >= this.entities.length) {
            k = this.entities.length - 1;
        }

        entity.inChunk = true;
        entity.chunkX = this.chunkX;
        entity.chunkY = k;
        entity.chunkZ = this.chunkZ;
        this.entities[k].add(entity);
    }

    @Override
    public void setHeightMap(HeightMap.Type type, long[] ls) {
        this.heightMaps.get(type).setRawData(ls);
    }

    public void removeEntity(Entity entity) {
        this.removeEntity(entity, entity.chunkY);
    }

    public void removeEntity(Entity entity, int i) {
        if (i < 0) {
            i = 0;
        }

        if (i >= this.entities.length) {
            i = this.entities.length - 1;
        }

        this.entities[i].remove(entity);
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        return this.heightMaps.get(type).get(i & 15, j & 15) - 1;
    }

    @Nullable
    private BlockEntity createBlockEntity(BlockPos blockPos) {
        BlockState blockState = this.getBlockState(blockPos);
        Block block = blockState.getBlock();
        return !block.hasBlockEntity() ? null : ((BlockEntityProvider)block).createBlockEntity(this.world);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        BlockEntity blockEntity = this.blockEntities.get(blockPos);
        if (blockEntity == null) {
            NbtCompound nbtCompound = this.pendingBlockEntities.remove(blockPos);
            if (nbtCompound != null) {
                BlockEntity blockEntity2 = this.loadBlockEntity(blockPos, nbtCompound);
                if (blockEntity2 != null) {
                    return blockEntity2;
                }
            }
        }

        if (blockEntity == null) {
            if (blockEntityCreationType == WorldChunk.BlockEntityCreationType.IMMEDIATE) {
                blockEntity = this.createBlockEntity(blockPos);
                this.world.setBlockEntity(blockPos, blockEntity);
            }
        } else if (blockEntity.isRemoved()) {
            this.blockEntities.remove(blockPos);
            return null;
        }

        return blockEntity;
    }

    public void addBlockEntity(BlockEntity blockEntity) {
        this.setBlockEntity(blockEntity.getPos(), blockEntity);
        if (this.loaded) {
            this.world.addBlockEntity(blockEntity);
        }
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        blockEntity.setWorld(this.world);
        blockEntity.setPos(blockPos);
        if (this.getBlockState(blockPos).getBlock() instanceof BlockEntityProvider) {
            if (this.blockEntities.containsKey(blockPos)) {
                this.blockEntities.get(blockPos).markRemoved();
            }

            blockEntity.cancelRemoval();
            this.blockEntities.put(blockPos.immutable(), blockEntity);
        }
    }

    @Override
    public void loadBlockEntity(NbtCompound nbtCompound) {
        this.pendingBlockEntities.put(new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z")), nbtCompound);
    }

    @Override
    public void removeBlockEntity(BlockPos blockPos) {
        if (this.loaded) {
            BlockEntity blockEntity = this.blockEntities.remove(blockPos);
            if (blockEntity != null) {
                blockEntity.markRemoved();
            }
        }
    }

    public void load() {
        if (this.f_91239202 != null) {
            this.f_91239202.accept(this);
            this.f_91239202 = null;
        }

        this.loaded = true;
        this.world.loadEntities(this.blockEntities.values());

        for (TypeInstanceMultiMap<Entity> typeInstanceMultiMap : this.entities) {
            this.world.loadEntities(typeInstanceMultiMap.stream().filter(entity -> !(entity instanceof PlayerEntity)));
        }
    }

    public void unload() {
        this.loaded = false;

        for (BlockEntity blockEntity : this.blockEntities.values()) {
            this.world.unloadBlockEntity(blockEntity);
        }

        for (TypeInstanceMultiMap<Entity> typeInstanceMultiMap : this.entities) {
            this.world.unloadEntities(typeInstanceMultiMap);
        }
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void getEntities(@Nullable Entity entity, Box box, List<Entity> list, Predicate<? super Entity> predicate) {
        int i = MathHelper.floor((box.minY - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxY + 2.0) / 16.0);
        i = MathHelper.clamp(i, 0, this.entities.length - 1);
        j = MathHelper.clamp(j, 0, this.entities.length - 1);

        for (int k = i; k <= j; k++) {
            if (!this.entities[k].isEmpty()) {
                for (Entity entity2 : this.entities[k]) {
                    if (entity2.getShape().intersects(box) && entity2 != entity) {
                        if (predicate == null || predicate.test(entity2)) {
                            list.add(entity2);
                        }

                        Entity[] entitys = entity2.getParts();
                        if (entitys != null) {
                            for (Entity entity3 : entitys) {
                                entity2 = entity3;
                                if (entity2 != entity && entity2.getShape().intersects(box) && (predicate == null || predicate.test(entity2))) {
                                    list.add(entity2);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public <T extends Entity> void getEntitiesOfType(Class<? extends T> class_, Box box, List<T> list, @Nullable Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minY - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxY + 2.0) / 16.0);
        i = MathHelper.clamp(i, 0, this.entities.length - 1);
        j = MathHelper.clamp(j, 0, this.entities.length - 1);

        for (int k = i; k <= j; k++) {
            for (T entity : this.entities[k].findOrThrow(class_)) {
                if (entity.getShape().intersects(box) && (predicate == null || predicate.test(entity))) {
                    list.add(entity);
                }
            }
        }
    }

    public boolean isEmpty() {
        return false;
    }

    @Override
    public ChunkPos getPos() {
        return this.pos;
    }

    public boolean isEmpty(int i, int j) {
        if (i < 0) {
            i = 0;
        }

        if (j >= 256) {
            j = 255;
        }

        for (int k = i; k <= j; k += 16) {
            WorldChunkSection worldChunkSection = this.sections[k >> 4];
            if (worldChunkSection != EMPTY && !worldChunkSection.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public void update(PacketByteBuf packetByteBuf, NbtCompound nbtCompound, int i, boolean bl) {
        if (bl) {
            this.blockEntities.clear();
        } else {
            Iterator<BlockPos> iterator = this.blockEntities.keySet().iterator();

            while (iterator.hasNext()) {
                BlockPos blockPos = iterator.next();
                int j = blockPos.getY() >> 4;
                if ((i & 1 << j) != 0) {
                    iterator.remove();
                }
            }
        }

        for (int k = 0; k < this.sections.length; k++) {
            WorldChunkSection worldChunkSection = this.sections[k];
            if ((i & 1 << k) == 0) {
                if (bl && worldChunkSection != EMPTY) {
                    this.sections[k] = EMPTY;
                }
            } else {
                if (worldChunkSection == EMPTY) {
                    worldChunkSection = new WorldChunkSection(k << 4);
                    this.sections[k] = worldChunkSection;
                }

                worldChunkSection.m_29406691(packetByteBuf);
            }
        }

        if (bl) {
            for (int l = 0; l < this.biomes.length; l++) {
                this.biomes[l] = Registry.BIOME.get(packetByteBuf.readInt());
            }
        }

        for (HeightMap.Type type : HeightMap.Type.values()) {
            String string = type.getId();
            if (nbtCompound.contains(string, 12)) {
                this.setHeightMap(type, nbtCompound.getLongArray(string));
            }
        }

        for (BlockEntity blockEntity : this.blockEntities.values()) {
            blockEntity.clearBlockCache();
        }
    }

    public Biome getBiome(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getZ() & 15;
        return this.biomes[j << 4 | i];
    }

    @Override
    public Biome[] getBiomes() {
        return this.biomes;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public World getWorld() {
        return this.world;
    }

    @Environment(EnvType.CLIENT)
    public void setLoaded(boolean bl) {
        this.loaded = bl;
    }

    @Override
    public Collection<Entry<HeightMap.Type, HeightMap>> getHeightMapTypes() {
        return Collections.unmodifiableSet(this.heightMaps.entrySet());
    }

    @Override
    public HeightMap getHeightMap(HeightMap.Type type) {
        return this.heightMaps.get(type);
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public TypeInstanceMultiMap<Entity>[] getEntities() {
        return this.entities;
    }

    @Override
    public NbtCompound getPendingBlockEntity(BlockPos blockPos) {
        return this.pendingBlockEntities.get(blockPos);
    }

    @Override
    public Stream<BlockPos> getLights() {
        return StreamSupport.stream(
                BlockPos.Mutable.iterateRegion(this.chunkX << 4, 0, this.chunkZ << 4, (this.chunkX + 1 << 4) - 1, 255, (this.chunkZ + 1 << 4) - 1)
                    .spliterator(),
                false
            )
            .filter(blockPos -> this.getBlockState(blockPos).getLight() != 0);
    }

    @Override
    public TickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override
    public TickList<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override
    public void setDirty(boolean bl) {
        this.dirty = bl;
    }

    @Override
    public boolean isDirty() {
        return this.dirty || this.lastSaveHadEntities && this.world.getTime() != this.lastSaveTime;
    }

    public void setHasEntities(boolean bl) {
        this.lastSaveHadEntities = bl;
    }

    @Override
    public void setLastSaveTime(long l) {
        this.lastSaveTime = l;
    }

    @Nullable
    @Override
    public StructureStart getStructureStart(String string) {
        return this.structureStarts.get(string);
    }

    @Override
    public void setStructureStart(String string, StructureStart structureStart) {
        this.structureStarts.put(string, structureStart);
    }

    @Override
    public Map<String, StructureStart> getStructureStarts() {
        return this.structureStarts;
    }

    @Override
    public void setStructures(Map<String, StructureStart> map) {
        this.structureStarts.clear();
        this.structureStarts.putAll(map);
    }

    @Override
    public LongSet getStructureReferences(String string) {
        return this.structureReferences.computeIfAbsent(string, stringx -> new LongOpenHashSet());
    }

    @Override
    public void addStructureReference(String string, long l) {
        this.structureReferences.computeIfAbsent(string, stringx -> new LongOpenHashSet()).add(l);
    }

    @Override
    public Map<String, LongSet> getStructureReferences() {
        return this.structureReferences;
    }

    @Override
    public void setStructureReferences(Map<String, LongSet> map) {
        this.structureReferences.clear();
        this.structureReferences.putAll(map);
    }

    @Override
    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    @Override
    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    public void doPostProcessing() {
        ChunkPos chunkPos = this.getPos();

        for (int i = 0; i < this.postProcessing.length; i++) {
            if (this.postProcessing[i] != null) {
                for (Short short_ : this.postProcessing[i]) {
                    BlockPos blockPos = ProtoChunk.unpackBlockPos(short_, i, chunkPos);
                    BlockState blockState = this.getBlockState(blockPos);
                    BlockState blockState2 = Block.updateFromNeighborShapes(blockState, this.world, blockPos);
                    this.world.setBlockState(blockPos, blockState2, 20);
                }

                this.postProcessing[i].clear();
            }
        }

        if (this.blockTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.blockTicks).copyInto(this.world.getBlockTicks(), blockPosx -> this.getBlockState(blockPosx).getBlock());
        }

        if (this.fluidTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.fluidTicks).copyInto(this.world.getFluidTicks(), blockPosx -> this.getFluidState(blockPosx).getFluid());
        }

        for (BlockPos blockPos2 : new HashSet<>(this.pendingBlockEntities.keySet())) {
            this.getBlockEntity(blockPos2);
        }

        this.pendingBlockEntities.clear();
        this.upgradeData.upgrade(this);
    }

    @Nullable
    private BlockEntity loadBlockEntity(BlockPos blockPos, NbtCompound nbtCompound) {
        BlockEntity blockEntity;
        if ("DUMMY".equals(nbtCompound.getString("id"))) {
            Block block = this.getBlockState(blockPos).getBlock();
            if (block instanceof BlockEntityProvider) {
                blockEntity = ((BlockEntityProvider)block).createBlockEntity(this.world);
            } else {
                blockEntity = null;
                LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", blockPos, this.getBlockState(blockPos));
            }
        } else {
            blockEntity = BlockEntity.fromNbt(nbtCompound);
        }

        if (blockEntity != null) {
            blockEntity.setPos(blockPos);
            this.addBlockEntity(blockEntity);
        } else {
            LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", this.getBlockState(blockPos), blockPos);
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

    @Override
    public ChunkStatus getStatus() {
        return ChunkStatus.FULL_CHUNK;
    }

    public ChunkHolder.C_75441385 m_90749287() {
        return this.f_96991779 == null ? ChunkHolder.C_75441385.BORDER : this.f_96991779.get();
    }

    public void m_26577299(Supplier<ChunkHolder.C_75441385> supplier) {
        this.f_96991779 = supplier;
    }

    @Override
    public void setSource(ChunkSource chunkSource) {
    }

    @Override
    public boolean updatesHeightMaps() {
        return this.updateHeightMaps;
    }

    @Override
    public void setUpdateHeightMaps(boolean bl) {
        this.updateHeightMaps = bl;
    }

    public enum BlockEntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }
}

