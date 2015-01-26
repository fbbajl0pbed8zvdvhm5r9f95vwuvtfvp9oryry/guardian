package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.resource.Identifier;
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
        InputStream inputStream = null;

        try {
            Resource resource = resourceManager.getResource(this.location);
            inputStream = resource.asStream();
            BufferedImage bufferedImage = TextureUtil.readImage(inputStream);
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
                    LOGGER.warn("Failed reading metadata of: " + this.location, runtimeException);
                }
            }

            TextureUtil.upload(this.getGlId(), bufferedImage, bl, bl2);
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }
}

