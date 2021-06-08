package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.Fluid;
import org.apache.logging.log4j.LogManager;

public interface ChunkAccess extends BlockGetter, FeatureAccess {
    default GameEventDispatcher getEventDispatcher(int sectionY) {
        return GameEventDispatcher.NOOP;
    }

    @Nullable
    BlockState setBlockState(BlockPos pos, BlockState state, boolean isMoving);

    void setBlockEntity(BlockEntity blockEntity);

    /**
     * Adds an entity to the chunk.
     */
    void addEntity(Entity entity);

    @Nullable
    default LevelChunkSection getHighestSection() {
        LevelChunkSection[] levelChunkSections = this.getSections();

        for (int i = levelChunkSections.length - 1; i >= 0; i--) {
            LevelChunkSection levelChunkSection = levelChunkSections[i];
            if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                return levelChunkSection;
            }
        }

        return null;
    }

    /**
     * Returns the topmost ExtendedBlockStorage instance for this Chunk that actually contains a block.
     */
    default int getHighestSectionPosition() {
        LevelChunkSection levelChunkSection = this.getHighestSection();
        return levelChunkSection == null ? this.getMinBuildHeight() : levelChunkSection.bottomBlockY();
    }

    Set<BlockPos> getBlockEntitiesPos();

    LevelChunkSection[] getSections();

    default LevelChunkSection getOrCreateSection(int index) {
        LevelChunkSection[] levelChunkSections = this.getSections();
        if (levelChunkSections[index] == LevelChunk.EMPTY_SECTION) {
            levelChunkSections[index] = new LevelChunkSection(this.getSectionYFromSectionIndex(index));
        }

        return levelChunkSections[index];
    }

    Collection<Entry<Heightmap.Types, Heightmap>> getHeightmaps();

    default void setHeightmap(Heightmap.Types type, long[] data) {
        this.getOrCreateHeightmapUnprimed(type).setRawData(this, type, data);
    }

    Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types type);

    int getHeight(Heightmap.Types heightmapType, int x, int z);

    BlockPos getHeighestPosition(Heightmap.Types types);

    /**
     * Gets a {@link ChunkPos} representing the x and z coordinates of this chunk.
     */
    ChunkPos getPos();

    Map<StructureFeature<?>, StructureStart<?>> getAllStarts();

    void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> structureStarts);

    /**
     * Returns whether the ExtendedBlockStorages containing levels (in blocks) from arg 1 to arg 2 are fully empty (true) or not (false).
     */
    default boolean isYSpaceEmpty(int startY, int endY) {
        if (startY < this.getMinBuildHeight()) {
            startY = this.getMinBuildHeight();
        }

        if (endY >= this.getMaxBuildHeight()) {
            endY = this.getMaxBuildHeight() - 1;
        }

        for (int i = startY; i <= endY; i += 16) {
            if (!LevelChunkSection.isEmpty(this.getSections()[this.getSectionIndex(i)])) {
                return false;
            }
        }

        return true;
    }

    @Nullable
    ChunkBiomeContainer getBiomes();

    void setUnsaved(boolean modified);

    boolean isUnsaved();

    ChunkStatus getStatus();

    void removeBlockEntity(BlockPos pos);

    default void markPosForPostprocessing(BlockPos pos) {
        LogManager.getLogger().warn("Trying to mark a block for PostProcessing @ {}, but this operation is not supported.", pos);
    }

    ShortList[] getPostProcessing();

    default void addPackedPostProcess(short packedPosition, int index) {
        getOrCreateOffsetList(this.getPostProcessing(), index).add(packedPosition);
    }

    default void setBlockEntityNbt(CompoundTag nbt) {
        LogManager.getLogger().warn("Trying to set a BlockEntity, but this operation is not supported.");
    }

    @Nullable
    CompoundTag getBlockEntityNbt(BlockPos pos);

    @Nullable
    CompoundTag getBlockEntityNbtForSaving(BlockPos pos);

    Stream<BlockPos> getLights();

    TickList<Block> getBlockTicks();

    TickList<Fluid> getLiquidTicks();

    UpgradeData getUpgradeData();

    void setInhabitedTime(long newInhabitedTime);

    long getInhabitedTime();

    static ShortList getOrCreateOffsetList(ShortList[] packedPositions, int index) {
        if (packedPositions[index] == null) {
            packedPositions[index] = new ShortArrayList();
        }

        return packedPositions[index];
    }

    boolean isLightCorrect();

    void setLightCorrect(boolean lightCorrect);
}

