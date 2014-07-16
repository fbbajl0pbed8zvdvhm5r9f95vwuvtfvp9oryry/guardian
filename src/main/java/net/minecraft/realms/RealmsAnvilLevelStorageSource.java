package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class RealmsAnvilLevelStorageSource {
    private WorldStorageSource storageSource;

    public RealmsAnvilLevelStorageSource(WorldStorageSource var1) {
        this.storageSource = var1;
    }

    public String getName() {
        return this.storageSource.getName();
    }

    public boolean exists(String var1) {
        return this.storageSource.exists(var1);
    }

    public boolean convert(String var1, ProgressListener var2) {
        return this.storageSource.convert(var1, var2);
    }

    public boolean needsConversion(String var1) {
        return this.storageSource.needsConversion(var1);
    }

    public boolean canCreate(String var1) {
        return this.storageSource.canCreate(var1);
    }

    public boolean delete(String var1) {
        return this.storageSource.delete(var1);
    }

    public boolean isCOnvertible(String var1) {
        return this.storageSource.isConvertible(var1);
    }

    public void rename(String var1, String var2) {
        this.storageSource.rename(var1, var2);
    }

    public void flush() {
        this.storageSource.flush();
    }

    public List getAll() {
        ArrayList var1 = Lists.newArrayList();

        for (WorldSaveInfo var3 : this.storageSource.getAll()) {
            var1.add(new RealmsLevelSummary(var3));
        }

        return var1;
    }
}

