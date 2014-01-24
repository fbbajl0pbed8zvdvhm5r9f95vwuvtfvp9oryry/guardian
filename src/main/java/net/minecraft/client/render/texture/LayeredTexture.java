package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public final List paths;

    public LayeredTexture(String... var1) {
        this.paths = Lists.newArrayList(var1);
    }

    @Override
    public void load(ResourceManager var1) {
        this.clearGlId();
        BufferedImage var2 = null;

        try {
            for (String var4 : this.paths) {
                if (var4 != null) {
                    InputStream var5 = var1.getResource(new Identifier(var4)).asStream();
                    BufferedImage var6 = ImageIO.read(var5);
                    if (var2 == null) {
                        var2 = new BufferedImage(var6.getWidth(), var6.getHeight(), 2);
                    }

                    var2.getGraphics().drawImage(var6, 0, 0, null);
                }
            }
        } catch (IOException var7) {
            LOGGER.error("Couldn't load layered image", var7);
            return;
        }

        TextureUtil.uploadTexture(this.getGlId(), var2);
    }
}

