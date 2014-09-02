package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.level.storage.LevelStorageAccess;
import net.minecraft.world.level.storage.LevelSummary;

@Environment(EnvType.CLIENT)
public class RealmsAnvilLevelStorageSource {
    private LevelStorageAccess levelStorageSource;

    public RealmsAnvilLevelStorageSource(LevelStorageAccess var1) {
        this.levelStorageSource = var1;
    }

    public String getName() {
        return this.levelStorageSource.getFormat();
    }

    public boolean levelExists(String var1) {
        return this.levelStorageSource.levelExists(var1);
    }

    public boolean convertLevel(String var1, ProgressListener var2) {
        return this.levelStorageSource.convert(var1, var2);
    }

    public boolean requiresConversion(String var1) {
        return this.levelStorageSource.needsConversion(var1);
    }

    public boolean isNewLevelIdAcceptable(String var1) {
        return this.levelStorageSource.isLevelNameValid(var1);
    }

    public boolean deleteLevel(String var1) {
        return this.levelStorageSource.deleteLevel(var1);
    }

    public boolean isConvertible(String var1) {
        return this.levelStorageSource.isConvertible(var1);
    }

    public void renameLevel(String var1, String var2) {
        this.levelStorageSource.renameLevel(var1, var2);
    }

    public void clearAll() {
        this.levelStorageSource.clearAll();
    }

    public List getLevelList() {
        ArrayList var1 = Lists.newArrayList();

        for (LevelSummary var3 : this.levelStorageSource.getLevelList()) {
            var1.add(new RealmsLevelSummary(var3));
        }

        return var1;
    }
}

