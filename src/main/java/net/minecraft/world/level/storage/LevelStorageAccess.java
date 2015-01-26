package net.minecraft.world.level.storage;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientException;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.level.LevelProperties;

public interface LevelStorageAccess {
    @Environment(EnvType.CLIENT)
    String getFormat();

    SaveHandler createSaveHandler(String worldName, boolean createPlayerDataDir);

    void clearAll();

    @Environment(EnvType.CLIENT)
    List<LevelSummary> getLevelList() throws ClientException;

    @Environment(EnvType.CLIENT)
    LevelProperties getLevelProperties(String name);

    @Environment(EnvType.CLIENT)
    boolean isLevelNameValid(String name);

    boolean deleteLevel(String name);

    boolean needsConversion(String worldName);

    @Environment(EnvType.CLIENT)
    void renameLevel(String name, String newName);

    @Environment(EnvType.CLIENT)
    boolean isConvertible(String worldName);

    boolean convert(String worldName, ProgressListener progressListener);

    @Environment(EnvType.CLIENT)
    boolean levelExists(String name);
}

