package net.minecraft.world.storage;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.WorldData;

public interface WorldStorageSource {
    WorldStorage get(String string, boolean bl);

    @Environment(EnvType.CLIENT)
    List<WorldSaveInfo> getAll();

    void flush();

    boolean delete(String string);

    @Environment(EnvType.CLIENT)
    WorldData getData(String string);

    @Environment(EnvType.CLIENT)
    void rename(String string, String string2);

    boolean needsConversion(String string);

    boolean convert(String string, ProgressListener progressListener);

    @Environment(EnvType.CLIENT)
    boolean exists(String string);
}

