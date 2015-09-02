package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public final List<String> paths;

    public LayeredTexture(String... strings) {
        this.paths = Lists.newArrayList(strings);
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        this.clearGlId();
        BufferedImage bufferedImage = null;

        for (String string : this.paths) {
            Resource resource = null;

            try {
                if (string != null) {
                    resource = resourceManager.getResource(new Identifier(string));
                    BufferedImage bufferedImage2 = TextureUtil.readImage(resource.asStream());
                    if (bufferedImage == null) {
                        bufferedImage = new BufferedImage(bufferedImage2.getWidth(), bufferedImage2.getHeight(), 2);
                    }

                    bufferedImage.getGraphics().drawImage(bufferedImage2, 0, 0, null);
                }
                continue;
            } catch (IOException iOException) {
                LOGGER.error("Couldn't load layered image", iOException);
            } finally {
                IOUtils.closeQuietly(resource);
            }

            return;
        }

        TextureUtil.uploadTexture(this.getGlId(), bufferedImage);
    }
}

