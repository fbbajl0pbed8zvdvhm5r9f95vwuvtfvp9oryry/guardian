package net.minecraft.world.level.storage;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.level.LevelProperties;

public interface LevelStorageAccess {
    SaveHandler createSaveHandler(String worldName, boolean createPlayerDataDir);

    @Environment(EnvType.CLIENT)
    List getLevelList();

    void clearAll();

    boolean deleteLevel(String name);

    @Environment(EnvType.CLIENT)
    LevelProperties getLevelProperties(String name);

    @Environment(EnvType.CLIENT)
    void renameLevel(String name, String newName);

    boolean needsConversion(String worldName);

    boolean convert(String worldName, ProgressListener progressListener);

    @Environment(EnvType.CLIENT)
    boolean levelExists(String name);
}

