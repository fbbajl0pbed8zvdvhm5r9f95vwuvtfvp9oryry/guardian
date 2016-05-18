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
    private final WorldStorageSource levelStorageSource;

    public RealmsAnvilLevelStorageSource(WorldStorageSource worldStorageSource) {
        this.levelStorageSource = worldStorageSource;
    }

    public String getName() {
        return this.levelStorageSource.getName();
    }

    public boolean levelExists(String string) {
        return this.levelStorageSource.exists(string);
    }

    public boolean convertLevel(String string, ProgressListener progressListener) {
        return this.levelStorageSource.convert(string, progressListener);
    }

    public boolean requiresConversion(String string) {
        return this.levelStorageSource.needsConversion(string);
    }

    public boolean isNewLevelIdAcceptable(String string) {
        return this.levelStorageSource.canCreate(string);
    }

    public boolean deleteLevel(String string) {
        return this.levelStorageSource.delete(string);
    }

    public boolean isConvertible(String string) {
        return this.levelStorageSource.isConvertible(string);
    }

    public void renameLevel(String string, String string2) {
        this.levelStorageSource.rename(string, string2);
    }

    public void clearAll() {
        this.levelStorageSource.flush();
    }

    public List<RealmsLevelSummary> getLevelList() throws WorldStorageException {
        List<RealmsLevelSummary> list = Lists.newArrayList();

        for (WorldSaveInfo worldSaveInfo : this.levelStorageSource.getAll()) {
            list.add(new RealmsLevelSummary(worldSaveInfo));
        }

        return list;
    }
}

