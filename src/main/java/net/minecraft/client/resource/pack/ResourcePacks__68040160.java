package net.minecraft.client.resource.pack;

import java.io.File;
import java.io.FileFilter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ResourcePacks__68040160 implements FileFilter {
    @Override
    public boolean accept(File var1) {
        boolean var2 = var1.isFile() && var1.getName().endsWith(".zip");
        boolean var3 = var1.isDirectory() && new File(var1, "pack.mcmeta").isFile();
        return var2 || var3;
    }
}

