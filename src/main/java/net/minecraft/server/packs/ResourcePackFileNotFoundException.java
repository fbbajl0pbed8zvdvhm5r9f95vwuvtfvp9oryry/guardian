package net.minecraft.server.packs;

import java.io.File;
import java.io.FileNotFoundException;

public class ResourcePackFileNotFoundException extends FileNotFoundException {
    public ResourcePackFileNotFoundException(File file, String resourcePath) {
        super(String.format("'%s' in ResourcePack '%s'", resourcePath, file));
    }
}

