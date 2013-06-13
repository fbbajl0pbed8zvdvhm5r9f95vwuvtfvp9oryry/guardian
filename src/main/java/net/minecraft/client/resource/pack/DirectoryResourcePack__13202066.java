package net.minecraft.client.resource.pack;

import java.io.File;
import java.io.FileFilter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class DirectoryResourcePack__13202066 implements FileFilter {
    @Override
    public boolean accept(File var1) {
        return var1.isDirectory();
    }
}

