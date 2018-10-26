package net.minecraft.client.render.texture;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.renderer.system.TextureUtil;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Identifier location;

    public SimpleTexture(Identifier identifier) {
        this.location = identifier;
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        try (
            Resource resource = resourceManager.getResource(this.location);
            NativeImage nativeImage = NativeImage.read(resource.asStream());
        ) {
            boolean bl = false;
            boolean bl2 = false;
            if (resource.hasMetadata()) {
                try {
                    TextureMetadata textureMetadata = resource.getMetadata(TextureMetadata.SERIALIZER);
                    if (textureMetadata != null) {
                        bl = textureMetadata.hasBlur();
                        bl2 = textureMetadata.isClamped();
                    }
                } catch (RuntimeException runtimeException) {
                    LOGGER.warn("Failed reading metadata of: {}", this.location, runtimeException);
                }
            }

            this.bind();
            TextureUtil.prepareImage(this.getGlId(), 0, nativeImage.getWidth(), nativeImage.getHeight());
            nativeImage.upload(0, 0, 0, 0, 0, nativeImage.getWidth(), nativeImage.getHeight(), bl, bl2, false);
        }
    }
}

