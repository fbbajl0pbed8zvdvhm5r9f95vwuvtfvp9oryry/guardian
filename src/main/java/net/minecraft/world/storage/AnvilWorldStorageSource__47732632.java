package net.minecraft.world.storage;

import java.io.File;
import java.io.FilenameFilter;

class AnvilWorldStorageSource__47732632 implements FilenameFilter {
    AnvilWorldStorageSource__47732632(AnvilWorldStorageSource var1) {
        this.saveData = var1;
    }

    @Override
    public boolean accept(File var1, String var2) {
        return var2.endsWith(".mcr");
    }
}

