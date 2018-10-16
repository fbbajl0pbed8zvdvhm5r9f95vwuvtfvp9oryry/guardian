package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.BitSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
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
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.gen.GenerationStep;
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
    private final boolean[] recheckGap = new boolean[256];
    private final Map<BlockPos, NbtCompound> pendingBlockEntities = Maps.newHashMap();
    private boolean loaded;
    private final World world;
    private final Map<HeightMap.Type, HeightMap> heightMaps = Maps.newEnumMap(HeightMap.Type.class);
    public final int chunkX;
    public final int chunkZ;
    private boolean recheckGaps;
    private final UpgradeData upgradeData;
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final TypeInstanceMultiMap<Entity>[] entities;
    private final Map<String, StructureStart> structureStarts = Maps.newHashMap();
    private final Map<String, LongSet> structureReferences = Maps.newHashMap();
    private final ShortList[] postProcessing = new ShortList[16];
    private final TickList<Block> blockTicks;
    private final TickList<Fluid> fluidTicks;
    private boolean hasTicked;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private boolean dirty;
    private int lowestHeight;
    private long inhabitedTime;
    private int nextBorderLightCheck = 4096;
    private final ConcurrentLinkedQueue<BlockPos> blockEntitiesToCreate = Queues.newConcurrentLinkedQueue();
    private ChunkStatus status = ChunkStatus.EMPTY;
    private int neighbors;
    private final AtomicInteger tasks = new AtomicInteger();
    private final ChunkPos pos;

    @Environment(EnvType.CLIENT)
    public WorldChunk(World world, int i, int j, Biome[] biomes) {
        this(world, i, j, biomes, UpgradeData.EMPTY, EmptyTickList.getInstance(), EmptyTickList.getInstance(), 0L);
    }

    public WorldChunk(World world, int i, int j, Biome[] biomes, UpgradeData upgradeData, TickList<Block> tickList, TickList<Fluid> tickList2, long l) {
        this.entities = new TypeInstanceMultiMap[16];
        this.world = world;
        this.chunkX = i;
        this.chunkZ = j;
        this.pos = new ChunkPos(i, j);
        this.upgradeData = upgradeData;

        for (HeightMap.Type type : HeightMap.Type.values()) {
            if (type.getUsage() == HeightMap.Usage.LIVE_WORLD) {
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
            protoChunk.getInhabitedTime()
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

        this.setStructureStarts(protoChunk.getStructureStarts());
        this.setStructureReferences(protoChunk.getStructureReferences());

        for (HeightMap.Type type : protoChunk.getHeightMapTypes()) {
            if (type.getUsage() == HeightMap.Usage.LIVE_WORLD) {
                this.heightMaps.computeIfAbsent(type, typex -> new HeightMap(this, typex)).setRawData(protoChunk.getHeightMap(type).getRawData());
            }
        }

        this.dirty = true;
        this.setStatus(ChunkStatus.FULL_CHUNK);
    }

    public Set<BlockPos> getBlockEntityPositions() {
        Set<BlockPos> set = Sets.newHashSet(this.pendingBlockEntities.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    public boolean isAt(int i, int j) {
        return i == this.chunkX && j == this.chunkZ;
    }

    @Override
    public WorldChunkSection[] getSections() {
        return this.sections;
    }

    public void populateHeightMap() {
        int i = this.getHighestSectionOffset();
        this.lowestHeight = Integer.MAX_VALUE;

        for (HeightMap heightMap : this.heightMaps.values()) {
            heightMap.populate();
        }

        for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
                if (this.world.dimension.hasSkyLight()) {
                    int l = 15;
                    int m = i + 16 - 1;

                    while (true) {
                        int n = this.getOpacity(j, m, k);
                        if (n == 0 && l != 15) {
                            n = 1;
                        }

                        l -= n;
                        if (l > 0) {
                            WorldChunkSection worldChunkSection = this.sections[m >> 4];
                            if (worldChunkSection != EMPTY) {
                                worldChunkSection.setSkyLight(j, m & 15, k, l);
                                this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + j, m, (this.chunkZ << 4) + k));
                            }
                        }

                        if (--m <= 0 || l <= 0) {
                            break;
                        }
                    }
                }
            }
        }

        this.dirty = true;
    }

    @Environment(EnvType.CLIENT)
    protected void populateHeightMapOnly() {
        for (HeightMap heightMap : this.heightMaps.values()) {
            heightMap.populate();
        }

        this.dirty = true;
    }

    private void recheckGap(int i, int j) {
        this.recheckGap[i + j * 16] = true;
        this.recheckGaps = true;
    }

    private void lightGaps(boolean bl) {
        this.world.profiler.push("recheckGaps");
        if (this.world.isAreaLoaded(new BlockPos(this.chunkX * 16 + 8, 0, this.chunkZ * 16 + 8), 16)) {
            for (int i = 0; i < 16; i++) {
                for (int j = 0; j < 16; j++) {
                    if (this.recheckGap[i + j * 16]) {
                        this.recheckGap[i + j * 16] = false;
                        int k = this.getHeight(HeightMap.Type.LIGHT_BLOCKING, i, j);
                        int l = this.chunkX * 16 + i;
                        int m = this.chunkZ * 16 + j;
                        int n = Integer.MAX_VALUE;

                        for (Direction direction : Direction.Plane.HORIZONTAL) {
                            n = Math.min(n, this.world.getLowestHeight(l + direction.getOffsetX(), m + direction.getOffsetZ()));
                        }

                        this.lightGap(l, m, n);

                        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                            this.lightGap(l + direction2.getOffsetX(), m + direction2.getOffsetZ(), k);
                        }

                        if (bl) {
                            this.world.profiler.pop();
                            return;
                        }
                    }
                }
            }

            this.recheckGaps = false;
        }

        this.world.profiler.pop();
    }

    private void lightGap(int i, int j, int k) {
        int l = this.world.getHeight(HeightMap.Type.MOTION_BLOCKING, new BlockPos(i, 0, j)).getY();
        if (l > k) {
            this.updateSkyLight(i, j, k, l + 1);
        } else if (l < k) {
            this.updateSkyLight(i, j, l, k + 1);
        }
    }

    private void updateSkyLight(int i, int j, int k, int l) {
        if (l > k && this.world.isAreaLoaded(new BlockPos(i, 0, j), 16)) {
            for (int m = k; m < l; m++) {
                this.world.updateLight(LightType.SKY, new BlockPos(i, m, j));
            }

            this.dirty = true;
        }
    }

    private void updateHeightMap(int i, int j, int k, BlockState blockState) {
        HeightMap heightMap = this.heightMaps.get(HeightMap.Type.LIGHT_BLOCKING);
        int l = heightMap.get(i & 15, k & 15) & 0xFF;
        if (heightMap.update(i, j, k, blockState)) {
            int m = heightMap.get(i & 15, k & 15);
            int n = this.chunkX * 16 + i;
            int o = this.chunkZ * 16 + k;
            this.world.onHeightMapChanged(n, o, m, l);
            if (this.world.dimension.hasSkyLight()) {
                int p = Math.min(l, m);
                int q = Math.max(l, m);
                int r = m < l ? 15 : 0;

                for (int s = p; s < q; s++) {
                    WorldChunkSection worldChunkSection = this.sections[s >> 4];
                    if (worldChunkSection != EMPTY) {
                        worldChunkSection.setSkyLight(i, s & 15, k, r);
                        this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + i, s, (this.chunkZ << 4) + k));
                    }
                }

                int t = 15;

                while (m > 0 && t > 0) {
                    int u = this.getOpacity(i, --m, k);
                    u = u == 0 ? 1 : u;
                    t -= u;
                    t = Math.max(0, t);
                    WorldChunkSection worldChunkSection2 = this.sections[m >> 4];
                    if (worldChunkSection2 != EMPTY) {
                        worldChunkSection2.setSkyLight(i, m & 15, k, t);
                    }
                }
            }

            if (m < this.lowestHeight) {
                this.lowestHeight = m;
            }

            if (this.world.dimension.hasSkyLight()) {
                int v = heightMap.get(i & 15, k & 15);
                int w = Math.min(l, v);
                int x = Math.max(l, v);

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    this.updateSkyLight(n + direction.getOffsetX(), o + direction.getOffsetZ(), w, x);
                }

                this.updateSkyLight(n, o, w, x);
            }

            this.dirty = true;
        }
    }

    private int getOpacity(int i, int j, int k) {
        return this.getBlockState(i, j, k).getOpacity(this.world, new BlockPos(i, j, k));
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.getBlockState(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public BlockState getBlockState(int i, int j, int k) {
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
        int l = this.heightMaps.get(HeightMap.Type.LIGHT_BLOCKING).get(i, k);
        BlockState blockState2 = this.getBlockState(blockPos);
        if (blockState2 == blockState) {
            return null;
        }

        Block block = blockState.getBlock();
        Block block2 = blockState2.getBlock();
        WorldChunkSection worldChunkSection = this.sections[j >> 4];
        boolean bl2 = false;
        if (worldChunkSection == EMPTY) {
            if (blockState.isAir()) {
                return null;
            }

            worldChunkSection = new WorldChunkSection(j >> 4 << 4, this.world.dimension.hasSkyLight());
            this.sections[j >> 4] = worldChunkSection;
            bl2 = j >= l;
        }

        worldChunkSection.setBlockState(i, j & 15, k, blockState);
        this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING).update(i, j, k, blockState);
        this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES).update(i, j, k, blockState);
        this.heightMaps.get(HeightMap.Type.OCEAN_FLOOR).update(i, j, k, blockState);
        this.heightMaps.get(HeightMap.Type.WORLD_SURFACE).update(i, j, k, blockState);
        if (!this.world.isClient) {
            blockState2.onRemoved(this.world, blockPos, blockState, bl);
        } else if (block2 != block && block2 instanceof BlockEntityProvider) {
            this.world.removeBlockEntity(blockPos);
        }

        if (worldChunkSection.getBlockState(i, j & 15, k).getBlock() != block) {
            return null;
        }

        if (bl2) {
            this.populateHeightMap();
        } else {
            int m = blockState.getOpacity(this.world, blockPos);
            int n = blockState2.getOpacity(this.world, blockPos);
            this.updateHeightMap(i, j, k, blockState);
            if (m != n && (m < n || this.getLight(LightType.SKY, blockPos) > 0 || this.getLight(LightType.BLOCK, blockPos) > 0)) {
                this.recheckGap(i, k);
            }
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

    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.getLight(lightType, blockPos, this.world.getDimension().hasSkyLight());
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos, boolean bl) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        int l = j >> 4;
        if (l >= 0 && l <= this.sections.length - 1) {
            WorldChunkSection worldChunkSection = this.sections[l];
            if (worldChunkSection == EMPTY) {
                return this.hasSkyAccess(blockPos) ? lightType.defaultValue : 0;
            } else if (lightType == LightType.SKY) {
                return !bl ? 0 : worldChunkSection.getSkyLight(i, j & 15, k);
            } else {
                return lightType == LightType.BLOCK ? worldChunkSection.getBlockLight(i, j & 15, k) : lightType.defaultValue;
            }
        } else {
            return (lightType != LightType.SKY || !bl) && lightType != LightType.BLOCK ? 0 : lightType.defaultValue;
        }
    }

    public void setLight(LightType lightType, BlockPos blockPos, int i) {
        this.setLight(lightType, this.world.getDimension().hasSkyLight(), blockPos, i);
    }

    @Override
    public void setLight(LightType lightType, boolean bl, BlockPos blockPos, int i) {
        int j = blockPos.getX() & 15;
        int k = blockPos.getY();
        int l = blockPos.getZ() & 15;
        int m = k >> 4;
        if (m < 16 && m >= 0) {
            WorldChunkSection worldChunkSection = this.sections[m];
            if (worldChunkSection == EMPTY) {
                if (i == lightType.defaultValue) {
                    return;
                }

                worldChunkSection = new WorldChunkSection(m << 4, bl);
                this.sections[m] = worldChunkSection;
                this.populateHeightMap();
            }

            if (lightType == LightType.SKY) {
                if (this.world.dimension.hasSkyLight()) {
                    worldChunkSection.setSkyLight(j, k & 15, l, i);
                }
            } else if (lightType == LightType.BLOCK) {
                worldChunkSection.setBlockLight(j, k & 15, l, i);
            }

            this.dirty = true;
        }
    }

    public int getLight(BlockPos blockPos, int i) {
        return this.getLight(blockPos, i, this.world.getDimension().hasSkyLight());
    }

    @Override
    public int getLight(BlockPos blockPos, int i, boolean bl) {
        int j = blockPos.getX() & 15;
        int k = blockPos.getY();
        int l = blockPos.getZ() & 15;
        int m = k >> 4;
        if (m >= 0 && m <= this.sections.length - 1) {
            WorldChunkSection worldChunkSection = this.sections[m];
            if (worldChunkSection != EMPTY) {
                int n = bl ? worldChunkSection.getSkyLight(j, k & 15, l) : 0;
                n -= i;
                int o = worldChunkSection.getBlockLight(j, k & 15, l);
                if (o > n) {
                    n = o;
                }

                return n;
            } else {
                return bl && i < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - i : 0;
            }
        } else {
            return 0;
        }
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
    public boolean hasSkyAccess(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        return j >= this.heightMaps.get(HeightMap.Type.LIGHT_BLOCKING).get(i, k);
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
            } else if (blockEntityCreationType == WorldChunk.BlockEntityCreationType.QUEUED) {
                this.blockEntitiesToCreate.add(blockPos);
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
            this.blockEntities.put(blockPos, blockEntity);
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
            for (T entity : this.entities[k].find(class_)) {
                if (entity.getShape().intersects(box) && (predicate == null || predicate.test(entity))) {
                    list.add(entity);
                }
            }
        }
    }

    public boolean shouldSave(boolean bl) {
        if (bl) {
            if (this.lastSaveHadEntities && this.world.getTime() != this.lastSaveTime || this.dirty) {
                return true;
            }
        } else if (this.lastSaveHadEntities && this.world.getTime() >= this.lastSaveTime + 600L) {
            return true;
        }

        return this.dirty;
    }

    public boolean isEmpty() {
        return false;
    }

    public void tick(boolean bl) {
        if (this.recheckGaps && this.world.dimension.hasSkyLight() && !bl) {
            this.lightGaps(this.world.isClient);
        }

        this.hasTicked = true;

        while (!this.blockEntitiesToCreate.isEmpty()) {
            BlockPos blockPos = this.blockEntitiesToCreate.poll();
            if (this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK) == null && this.getBlockState(blockPos).getBlock().hasBlockEntity()) {
                BlockEntity blockEntity = this.createBlockEntity(blockPos);
                this.world.setBlockEntity(blockPos, blockEntity);
                this.world.notifyRegionChanged(blockPos, blockPos);
            }
        }
    }

    public boolean isPopulated() {
        return this.status.isAtLeast(ChunkStatus.POST_PROCESSED);
    }

    public boolean hasTicked() {
        return this.hasTicked;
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

    public void setSections(WorldChunkSection[] worldChunkSections) {
        if (this.sections.length != worldChunkSections.length) {
            LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", worldChunkSections.length, this.sections.length);
        } else {
            System.arraycopy(worldChunkSections, 0, this.sections, 0, this.sections.length);
        }
    }

    public Biome getBiome(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getZ() & 15;
        return this.biomes[j << 4 | i];
    }

    @Environment(EnvType.CLIENT)
    public void update(PacketByteBuf packetByteBuf, int i, boolean bl) {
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

        boolean bl2 = this.world.dimension.hasSkyLight();

        for (int k = 0; k < this.sections.length; k++) {
            WorldChunkSection worldChunkSection = this.sections[k];
            if ((i & 1 << k) == 0) {
                if (bl && worldChunkSection != EMPTY) {
                    this.sections[k] = EMPTY;
                }
            } else {
                if (worldChunkSection == EMPTY) {
                    worldChunkSection = new WorldChunkSection(k << 4, bl2);
                    this.sections[k] = worldChunkSection;
                }

                worldChunkSection.getBlockStateStorage().read(packetByteBuf);
                packetByteBuf.readBytes(worldChunkSection.getBlockLightStorage().getData());
                if (bl2) {
                    packetByteBuf.readBytes(worldChunkSection.getSkyLightStorage().getData());
                }
            }
        }

        if (bl) {
            for (int l = 0; l < this.biomes.length; l++) {
                this.biomes[l] = Registry.BIOME.get(packetByteBuf.readInt());
            }
        }

        for (int m = 0; m < this.sections.length; m++) {
            if (this.sections[m] != EMPTY && (i & 1 << m) != 0) {
                this.sections[m].validateBlockCounters();
            }
        }

        this.populateHeightMapOnly();

        for (BlockEntity blockEntity : this.blockEntities.values()) {
            blockEntity.clearBlockCache();
        }
    }

    @Override
    public Biome[] getBiomes() {
        return this.biomes;
    }

    public void checkBorderLight() {
        if (this.nextBorderLightCheck < 4096) {
            BlockPos blockPos = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);

            for (int i = 0; i < 8; i++) {
                if (this.nextBorderLightCheck >= 4096) {
                    return;
                }

                int j = this.nextBorderLightCheck % 16;
                int k = this.nextBorderLightCheck / 16 % 16;
                int l = this.nextBorderLightCheck / 256;
                this.nextBorderLightCheck++;

                for (int m = 0; m < 16; m++) {
                    BlockPos blockPos2 = blockPos.add(k, (j << 4) + m, l);
                    boolean bl = m == 0 || m == 15 || k == 0 || k == 15 || l == 0 || l == 15;
                    if (this.sections[j] == EMPTY && bl || this.sections[j] != EMPTY && this.sections[j].getBlockState(k, m, l).isAir()) {
                        for (Direction direction : Direction.values()) {
                            BlockPos blockPos3 = blockPos2.offset(direction);
                            if (this.world.getBlockState(blockPos3).getLight() > 0) {
                                this.world.checkLight(blockPos3);
                            }
                        }

                        this.world.checkLight(blockPos2);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void resetBorderLightChecks() {
        this.nextBorderLightCheck = 0;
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

    public Set<HeightMap.Type> getHeightMapTypes() {
        return this.heightMaps.keySet();
    }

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
    public TickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override
    public TickList<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override
    public BitSet getCarvingMask(GenerationStep.Carving carving) {
        throw new RuntimeException("Not yet implemented");
    }

    public void setDirty(boolean bl) {
        this.dirty = bl;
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

    public void setStructureStarts(Map<String, StructureStart> map) {
        this.structureStarts.clear();
        this.structureStarts.putAll(map);
    }

    @Nullable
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

    public void setStructureReferences(Map<String, LongSet> map) {
        this.structureReferences.clear();
        this.structureReferences.putAll(map);
    }

    public int getLowestHeight() {
        return this.lowestHeight;
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    public void doPostProcessing() {
        if (!this.status.isAtLeast(ChunkStatus.POST_PROCESSED) && this.neighbors == 8) {
            ChunkPos chunkPos = this.getPos();

            for (int i = 0; i < this.postProcessing.length; i++) {
                if (this.postProcessing[i] != null) {
                    for (Short short_ : this.postProcessing[i]) {
                        BlockPos blockPos = ProtoChunk.unpackBlockPos(short_, i, chunkPos);
                        BlockState blockState = this.world.getBlockState(blockPos);
                        BlockState blockState2 = Block.updateFromNeighborShapes(blockState, this.world, blockPos);
                        this.world.setBlockState(blockPos, blockState2, 20);
                    }

                    this.postProcessing[i].clear();
                }
            }

            if (this.blockTicks instanceof ProtoTickList) {
                ((ProtoTickList)this.blockTicks).copyInto(this.world.getBlockTicks(), blockPos -> this.world.getBlockState(blockPos).getBlock());
            }

            if (this.fluidTicks instanceof ProtoTickList) {
                ((ProtoTickList)this.fluidTicks).copyInto(this.world.getFluidTicks(), blockPos -> this.world.getFluidState(blockPos).getFluid());
            }

            for (Entry<BlockPos, NbtCompound> entry : this.pendingBlockEntities.entrySet()) {
                BlockPos blockPos2 = entry.getKey();
                NbtCompound nbtCompound = entry.getValue();
                if (this.getBlockEntity(blockPos2) == null) {
                    this.loadBlockEntity(blockPos2, nbtCompound);
                }
            }

            this.pendingBlockEntities.clear();
            this.setStatus(ChunkStatus.POST_PROCESSED);
            this.upgradeData.upgrade(this);
        }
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

    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }

    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    public void markForPostProcessing(short s, int i) {
        ProtoChunk.getOrAddShortList(this.postProcessing, i).add(s);
    }

    @Override
    public ChunkStatus getStatus() {
        return this.status;
    }

    @Override
    public void setStatus(ChunkStatus chunkStatus) {
        this.status = chunkStatus;
    }

    public void setStatus(String string) {
        this.setStatus(ChunkStatus.byKey(string));
    }

    public void addToCache() {
        this.neighbors++;
        if (this.neighbors > 8) {
            throw new RuntimeException("Error while adding chunk to cache. Too many neighbors");
        }

        if (this.isTerrainPopulated()) {
            ((BlockableEventLoop)this.world).executeTask(this::doPostProcessing);
        }
    }

    public void removeFromCache() {
        this.neighbors--;
        if (this.neighbors < 0) {
            throw new RuntimeException("Error while removing chunk from cache. Not enough neighbors");
        }
    }

    public boolean isTerrainPopulated() {
        return this.neighbors == 8;
    }

    public enum BlockEntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }
}

