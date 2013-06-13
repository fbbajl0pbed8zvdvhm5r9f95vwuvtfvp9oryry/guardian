package net.minecraft.client.resource;

import java.io.File;
import java.io.FileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ResourceNotFoundException extends FileNotFoundException {
    public ResourceNotFoundException(File var1, String var2) {
        super(String.format("'%s' in ResourcePack '%s'", var2, var1));
    }
}

