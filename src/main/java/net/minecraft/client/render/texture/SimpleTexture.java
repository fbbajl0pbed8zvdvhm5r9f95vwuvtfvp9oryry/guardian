package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class SimpleTexture extends AbstractTexture {
    private final String location;
    private final boolean blur;
    private final boolean mipmap;

    public SimpleTexture(String var1) {
        this(var1, false, false);
    }

    public SimpleTexture(String var1, boolean var2, boolean var3) {
        this.location = var1;
        this.blur = var2;
        this.mipmap = var3;
    }

    @Override
    public void load(ResourceManager var1) {
        InputStream var2 = null;

        try {
            var2 = var1.getResource(this.location).asStream();
            BufferedImage var3 = ImageIO.read(var2);
            TextureUtil.upload(this.getGlId(), var3, this.blur, this.mipmap);
        } finally {
            if (var2 != null) {
                var2.close();
            }
        }
    }
}

