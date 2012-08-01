package net.minecraft.world;

import java.io.File;
import java.io.FilenameFilter;
import net.minecraft.world.level.storage.AnvilLevelStorage;

class RegionFilenameFilter implements FilenameFilter {
    RegionFilenameFilter(AnvilLevelStorage var1) {
        this.anvilLevelStorage = var1;
    }

    @Override
    public boolean accept(File var1, String var2) {
        return var2.endsWith(".mcr");
    }
}

