package net.minecraft;

import java.io.File;
import java.io.FilenameFilter;
import net.minecraft.world.level.storage.AnvilLevelStorage;

class class_4705 implements FilenameFilter {
    class_4705(AnvilLevelStorage var1) {
        this.field_224 = var1;
    }

    @Override
    public boolean accept(File var1, String var2) {
        return var2.endsWith(".mcr");
    }
}

