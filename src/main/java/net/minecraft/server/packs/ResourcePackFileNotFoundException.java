package net.minecraft.server.packs;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Locale;

public class ResourcePackFileNotFoundException extends FileNotFoundException {
    public ResourcePackFileNotFoundException(File resourcePack, String filename) {
        super(String.format(Locale.ROOT, "'%s' in ResourcePack '%s'", filename, resourcePack));
    }
}

