package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class C_73237870 {
    @Deprecated
    public static int[] m_91547354(ResourceManager resourceManager, Identifier identifier) throws IOException {
        try (
            Resource resource = resourceManager.getResource(identifier);
            NativeImage nativeImage = NativeImage.read(resource.asStream());
        ) {
            return nativeImage.makePixelArray();
        }
    }
}

