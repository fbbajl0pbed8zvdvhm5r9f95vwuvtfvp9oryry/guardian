package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourceTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Identifier field_6555;

    public ResourceTexture(Identifier var1) {
        this.field_6555 = var1;
    }

    @Override
    public void load(ResourceManager var1) {
        this.clearGlId();
        InputStream var2 = null;

        try {
            Resource var3 = var1.getResource(this.field_6555);
            var2 = var3.getInputStream();
            BufferedImage var4 = ImageIO.read(var2);
            boolean var5 = false;
            boolean var6 = false;
            if (var3.hasMetadata()) {
                try {
                    TextureResourceMetadata var7 = (TextureResourceMetadata)var3.getMetadata("texture");
                    if (var7 != null) {
                        var5 = var7.method_5980();
                        var6 = var7.method_5981();
                    }
                } catch (RuntimeException var11) {
                    LOGGER.warn("Failed reading metadata of: " + this.field_6555, var11);
                }
            }

            TextureUtil.method_5860(this.getGlId(), var4, var5, var6);
        } finally {
            if (var2 != null) {
                var2.close();
            }
        }
    }
}

