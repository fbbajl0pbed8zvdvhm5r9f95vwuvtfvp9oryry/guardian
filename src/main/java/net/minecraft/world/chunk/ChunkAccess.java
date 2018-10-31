package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_0983367;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.TickList;
import org.apache.logging.log4j.LogManager;

public interface ChunkAccess extends C_0983367 {
    @Nullable
    BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl);

    void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity);

    void addEntity(Entity entity);

    @Nullable
    default WorldChunkSection getTopSection() {
        WorldChunkSection[] worldChunkSections = this.getSections();

        for (int i = worldChunkSections.length - 1; i >= 0; i--) {
            if (worldChunkSections[i] != WorldChunk.EMPTY) {
                return worldChunkSections[i];
            }
        }

        return null;
    }

    default int getHighestSectionOffset() {
        WorldChunkSection worldChunkSection = this.getTopSection();
        return worldChunkSection == null ? 0 : worldChunkSection.getOffsetY();
    }

    Set<BlockPos> getBlockEntityPositions();

    WorldChunkSection[] getSections();

    @Nullable
    C_5079592 m_2343296();

    default int m_8277564(BlockPos blockPos, int i, boolean bl) {
        C_5079592 c_5079592 = this.m_2343296();
        if (c_5079592 == null) {
            return 0;
        }

        int j = bl ? c_5079592.m_5433833(LightType.SKY).m_7382250(blockPos) - i : 0;
        int k = c_5079592.m_5433833(LightType.BLOCK).m_7382250(blockPos);
        return Math.max(k, j);
    }

    Collection<Entry<HeightMap.Type, HeightMap>> getHeightMapTypes();

    @Nullable
    HeightMap getHeightMap(HeightMap.Type type);

    void setHeightMap(HeightMap.Type type, long[] ls);

    int getHeight(HeightMap.Type type, int i, int j);

    ChunkPos getPos();

    void setLastSaveTime(long l);

    Map<String, StructureStart> getStructureStarts();

    void setStructures(Map<String, StructureStart> map);

    Biome[] getBiomes();

    void setDirty(boolean bl);

    boolean isDirty();

    ChunkStatus getStatus();

    void removeBlockEntity(BlockPos blockPos);

    void setSource(ChunkSource chunkSource);

    default void markForPostProcessing(BlockPos blockPos) {
        LogManager.getLogger().warn("Trying to mark a block for PostProcessing @ {}, but this operation is not supported.", blockPos);
    }

    ShortList[] getPostProcessing();

    default void markForPostProcessing(short s, int i) {
        getOrAddShortList(this.getPostProcessing(), i).add(s);
    }

    default void loadBlockEntity(NbtCompound nbtCompound) {
        LogManager.getLogger().warn("Trying to set a BlockEntity, but this operation is not supported.");
    }

    @Nullable
    default NbtCompound getPendingBlockEntity(BlockPos blockPos) {
        throw new UnsupportedOperationException();
    }

    default void setBiomes(Biome[] biomes) {
        throw new UnsupportedOperationException();
    }

    default void addHeightMaps(HeightMap.Type... types) {
        throw new UnsupportedOperationException();
    }

    Stream<BlockPos> getLights();

    TickList<Block> getBlockTicks();

    TickList<Fluid> getFluidTicks();

    default BitSet getCarvingMask(GenerationStep.Carving carving) {
        throw new RuntimeException("Meaningless in this context");
    }

    UpgradeData getUpgradeData();

    void setInhabitedTime(long l);

    long getInhabitedTime();

    static ShortList getOrAddShortList(ShortList[] shortLists, int i) {
        if (shortLists[i] == null) {
            shortLists[i] = new ShortArrayList();
        }

        return shortLists[i];
    }

    boolean updatesHeightMaps();

    void setUpdateHeightMaps(boolean bl);

    default boolean hasNoiseMask() {
        return false;
    }

    default BitSet getNoiseMask() {
        throw new RuntimeException("Meaningless in this context");
    }

    default void removeNoiseMask() {
        throw new RuntimeException("Meaningless in this context");
    }
}

