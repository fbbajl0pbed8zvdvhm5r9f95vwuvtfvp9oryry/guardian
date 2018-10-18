package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.ProtoTickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProtoChunk implements ChunkAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkPos pos;
    private boolean dirty;
    private final AtomicInteger runningWorldGenTasks = new AtomicInteger();
    private Biome[] biomes;
    private final Map<HeightMap.Type, HeightMap> heightMaps = Maps.newEnumMap(HeightMap.Type.class);
    private volatile ChunkStatus status = ChunkStatus.EMPTY;
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final Map<BlockPos, NbtCompound> pendingBlockEntities = Maps.newHashMap();
    private final WorldChunkSection[] sections = new WorldChunkSection[16];
    private final List<NbtCompound> entities = Lists.newArrayList();
    private final List<BlockPos> lights = Lists.newArrayList();
    private final ShortList[] postProcessing = new ShortList[16];
    private final Map<String, StructureStart> structures = Maps.newHashMap();
    private final Map<String, LongSet> structureReferences = Maps.newHashMap();
    private final UpgradeData upgradeData;
    private final ProtoTickList<Block> blockTicks;
    private final ProtoTickList<Fluid> fluidTicks;
    private long inhabitedTime;
    private final Map<GenerationStep.Carving, BitSet> carvingMasks = Maps.newHashMap();
    private boolean updateHeightMaps;

    public ProtoChunk(int i, int j, UpgradeData upgradeData) {
        this(new ChunkPos(i, j), upgradeData);
    }

    public ProtoChunk(ChunkPos chunkPos, UpgradeData upgradeData) {
        this.pos = chunkPos;
        this.upgradeData = upgradeData;
        this.blockTicks = new ProtoTickList<>(
            block -> block == null || block.defaultState().isAir(), Registry.BLOCK::getKey, Registry.BLOCK::getOrDefault, chunkPos
        );
        this.fluidTicks = new ProtoTickList<>(fluid -> fluid == null || fluid == Fluids.EMPTY, Registry.FLUID::getKey, Registry.FLUID::getOrDefault, chunkPos);
    }

    public static ShortList getOrAddShortList(ShortList[] shortLists, int i) {
        if (shortLists[i] == null) {
            shortLists[i] = new ShortArrayList();
        }

        return shortLists[i];
    }

    @Nullable
    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (j >= 0 && j < 256) {
            return this.sections[j >> 4] == WorldChunk.EMPTY ? Blocks.AIR.defaultState() : this.sections[j >> 4].getBlockState(i & 15, j & 15, k & 15);
        } else {
            return Blocks.VOID_AIR.defaultState();
        }
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        return j >= 0 && j < 256 && this.sections[j >> 4] != WorldChunk.EMPTY
            ? this.sections[j >> 4].getFluidState(i & 15, j & 15, k & 15)
            : Fluids.EMPTY.defaultState();
    }

    @Override
    public List<BlockPos> getLights() {
        return this.lights;
    }

    public ShortList[] getPackedLights() {
        ShortList[] shortLists = new ShortList[16];

        for (BlockPos blockPos : this.lights) {
            getOrAddShortList(shortLists, blockPos.getY() >> 4).add(packBlockPos(blockPos));
        }

        return shortLists;
    }

    public void addLight(short s, int i) {
        this.addLight(unpackBlockPos(s, i, this.pos));
    }

    public void addLight(BlockPos blockPos) {
        this.lights.add(blockPos);
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (j >= 0 && j < 256) {
            if (blockState.getLight() > 0) {
                this.lights.add(new BlockPos((i & 15) + this.getPos().getMinBlockPosX(), j, (k & 15) + this.getPos().getMinBlockPosZ()));
            }

            if (this.sections[j >> 4] == WorldChunk.EMPTY) {
                if (blockState.getBlock() == Blocks.AIR) {
                    return blockState;
                }

                this.sections[j >> 4] = new WorldChunkSection(j >> 4 << 4, this.hasSkyLight());
            }

            BlockState blockState2 = this.sections[j >> 4].getBlockState(i & 15, j & 15, k & 15);
            this.sections[j >> 4].setBlockState(i & 15, j & 15, k & 15, blockState);
            if (this.updateHeightMaps) {
                this.populateHeightMap(HeightMap.Type.MOTION_BLOCKING).update(i & 15, j, k & 15, blockState);
                this.populateHeightMap(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES).update(i & 15, j, k & 15, blockState);
                this.populateHeightMap(HeightMap.Type.OCEAN_FLOOR).update(i & 15, j, k & 15, blockState);
                this.populateHeightMap(HeightMap.Type.WORLD_SURFACE).update(i & 15, j, k & 15, blockState);
            }

            return blockState2;
        } else {
            return Blocks.VOID_AIR.defaultState();
        }
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        blockEntity.setPos(blockPos);
        this.blockEntities.put(blockPos, blockEntity);
    }

    public Set<BlockPos> loadBlockEntities() {
        Set<BlockPos> set = Sets.newHashSet(this.pendingBlockEntities.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.blockEntities.get(blockPos);
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public void addEntity(NbtCompound nbtCompound) {
        this.entities.add(nbtCompound);
    }

    @Override
    public void addEntity(Entity entity) {
        NbtCompound nbtCompound = new NbtCompound();
        entity.writeNbtIfNotMount(nbtCompound);
        this.addEntity(nbtCompound);
    }

    public List<NbtCompound> getEntities() {
        return this.entities;
    }

    @Override
    public void setBiomes(Biome[] biomes) {
        this.biomes = biomes;
    }

    @Override
    public Biome[] getBiomes() {
        return this.biomes;
    }

    public void setDirty(boolean bl) {
        this.dirty = bl;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    @Override
    public ChunkStatus getStatus() {
        return this.status;
    }

    @Override
    public void setStatus(ChunkStatus chunkStatus) {
        this.status = chunkStatus;
        this.setDirty(true);
    }

    public void setStatus(String string) {
        this.setStatus(ChunkStatus.byKey(string));
    }

    @Override
    public WorldChunkSection[] getSections() {
        return this.sections;
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos, boolean bl) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        int l = j >> 4;
        if (l >= 0 && l <= this.sections.length - 1) {
            WorldChunkSection worldChunkSection = this.sections[l];
            if (worldChunkSection == WorldChunk.EMPTY) {
                return this.hasSkyAccess(blockPos) ? lightType.defaultValue : 0;
            } else if (lightType == LightType.SKY) {
                return !bl ? 0 : worldChunkSection.getSkyLight(i, j & 15, k);
            } else {
                return lightType == LightType.BLOCK ? worldChunkSection.getBlockLight(i, j & 15, k) : lightType.defaultValue;
            }
        } else {
            return 0;
        }
    }

    @Override
    public int getLight(BlockPos blockPos, int i, boolean bl) {
        int j = blockPos.getX() & 15;
        int k = blockPos.getY();
        int l = blockPos.getZ() & 15;
        int m = k >> 4;
        if (m >= 0 && m <= this.sections.length - 1) {
            WorldChunkSection worldChunkSection = this.sections[m];
            if (worldChunkSection != WorldChunk.EMPTY) {
                int n = bl ? worldChunkSection.getSkyLight(j, k & 15, l) : 0;
                n -= i;
                int o = worldChunkSection.getBlockLight(j, k & 15, l);
                if (o > n) {
                    n = o;
                }

                return n;
            } else {
                return this.hasSkyLight() && i < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - i : 0;
            }
        } else {
            return 0;
        }
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        return j >= this.getHeight(HeightMap.Type.MOTION_BLOCKING, i, k);
    }

    public void setSections(WorldChunkSection[] worldChunkSections) {
        if (this.sections.length != worldChunkSections.length) {
            LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", worldChunkSections.length, this.sections.length);
        } else {
            System.arraycopy(worldChunkSections, 0, this.sections, 0, this.sections.length);
        }
    }

    public Set<HeightMap.Type> getHeightMapTypes() {
        return this.heightMaps.keySet();
    }

    @Nullable
    public HeightMap getHeightMap(HeightMap.Type type) {
        return this.heightMaps.get(type);
    }

    public void setHeightMap(HeightMap.Type type, long[] ls) {
        this.populateHeightMap(type).setRawData(ls);
    }

    @Override
    public void addHeightMaps(HeightMap.Type... types) {
        for (HeightMap.Type type : types) {
            this.populateHeightMap(type);
        }
    }

    private HeightMap populateHeightMap(HeightMap.Type type) {
        return this.heightMaps.computeIfAbsent(type, typex -> {
            HeightMap heightMap = new HeightMap(this, typex);
            heightMap.populate();
            return heightMap;
        });
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        HeightMap heightMap = this.heightMaps.get(type);
        if (heightMap == null) {
            this.addHeightMaps(type);
            heightMap = this.heightMaps.get(type);
        }

        return heightMap.get(i & 15, j & 15) - 1;
    }

    @Override
    public ChunkPos getPos() {
        return this.pos;
    }

    @Override
    public void setLastSaveTime(long l) {
    }

    @Nullable
    @Override
    public StructureStart getStructureStart(String string) {
        return this.structures.get(string);
    }

    @Override
    public void setStructureStart(String string, StructureStart structureStart) {
        this.structures.put(string, structureStart);
        this.dirty = true;
    }

    @Override
    public Map<String, StructureStart> getStructureStarts() {
        return Collections.unmodifiableMap(this.structures);
    }

    public void setStructures(Map<String, StructureStart> map) {
        this.structures.clear();
        this.structures.putAll(map);
        this.dirty = true;
    }

    @Nullable
    @Override
    public LongSet getStructureReferences(String string) {
        return this.structureReferences.computeIfAbsent(string, stringx -> new LongOpenHashSet());
    }

    @Override
    public void addStructureReference(String string, long l) {
        this.structureReferences.computeIfAbsent(string, stringx -> new LongOpenHashSet()).add(l);
        this.dirty = true;
    }

    @Override
    public Map<String, LongSet> getStructureReferences() {
        return Collections.unmodifiableMap(this.structureReferences);
    }

    public void setStructureReferences(Map<String, LongSet> map) {
        this.structureReferences.clear();
        this.structureReferences.putAll(map);
        this.dirty = true;
    }

    @Override
    public void setLight(LightType lightType, boolean bl, BlockPos blockPos, int i) {
        int j = blockPos.getX() & 15;
        int k = blockPos.getY();
        int l = blockPos.getZ() & 15;
        int m = k >> 4;
        if (m < 16 && m >= 0) {
            if (this.sections[m] == WorldChunk.EMPTY) {
                if (i == lightType.defaultValue) {
                    return;
                }

                this.sections[m] = new WorldChunkSection(m << 4, this.hasSkyLight());
            }

            if (lightType == LightType.SKY) {
                if (bl) {
                    this.sections[m].setSkyLight(j, k & 15, l, i);
                }
            } else if (lightType == LightType.BLOCK) {
                this.sections[m].setBlockLight(j, k & 15, l, i);
            }
        }
    }

    public static short packBlockPos(BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        int l = i & 15;
        int m = j & 15;
        int n = k & 15;
        return (short)(l | m << 4 | n << 8);
    }

    public static BlockPos unpackBlockPos(short s, int i, ChunkPos chunkPos) {
        int j = (s & 15) + (chunkPos.x << 4);
        int k = (s >>> 4 & 15) + (i << 4);
        int l = (s >>> 8 & 15) + (chunkPos.z << 4);
        return new BlockPos(j, k, l);
    }

    @Override
    public void markForPostProcessing(BlockPos blockPos) {
        if (!World.isOutsideWorldHeight(blockPos)) {
            getOrAddShortList(this.postProcessing, blockPos.getY() >> 4).add(packBlockPos(blockPos));
        }
    }

    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    public void markForPostProcessing(short s, int i) {
        getOrAddShortList(this.postProcessing, i).add(s);
    }

    public ProtoTickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public ProtoTickList<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    private boolean hasSkyLight() {
        return true;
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

    @Override
    public void loadBlockEntity(NbtCompound nbtCompound) {
        this.pendingBlockEntities.put(new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z")), nbtCompound);
    }

    public Map<BlockPos, NbtCompound> getPendingBlockEntities() {
        return Collections.unmodifiableMap(this.pendingBlockEntities);
    }

    @Override
    public NbtCompound getPendingBlockEntity(BlockPos blockPos) {
        return this.pendingBlockEntities.get(blockPos);
    }

    @Override
    public void removeBlockEntity(BlockPos blockPos) {
        this.blockEntities.remove(blockPos);
        this.pendingBlockEntities.remove(blockPos);
    }

    @Override
    public BitSet getCarvingMask(GenerationStep.Carving carving) {
        return this.carvingMasks.computeIfAbsent(carving, carvingx -> new BitSet(65536));
    }

    public void setCarvingMask(GenerationStep.Carving carving, BitSet bitSet) {
        this.carvingMasks.put(carving, bitSet);
    }

    public void addRunningWorldGenTasks(int i) {
        this.runningWorldGenTasks.addAndGet(i);
    }

    public boolean hasRunningWorldGenTasks() {
        return this.runningWorldGenTasks.get() > 0;
    }

    public void setUpdateHeightMaps(boolean bl) {
        this.updateHeightMaps = bl;
    }
}

