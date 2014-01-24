package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.metadata.TextureMetadata;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Identifier location;

    public SimpleTexture(Identifier var1) {
        this.location = var1;
    }

    @Override
    public void load(ResourceManager var1) {
        this.clearGlId();
        InputStream var2 = null;

        try {
            Resource var3 = var1.getResource(this.location);
            var2 = var3.asStream();
            BufferedImage var4 = ImageIO.read(var2);
            boolean var5 = false;
            boolean var6 = false;
            if (var3.hasMetadata()) {
                try {
                    TextureMetadata var7 = (TextureMetadata)var3.getMetadata("texture");
                    if (var7 != null) {
                        var5 = var7.hasBlur();
                        var6 = var7.isClamped();
                    }
                } catch (RuntimeException var11) {
                    LOGGER.warn("Failed reading metadata of: " + this.location, var11);
                }
            }

            TextureUtil.upload(this.getGlId(), var4, var5, var6);
        } finally {
            if (var2 != null) {
                var2.close();
            }
        }
    }
}

