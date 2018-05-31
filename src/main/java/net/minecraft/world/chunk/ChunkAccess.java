package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.chunk.WorldGenTasksTracker;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.tick.TickList;
import org.apache.logging.log4j.LogManager;

public interface ChunkAccess extends BlockView, WorldGenTasksTracker {
    @Nullable
    BlockState setBlockState(BlockPos blockPos, BlockState blockState);

    void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity);

    void addEntity(Entity entity);

    void setStatus(ChunkStatus chunkStatus);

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

    WorldChunkSection[] getSections();

    int getLight(LightType lightType, BlockPos blockPos, boolean bl);

    int getLight(BlockPos blockPos, int i, boolean bl);

    boolean hasSkyAccess(BlockPos blockPos);

    int getHeight(HeightMap.Type type, int i, int j);

    ChunkPos getPos();

    void setLastSaveTime(long l);

    @Nullable
    StructureStart getStructureStart(String string);

    void setStructureStart(String string, StructureStart structureStart);

    @Nullable
    LongSet getStructureReferences(String string);

    void addStructureReference(String string, long l);

    Biome[] getBiomes();

    void setDirty(boolean bl);

    boolean isDirty();

    ChunkStatus getStatus();

    void removeBlockEntity(BlockPos blockPos);

    void setLight(LightType lightType, boolean bl, BlockPos blockPos, int i);

    default void markForPostProcessing(BlockPos blockPos) {
        LogManager.getLogger().warn("Trying to mark a block for PostProcessing @ {}, but this operation is not supported.", blockPos);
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

    default List<BlockPos> getLights() {
        throw new UnsupportedOperationException();
    }

    TickList<Block> getBlockTicks();

    TickList<Fluid> getFluidTicks();

    BitSet getCarvingMask(GenerationStep.Carving carving);

    default void setUpdateHeightMaps(boolean bl) {
    }
}

