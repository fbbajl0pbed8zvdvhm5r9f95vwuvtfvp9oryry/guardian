package net.minecraft.world;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.chunk.ChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.level.LevelProperties;

@Environment(EnvType.CLIENT)
public class EmptySaveHandler implements SaveHandler {
    @Override
    public LevelProperties getLevelProperties() {
        return null;
    }

    @Override
    public void readSessionLock() {
    }

    @Override
    public ChunkStorage getChunkWriter(Dimension var1) {
        return null;
    }

    @Override
    public void saveWorld(LevelProperties var1, NbtCompound var2) {
    }

    @Override
    public void saveWorld(LevelProperties var1) {
    }

    @Override
    public PlayerDataHandler getInstance() {
        return null;
    }

    @Override
    public void clear() {
    }

    @Override
    public File getDataFile(String var1) {
        return null;
    }

    @Override
    public String getWorldName() {
        return "none";
    }

    @Override
    public File getWorldFolder() {
        return null;
    }
}

