package net.minecraft.client.resource;

import java.io.File;
import java.io.FileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ResourceNotFoundException extends FileNotFoundException {
    public ResourceNotFoundException(File file, String string) {
        super(String.format("'%s' in ResourcePack '%s'", string, file));
    }
}

