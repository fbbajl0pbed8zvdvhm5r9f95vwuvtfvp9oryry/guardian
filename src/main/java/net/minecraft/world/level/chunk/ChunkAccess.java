package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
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
    default GameEventDispatcher getEventDispatcher(int i) {
        return GameEventDispatcher.NOOP;
    }

    @Nullable
    BlockState setBlockState(BlockPos var1, BlockState var2, boolean var3);

    void setBlockEntity(BlockEntity var1);

    void addEntity(Entity var1);

    @Nullable
    default LevelChunkSection getHighestSection() {
        LevelChunkSection[] levelChunkSections = this.getSections();

        for(int i = levelChunkSections.length - 1; i >= 0; --i) {
            LevelChunkSection levelChunkSection = levelChunkSections[i];
            if (!LevelChunkSection.isEmpty(levelChunkSection)) {
                return levelChunkSection;
            }
        }

        return null;
    }

    default int getHighestSectionPosition() {
        LevelChunkSection levelChunkSection = this.getHighestSection();
        return levelChunkSection == null ? this.getMinBuildHeight() : levelChunkSection.bottomBlockY();
    }

    Set<BlockPos> getBlockEntitiesPos();

    LevelChunkSection[] getSections();

    default LevelChunkSection getOrCreateSection(int i) {
        LevelChunkSection[] levelChunkSections = this.getSections();
        if (levelChunkSections[i] == LevelChunk.EMPTY_SECTION) {
            levelChunkSections[i] = new LevelChunkSection(this.getSectionYFromSectionIndex(i));
        }

        return levelChunkSections[i];
    }

    Collection<Map.Entry<Heightmap.Types, Heightmap>> getHeightmaps();

    default void setHeightmap(Heightmap.Types types, long[] ls) {
        this.getOrCreateHeightmapUnprimed(types).setRawData(this, types, ls);
    }

    Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types var1);

    int getHeight(Heightmap.Types var1, int var2, int var3);

    BlockPos getHeighestPosition(Heightmap.Types var1);

    ChunkPos getPos();

    Map<StructureFeature<?>, StructureStart<?>> getAllStarts();

    void setAllStarts(Map<StructureFeature<?>, StructureStart<?>> var1);

    default boolean isYSpaceEmpty(int i, int j) {
        if (i < this.getMinBuildHeight()) {
            i = this.getMinBuildHeight();
        }

        if (j >= this.getMaxBuildHeight()) {
            j = this.getMaxBuildHeight() - 1;
        }

        for(int k = i; k <= j; k += 16) {
            if (!LevelChunkSection.isEmpty(this.getSections()[this.getSectionIndex(k)])) {
                return false;
            }
        }

        return true;
    }

    @Nullable
    ChunkBiomeContainer getBiomes();

    void setUnsaved(boolean var1);

    boolean isUnsaved();

    ChunkStatus getStatus();

    void removeBlockEntity(BlockPos var1);

    default void markPosForPostprocessing(BlockPos blockPos) {
        LogManager.getLogger().warn((String)"Trying to mark a block for PostProcessing @ {}, but this operation is not supported.", (Object)blockPos);
    }

    ShortList[] getPostProcessing();

    default void addPackedPostProcess(short s, int i) {
        getOrCreateOffsetList(this.getPostProcessing(), i).add(s);
    }

    default void setBlockEntityNbt(CompoundTag compoundTag) {
        LogManager.getLogger().warn("Trying to set a BlockEntity, but this operation is not supported.");
    }

    @Nullable
    CompoundTag getBlockEntityNbt(BlockPos var1);

    @Nullable
    CompoundTag getBlockEntityNbtForSaving(BlockPos var1);

    Stream<BlockPos> getLights();

    TickList<Block> getBlockTicks();

    TickList<Fluid> getLiquidTicks();

    UpgradeData getUpgradeData();

    void setInhabitedTime(long var1);

    long getInhabitedTime();

    static ShortList getOrCreateOffsetList(ShortList[] shortLists, int i) {
        if (shortLists[i] == null) {
            shortLists[i] = new ShortArrayList();
        }

        return shortLists[i];
    }

    boolean isLightCorrect();

    void setLightCorrect(boolean var1);
}

