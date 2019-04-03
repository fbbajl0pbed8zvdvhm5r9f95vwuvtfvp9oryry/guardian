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
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_28364041;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.TickList;
import org.apache.logging.log4j.LogManager;

public interface ChunkAccess extends C_28364041 {
    @Nullable
    BlockState setBlockState(BlockPos blockPos, BlockState blockState, boolean bl);

    void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity);

    void addEntity(Entity entity);

    @Nullable
    default WorldChunkSection getTopSection() {
        WorldChunkSection[] worldChunkSections = this.getSections();

        for (int i = worldChunkSections.length - 1; i >= 0; i--) {
            WorldChunkSection worldChunkSection = worldChunkSections[i];
            if (!WorldChunkSection.m_16309603(worldChunkSection)) {
                return worldChunkSection;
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
    C_04050123 m_42073865();

    default int m_78488376(BlockPos blockPos, int i, boolean bl) {
        C_04050123 c_04050123 = this.m_42073865();
        if (c_04050123 != null && this.getStatus().isAtLeast(ChunkStatus.LIGHTED)) {
            int j = bl ? c_04050123.m_29793286(LightType.SKY).m_01234367(blockPos) - i : 0;
            int k = c_04050123.m_29793286(LightType.BLOCK).m_01234367(blockPos);
            return Math.max(k, j);
        } else {
            return 0;
        }
    }

    Collection<Entry<HeightMap.Type, HeightMap>> getHeightMapTypes();

    void setHeightMap(HeightMap.Type type, long[] ls);

    HeightMap getHeightMap(HeightMap.Type type);

    int getHeight(HeightMap.Type type, int i, int j);

    ChunkPos getPos();

    void setLastSaveTime(long l);

    Map<String, StructureStart> getStructureStarts();

    void setStructures(Map<String, StructureStart> map);

    default Biome m_60829861(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getZ() & 15;
        return this.getBiomes()[j << 4 | i];
    }

    default boolean m_90247949(int i, int j) {
        if (i < 0) {
            i = 0;
        }

        if (j >= 256) {
            j = 255;
        }

        for (int k = i; k <= j; k += 16) {
            if (!WorldChunkSection.m_16309603(this.getSections()[k >> 4])) {
                return false;
            }
        }

        return true;
    }

    Biome[] getBiomes();

    void setDirty(boolean bl);

    boolean isDirty();

    ChunkStatus getStatus();

    void removeBlockEntity(BlockPos blockPos);

    void m_29946706(C_04050123 c_04050123);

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
}

