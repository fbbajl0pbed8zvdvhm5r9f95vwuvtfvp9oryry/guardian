package net.minecraft.world.storage;

import com.mojang.datafixers.DataFixer;
import java.io.File;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.storage.exception.SessionLockException;

public interface WorldStorage {
    @Nullable
    WorldData loadData();

    void checkSessionLock() throws SessionLockException;

    ChunkStorage getChunkStorage(Dimension dimension);

    void saveData(WorldData worldData, NbtCompound nbtCompound);

    void saveData(WorldData worldData);

    PlayerDataStorage getPlayerDataStorage();

    void forceSave();

    File getDirectory();

    @Nullable
    File getDataFile(DimensionType dimensionType, String string);

    StructureManager getStructureManager();

    DataFixer getDataFixer();
}

