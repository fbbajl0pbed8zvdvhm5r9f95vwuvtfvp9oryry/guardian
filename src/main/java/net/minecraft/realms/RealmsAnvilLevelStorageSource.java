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

    public String m_27570614() {
        return this.storageSource.getName();
    }

    public boolean m_35194586(String string) {
        return this.storageSource.exists(string);
    }

    public boolean m_12707602(String string, ProgressListener progressListener) {
        return this.storageSource.m_42636472(string, progressListener);
    }

    public boolean m_57292192(String string) {
        return this.storageSource.isConvertible(string);
    }

    public boolean m_58047813(String string) {
        return this.storageSource.canCreate(string);
    }

    public boolean m_88981670(String string) {
        return this.storageSource.delete(string);
    }

    public void m_08281079(String string, String string2) {
        this.storageSource.rename(string, string2);
    }

    public List<RealmsLevelSummary> m_27842058() throws WorldStorageException {
        List<RealmsLevelSummary> list = Lists.newArrayList();

        for (WorldSaveInfo worldSaveInfo : this.storageSource.getAll()) {
            list.add(new RealmsLevelSummary(worldSaveInfo));
        }

        return list;
    }
}

