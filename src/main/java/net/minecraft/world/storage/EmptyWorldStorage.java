package net.minecraft.world.storage;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.Dimension;

@Environment(EnvType.CLIENT)
public class EmptyWorldStorage implements WorldStorage {
    @Override
    public WorldData loadData() {
        return null;
    }

    @Override
    public void checkSessionLock() {
    }

    @Override
    public ChunkStorage getChunkStorage(Dimension var1) {
        return null;
    }

    @Override
    public void saveData(WorldData var1, NbtCompound var2) {
    }

    @Override
    public void saveData(WorldData var1) {
    }

    @Override
    public PlayerDataStorage getPlayerDataStorage() {
        return null;
    }

    @Override
    public void forceSave() {
    }

    @Override
    public File getDataFile(String var1) {
        return null;
    }

    @Override
    public String getName() {
        return "none";
    }

    @Override
    public File getDirectory() {
        return null;
    }
}

