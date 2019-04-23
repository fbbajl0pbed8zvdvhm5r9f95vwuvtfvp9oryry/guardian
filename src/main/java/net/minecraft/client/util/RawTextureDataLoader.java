package net.minecraft.client.util;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class RawTextureDataLoader {
    @Deprecated
    public static int[] loadRawTextureData(ResourceManager resourceManager, Identifier identifier) throws IOException {
        try (
            Resource resource = resourceManager.getResource(identifier);
            NativeImage nativeImage = NativeImage.fromInputStream(resource.getInputStream());
        ) {
            return nativeImage.makePixelArray();
        }
    }
}

