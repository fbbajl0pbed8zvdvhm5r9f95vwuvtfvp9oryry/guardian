package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.StructureStart;

public interface ChunkAccess extends BlockView {
    @Nullable
    BlockState setBlockState(BlockPos blockPos, BlockState blockState);

    void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity);

    void addEntity(Entity entity);

    void setStatus(ChunkStatus chunkStatus);

    WorldChunkSection[] getSections();

    int getLight(LightType lightType, BlockPos blockPos, boolean bl);

    int getLight(BlockPos blockPos, int i, boolean bl);

    boolean hasSkyAccess(BlockPos blockPos);

    int getPrecipitationHeight(int i, int j);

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

    default ShortList getOrAddShortList(ShortList[] shortLists, int i) {
        if (shortLists[i] == null) {
            shortLists[i] = new ShortArrayList();
        }

        return shortLists[i];
    }

    void setLight(LightType lightType, boolean bl, BlockPos blockPos, int i);

    default void markForPostProcessing(BlockPos blockPos) {
        throw new UnsupportedOperationException();
    }

    default void markToBeTicked(BlockPos blockPos) {
        throw new UnsupportedOperationException();
    }

    default void loadBlockEntity(NbtCompound nbtCompound) {
        throw new UnsupportedOperationException();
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
}

