package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.resource.Identifier;
import org.apache.commons.io.IOUtils;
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
        this.clearGlId();
        Resource resource = null;

        try {
            resource = resourceManager.getResource(this.location);
            BufferedImage bufferedImage = TextureUtil.readImage(resource.asStream());
            boolean bl = false;
            boolean bl2 = false;
            if (resource.hasMetadata()) {
                try {
                    TextureMetadata textureMetadata = resource.getMetadata("texture");
                    if (textureMetadata != null) {
                        bl = textureMetadata.hasBlur();
                        bl2 = textureMetadata.isClamped();
                    }
                } catch (RuntimeException runtimeException) {
                    LOGGER.warn("Failed reading metadata of: {}", this.location, runtimeException);
                }
            }

            TextureUtil.upload(this.getGlId(), bufferedImage, bl, bl2);
        } finally {
            IOUtils.closeQuietly(resource);
        }
    }
}

