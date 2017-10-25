package net.minecraft.world.storage;

import java.io.File;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.exception.WorldStorageException;

public interface WorldStorageSource {
    @Environment(EnvType.CLIENT)
    String getName();

    WorldStorage get(String string, @Nullable MinecraftServer minecraftServer);

    boolean needsConversion(String string);

    @Environment(EnvType.CLIENT)
    List<WorldSaveInfo> getAll() throws WorldStorageException;

    @Environment(EnvType.CLIENT)
    void flush();

    @Nullable
    @Environment(EnvType.CLIENT)
    WorldData getData(String string);

    @Environment(EnvType.CLIENT)
    boolean canCreate(String string);

    @Environment(EnvType.CLIENT)
    boolean delete(String string);

    @Environment(EnvType.CLIENT)
    void rename(String string, String string2);

    @Environment(EnvType.CLIENT)
    boolean isConvertible(String string);

    boolean convert(String string, ProgressListener progressListener);

    File getFile(String string, String string2);

    @Environment(EnvType.CLIENT)
    boolean exists(String string);
}

