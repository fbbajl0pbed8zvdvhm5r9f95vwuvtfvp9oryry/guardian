package net.minecraft.server;

import java.io.File;
import java.io.FilenameFilter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class class_2129 implements FilenameFilter {
    @Override
    public boolean accept(File var1, String var2) {
        return var2.endsWith(".dat");
    }
}

