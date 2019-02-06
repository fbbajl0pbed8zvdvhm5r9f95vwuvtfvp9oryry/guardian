package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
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
    private Biome[] biomes;
    @Nullable
    private C_04050123 f_37331315;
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
    private volatile boolean updateHeightMaps;

    public ProtoChunk(ChunkPos chunkPos, UpgradeData upgradeData) {
        this(
            chunkPos,
            upgradeData,
            null,
            new ProtoTickList<>(block -> block == null || block.defaultState().isAir(), Registry.BLOCK::getKey, Registry.BLOCK::getOrDefault, chunkPos),
            new ProtoTickList<>(fluid -> fluid == null || fluid == Fluids.EMPTY, Registry.FLUID::getKey, Registry.FLUID::getOrDefault, chunkPos)
        );
    }

    public ProtoChunk(
        ChunkPos chunkPos,
        UpgradeData upgradeData,
        @Nullable WorldChunkSection[] worldChunkSections,
        ProtoTickList<Block> protoTickList,
        ProtoTickList<Fluid> protoTickList2
    ) {
        this.pos = chunkPos;
        this.upgradeData = upgradeData;
        this.blockTicks = protoTickList;
        this.fluidTicks = protoTickList2;
        if (worldChunkSections != null) {
            if (this.sections.length == worldChunkSections.length) {
                System.arraycopy(worldChunkSections, 0, this.sections, 0, this.sections.length);
            } else {
                LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", worldChunkSections.length, this.sections.length);
            }
        }
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        int i = blockPos.getY();
        if (World.m_24420795(i)) {
            return Blocks.VOID_AIR.defaultState();
        }

        WorldChunkSection worldChunkSection = this.getSections()[i >> 4];
        return WorldChunkSection.m_16309603(worldChunkSection)
            ? Blocks.AIR.defaultState()
            : worldChunkSection.getBlockState(blockPos.getX() & 15, i & 15, blockPos.getZ() & 15);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        int i = blockPos.getY();
        if (World.m_24420795(i)) {
            return Fluids.EMPTY.defaultState();
        }

        WorldChunkSection worldChunkSection = this.getSections()[i >> 4];
        return WorldChunkSection.m_16309603(worldChunkSection)
            ? Fluids.EMPTY.defaultState()
            : worldChunkSection.getFluidState(blockPos.getX() & 15, i & 15, blockPos.getZ() & 15);
    }

    @Override
    public int getBlockLight(BlockPos blockPos) {
        return this.f_37331315 == null ? 0 : this.getBlockState(blockPos).getLight();
    }

    @Override
    public Stream<BlockPos> getLights() {
        return this.lights.stream();
    }

    public ShortList[] getPackedLights() {
        ShortList[] shortLists = new ShortList[16];

        for (BlockPos blockPos : this.lights) {
            ChunkAccess.getOrAddShortList(shortLists, blockPos.getY() >> 4).add(packBlockPos(blockPos));
        }

        return shortLists;
    }

    public void addLight(short s, int i) {
        this.addLight(unpackBlockPos(s, i, this.pos));
    }

    public void addLight(BlockPos blockPos) {
        this.lights.add(blockPos.immutable());
    }

    @Nullable
    @Override
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (j >= 0 && j < 256) {
            if (this.sections[j >> 4] == WorldChunk.EMPTY && blockState.getBlock() == Blocks.AIR) {
                return blockState;
            }

            if (blockState.getLight() > 0) {
                this.lights.add(new BlockPos((i & 15) + this.getPos().getMinBlockPosX(), j, (k & 15) + this.getPos().getMinBlockPosZ()));
            }

            WorldChunkSection worldChunkSection = this.m_45008824(j >> 4);
            BlockState blockState2 = worldChunkSection.m_35240085(i & 15, j & 15, k & 15, blockState);
            if (!this.getStatus().updateHeightMaps()) {
                HeightMap heightMap = this.heightMaps.get(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
                HeightMap heightMap2 = this.heightMaps.get(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                if (heightMap == null || heightMap2 == null) {
                    EnumSet<HeightMap.Type> enumSet = EnumSet.noneOf(HeightMap.Type.class);
                    if (heightMap == null) {
                        enumSet.add(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
                    }

                    if (heightMap2 == null) {
                        enumSet.add(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                    }

                    HeightMap.m_45632978(this, enumSet);
                    heightMap = this.heightMaps.get(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
                    heightMap2 = this.heightMaps.get(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
                }

                heightMap.update(i & 15, j, k & 15, blockState);
                heightMap2.update(i & 15, j, k & 15, blockState);
            } else {
                HeightMap heightMap3 = this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING);
                HeightMap heightMap4 = this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
                HeightMap heightMap5 = this.heightMaps.get(HeightMap.Type.OCEAN_FLOOR);
                HeightMap heightMap6 = this.heightMaps.get(HeightMap.Type.WORLD_SURFACE);
                if (heightMap3 == null || heightMap4 == null || heightMap5 == null || heightMap6 == null) {
                    EnumSet<HeightMap.Type> enumSet2 = EnumSet.noneOf(HeightMap.Type.class);
                    if (heightMap3 == null) {
                        enumSet2.add(HeightMap.Type.MOTION_BLOCKING);
                    }

                    if (heightMap4 == null) {
                        enumSet2.add(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
                    }

                    if (heightMap5 == null) {
                        enumSet2.add(HeightMap.Type.OCEAN_FLOOR);
                    }

                    if (heightMap6 == null) {
                        enumSet2.add(HeightMap.Type.WORLD_SURFACE);
                    }

                    HeightMap.m_45632978(this, enumSet2);
                    heightMap3 = this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING);
                    heightMap4 = this.heightMaps.get(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
                    heightMap5 = this.heightMaps.get(HeightMap.Type.OCEAN_FLOOR);
                    heightMap6 = this.heightMaps.get(HeightMap.Type.WORLD_SURFACE);
                }

                heightMap3.update(i & 15, j, k & 15, blockState);
                heightMap4.update(i & 15, j, k & 15, blockState);
                heightMap5.update(i & 15, j, k & 15, blockState);
                heightMap6.update(i & 15, j, k & 15, blockState);
            }

            return blockState2;
        } else {
            return Blocks.VOID_AIR.defaultState();
        }
    }

    public WorldChunkSection m_45008824(int i) {
        if (this.sections[i] == WorldChunk.EMPTY) {
            this.sections[i] = new WorldChunkSection(i << 4);
        }

        return this.sections[i];
    }

    @Override
    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        blockEntity.setPos(blockPos);
        this.blockEntities.put(blockPos, blockEntity);
    }

    @Override
    public Set<BlockPos> getBlockEntityPositions() {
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

    @Override
    public void setDirty(boolean bl) {
        this.dirty = bl;
    }

    @Override
    public boolean isDirty() {
        return this.dirty;
    }

    @Override
    public ChunkStatus getStatus() {
        return this.status;
    }

    public void setStatus(ChunkStatus chunkStatus) {
        this.status = chunkStatus;
        this.setDirty(true);
    }

    @Override
    public WorldChunkSection[] getSections() {
        return this.sections;
    }

    @Nullable
    @Override
    public C_04050123 m_42073865() {
        return this.f_37331315;
    }

    @Override
    public Collection<Entry<HeightMap.Type, HeightMap>> getHeightMapTypes() {
        return Collections.unmodifiableSet(this.heightMaps.entrySet());
    }

    @Override
    public void setHeightMap(HeightMap.Type type, long[] ls) {
        this.getHeightMap(type).setRawData(ls);
    }

    @Override
    public HeightMap getHeightMap(HeightMap.Type type) {
        return this.heightMaps.computeIfAbsent(type, typex -> new HeightMap(this, typex));
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        HeightMap heightMap = this.heightMaps.get(type);
        if (heightMap == null) {
            HeightMap.m_45632978(this, EnumSet.of(type));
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

    @Override
    public void setStructures(Map<String, StructureStart> map) {
        this.structures.clear();
        this.structures.putAll(map);
        this.dirty = true;
    }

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

    @Override
    public void setStructureReferences(Map<String, LongSet> map) {
        this.structureReferences.clear();
        this.structureReferences.putAll(map);
        this.dirty = true;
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
            ChunkAccess.getOrAddShortList(this.postProcessing, blockPos.getY() >> 4).add(packBlockPos(blockPos));
        }
    }

    @Override
    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }

    @Override
    public void markForPostProcessing(short s, int i) {
        ChunkAccess.getOrAddShortList(this.postProcessing, i).add(s);
    }

    public ProtoTickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public ProtoTickList<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override
    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }

    @Override
    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    @Override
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

    @Override
    public void m_29946706(C_04050123 c_04050123) {
        this.f_37331315 = c_04050123;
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
}

