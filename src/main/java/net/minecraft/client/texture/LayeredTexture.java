package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class LayeredTexture extends AbstractTexture {
    private final String[] field_6554;

    public LayeredTexture(String... var1) {
        this.field_6554 = var1;
    }

    @Override
    public void load(ResourceManager var1) {
        BufferedImage var2 = null;

        try {
            for (String var6 : this.field_6554) {
                if (var6 != null) {
                    InputStream var7 = var1.getResource(new Identifier(var6)).getInputStream();
                    BufferedImage var8 = ImageIO.read(var7);
                    if (var2 == null) {
                        var2 = new BufferedImage(var8.getWidth(), var8.getHeight(), 2);
                        var2.createGraphics();
                    }

                    var2.getGraphics().drawImage(var8, 0, 0, null);
                }
            }
        } catch (IOException var9) {
            var9.printStackTrace();
            return;
        }

        TextureUtil.method_5858(this.getGlId(), var2);
    }
}

