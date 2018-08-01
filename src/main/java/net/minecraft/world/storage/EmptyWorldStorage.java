package net.minecraft.world.storage;

import com.mojang.datafixers.DataFixer;
import java.io.File;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.storage.exception.SessionLockException;

@Environment(EnvType.CLIENT)
public class EmptyWorldStorage implements WorldStorage {
    @Override
    public WorldData loadData() {
        return null;
    }

    @Override
    public void checkSessionLock() throws SessionLockException {
    }

    @Override
    public ChunkStorage getChunkStorage(Dimension dimension) {
        return null;
    }

    @Override
    public void saveData(WorldData worldData, NbtCompound nbtCompound) {
    }

    @Override
    public void saveData(WorldData worldData) {
    }

    @Override
    public PlayerDataStorage getPlayerDataStorage() {
        return null;
    }

    @Override
    public void forceSave() {
    }

    @Nullable
    @Override
    public File getDataFile(DimensionType dimensionType, String string) {
        return null;
    }

    @Override
    public File getDirectory() {
        return null;
    }

    @Override
    public StructureManager getStructureManager() {
        return null;
    }

    @Override
    public DataFixer getDataFixer() {
        return null;
    }
}

