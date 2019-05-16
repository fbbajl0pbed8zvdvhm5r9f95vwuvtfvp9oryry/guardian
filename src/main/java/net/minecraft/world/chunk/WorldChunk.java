package net.minecraft.world.chunk;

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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_42543738;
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
    private final UpgradeData upgradeData;
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final TypeInstanceMultiMap<Entity>[] entities;
    private final Map<String, StructureStart> structureStarts = Maps.newHashMap();
    private final Map<String, LongSet> structureReferences = Maps.newHashMap();
    private final ShortList[] postProcessing = new ShortList[16];
    private TickList<Block> blockTicks;
    private TickList<Fluid> fluidTicks;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private volatile boolean dirty;
    private long inhabitedTime;
    @Nullable
    private Supplier<ChunkHolder.C_75441385> f_96991779;
    @Nullable
    private Consumer<WorldChunk> f_91239202;
    private final ChunkPos pos;
    private volatile boolean updateHeightMaps;

    public WorldChunk(World world, ChunkPos chunkPos, Biome[] biomes) {
        this(world, chunkPos, biomes, UpgradeData.EMPTY, EmptyTickList.getInstance(), EmptyTickList.getInstance(), 0L, null, null);
    }

    public WorldChunk(
        World world,
        ChunkPos chunkPos,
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
        this.pos = chunkPos;
        this.upgradeData = upgradeData;

        for (HeightMap.Type type : HeightMap.Type.values()) {
            if (ChunkStatus.FULL_CHUNK.updateHeightMaps().contains(type)) {
                this.heightMaps.put(type, new HeightMap(this, type));
            }
        }

        for (int i = 0; i < this.entities.length; i++) {
            this.entities[i] = new TypeInstanceMultiMap<>(Entity.class);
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

    public WorldChunk(World world, ProtoChunk protoChunk) {
        this(
            world,
            protoChunk.getPos(),
            protoChunk.getBiomes(),
            protoChunk.getUpgradeData(),
            protoChunk.getBlockTicks(),
            protoChunk.getFluidTicks(),
            protoChunk.getInhabitedTime(),
            protoChunk.getSections(),
            null
        );

        for (NbtCompound nbtCompound : protoChunk.getEntities()) {
            EntityType.m_55077533(nbtCompound, world, entity -> {
                this.addEntity(entity);
                return entity;
            });
        }

        for (BlockEntity blockEntity : protoChunk.getBlockEntities().values()) {
            this.addBlockEntity(blockEntity);
        }

        this.pendingBlockEntities.putAll(protoChunk.getPendingBlockEntities());

        for (int i = 0; i < protoChunk.getPostProcessing().length; i++) {
            this.postProcessing[i] = protoChunk.getPostProcessing()[i];
        }

        this.setStructures(protoChunk.getStructureStarts());
        this.setStructureReferences(protoChunk.getStructureReferences());

        for (Entry<HeightMap.Type, HeightMap> entry : protoChunk.getHeightMapTypes()) {
            if (ChunkStatus.FULL_CHUNK.updateHeightMaps().contains(entry.getKey())) {
                this.getHeightMap(entry.getKey()).setRawData(entry.getValue().getRawData());
            }
        }

        this.setUpdateHeightMaps(protoChunk.updatesHeightMaps());
        this.dirty = true;
    }

    @Override
    public HeightMap getHeightMap(HeightMap.Type type) {
        return this.heightMaps.computeIfAbsent(type, typex -> new HeightMap(this, typex));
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
                    if (!WorldChunkSection.m_16309603(worldChunkSection)) {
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
                if (!WorldChunkSection.m_16309603(worldChunkSection)) {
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
        BlockState blockState2 = worldChunkSection.m_35240085(i, j & 15, k, blockState);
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
            blockState.onAdded(this.world, blockPos, blockState2, bl);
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

    public int getLight(BlockPos blockPos, int i) {
        return this.m_78488376(blockPos, i, this.world.getDimension().hasSkyLight());
    }

    @Override
    public void addEntity(Entity entity) {
        this.lastSaveHadEntities = true;
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        if (i != this.pos.x || j != this.pos.z) {
            LOGGER.warn("Wrong location! ({}, {}) should be ({}, {}), {}", i, j, this.pos.x, this.pos.z, entity);
            entity.removed = true;
        }

        int k = MathHelper.floor(entity.y / 16.0);
        if (k < 0) {
            k = 0;
        }

        if (k >= this.entities.length) {
            k = this.entities.length - 1;
        }

        entity.inChunk = true;
        entity.chunkX = this.pos.x;
        entity.chunkY = k;
        entity.chunkZ = this.pos.z;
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
        if (this.loaded || this.world.isClient()) {
            this.world.setBlockEntity(blockEntity.getPos(), blockEntity);
        }
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        if (this.getBlockState(blockPos).getBlock() instanceof BlockEntityProvider) {
            blockEntity.setWorld(this.world);
            blockEntity.setPos(blockPos);
            blockEntity.cancelRemoval();
            BlockEntity blockEntity2 = this.blockEntities.put(blockPos.immutable(), blockEntity);
            if (blockEntity2 != null && blockEntity2 != blockEntity) {
                blockEntity2.markRemoved();
            }
        }
    }

    @Override
    public void loadBlockEntity(NbtCompound nbtCompound) {
        this.pendingBlockEntities.put(new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z")), nbtCompound);
    }

    @Nullable
    @Override
    public NbtCompound m_78857524(BlockPos blockPos) {
        BlockEntity blockEntity = this.getBlockEntity(blockPos);
        if (blockEntity != null && !blockEntity.isRemoved()) {
            NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
            nbtCompound.putBoolean("keepPacked", false);
            return nbtCompound;
        }

        NbtCompound nbtCompound2 = this.pendingBlockEntities.get(blockPos);
        if (nbtCompound2 != null) {
            nbtCompound2 = nbtCompound2.copy();
            nbtCompound2.putBoolean("keepPacked", true);
        }

        return nbtCompound2;
    }

    @Override
    public void removeBlockEntity(BlockPos blockPos) {
        if (this.loaded || this.world.isClient()) {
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
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void getEntities(@Nullable Entity entity, Box box, List<Entity> list, @Nullable Predicate<? super Entity> predicate) {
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

                        if (entity2 instanceof EnderDragonEntity) {
                            for (EnderDragonPart enderDragonPart : ((EnderDragonEntity)entity2).m_65445817()) {
                                if (enderDragonPart != entity
                                    && enderDragonPart.getShape().intersects(box)
                                    && (predicate == null || predicate.test(enderDragonPart))) {
                                    list.add(enderDragonPart);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void m_68196289(@Nullable EntityType<?> entityType, Box box, List<Entity> list, Predicate<? super Entity> predicate) {
        int i = MathHelper.floor((box.minY - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxY + 2.0) / 16.0);
        i = MathHelper.clamp(i, 0, this.entities.length - 1);
        j = MathHelper.clamp(j, 0, this.entities.length - 1);

        for (int k = i; k <= j; k++) {
            for (Entity entity : this.entities[k].findOrThrow(Entity.class)) {
                if ((entityType == null || entity.getType() == entityType) && entity.getShape().intersects(box) && predicate.test(entity)) {
                    list.add(entity);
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

    @Environment(EnvType.CLIENT)
    public void update(PacketByteBuf packetByteBuf, NbtCompound nbtCompound, int i, boolean bl) {
        Predicate<BlockPos> predicate = bl ? blockPos -> true : blockPos -> (i & 1 << (blockPos.getY() >> 4)) != 0;
        Sets.newHashSet(this.blockEntities.keySet()).stream().filter(predicate).forEach(this.world::removeBlockEntity);

        for (int j = 0; j < this.sections.length; j++) {
            WorldChunkSection worldChunkSection = this.sections[j];
            if ((i & 1 << j) == 0) {
                if (bl && worldChunkSection != EMPTY) {
                    this.sections[j] = EMPTY;
                }
            } else {
                if (worldChunkSection == EMPTY) {
                    worldChunkSection = new WorldChunkSection(j << 4);
                    this.sections[j] = worldChunkSection;
                }

                worldChunkSection.m_29406691(packetByteBuf);
            }
        }

        if (bl) {
            for (int k = 0; k < this.biomes.length; k++) {
                this.biomes[k] = Registry.BIOME.get(packetByteBuf.readInt());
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

    @Override
    public Biome[] getBiomes() {
        return this.biomes;
    }

    public void setLoaded(boolean bl) {
        this.loaded = bl;
    }

    public World getWorld() {
        return this.world;
    }

    @Override
    public Collection<Entry<HeightMap.Type, HeightMap>> getHeightMapTypes() {
        return Collections.unmodifiableSet(this.heightMaps.entrySet());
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
                BlockPos.iterateRegion(this.pos.getMinBlockPosX(), 0, this.pos.getMinBlockPosZ(), this.pos.getMaxBlockPosX(), 255, this.pos.getMaxBlockPosZ())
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

        this.m_22159277();

        for (BlockPos blockPos2 : Sets.newHashSet(this.pendingBlockEntities.keySet())) {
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

    public void m_22159277() {
        if (this.blockTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.blockTicks).copyInto(this.world.getBlockTicks(), blockPos -> this.getBlockState(blockPos).getBlock());
            this.blockTicks = EmptyTickList.getInstance();
        } else if (this.blockTicks instanceof C_42543738) {
            this.world.getBlockTicks().m_27960277(((C_42543738)this.blockTicks).m_19005249());
            this.blockTicks = EmptyTickList.getInstance();
        }

        if (this.fluidTicks instanceof ProtoTickList) {
            ((ProtoTickList)this.fluidTicks).copyInto(this.world.getFluidTicks(), blockPos -> this.getFluidState(blockPos).getFluid());
            this.fluidTicks = EmptyTickList.getInstance();
        } else if (this.fluidTicks instanceof C_42543738) {
            this.world.getFluidTicks().m_27960277(((C_42543738)this.fluidTicks).m_19005249());
            this.fluidTicks = EmptyTickList.getInstance();
        }
    }

    public void m_02165610(ServerWorld serverWorld) {
        if (this.blockTicks == EmptyTickList.getInstance()) {
            this.blockTicks = new C_42543738<>(Registry.BLOCK::getKey, serverWorld.getBlockTicks().getScheduledTicks(this.pos, true, false));
            this.setDirty(true);
        }

        if (this.fluidTicks == EmptyTickList.getInstance()) {
            this.fluidTicks = new C_42543738<>(Registry.FLUID::getKey, serverWorld.getFluidTicks().getScheduledTicks(this.pos, true, false));
            this.setDirty(true);
        }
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
    public void m_29946706(C_04050123 c_04050123) {
    }

    @Override
    public boolean updatesHeightMaps() {
        return this.updateHeightMaps;
    }

    @Override
    public void setUpdateHeightMaps(boolean bl) {
        this.updateHeightMaps = bl;
        this.setDirty(true);
    }

    public enum BlockEntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }
}

