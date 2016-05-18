package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.WorldStorageException;

@Environment(EnvType.CLIENT)
public class RealmsAnvilLevelStorageSource {
    private final WorldStorageSource storageSource;

    public RealmsAnvilLevelStorageSource(WorldStorageSource worldStorageSource) {
        this.storageSource = worldStorageSource;
    }

    public String getName() {
        return this.storageSource.getName();
    }

    public boolean exists(String string) {
        return this.storageSource.exists(string);
    }

    public boolean convert(String string, ProgressListener progressListener) {
        return this.storageSource.convert(string, progressListener);
    }

    public boolean needsConversion(String string) {
        return this.storageSource.needsConversion(string);
    }

    public boolean canCreate(String string) {
        return this.storageSource.canCreate(string);
    }

    public boolean delete(String string) {
        return this.storageSource.delete(string);
    }

    public boolean isCOnvertible(String string) {
        return this.storageSource.isConvertible(string);
    }

    public void rename(String string, String string2) {
        this.storageSource.rename(string, string2);
    }

    public void flush() {
        this.storageSource.flush();
    }

    public List<RealmsLevelSummary> getAll() throws WorldStorageException {
        List<RealmsLevelSummary> list = Lists.newArrayList();

        for (WorldSaveInfo worldSaveInfo : this.storageSource.getAll()) {
            list.add(new RealmsLevelSummary(worldSaveInfo));
        }

        return list;
    }
}

