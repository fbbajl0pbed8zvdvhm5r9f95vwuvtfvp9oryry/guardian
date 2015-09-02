package net.minecraft.client.render.texture;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredColorMaskTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Identifier baseLayerLocation;
    private final List<String> layerMaskPaths;
    private final List<DyeColor> layerColors;

    public LayeredColorMaskTexture(Identifier identifier, List<String> list, List<DyeColor> list2) {
        this.baseLayerLocation = identifier;
        this.layerMaskPaths = list;
        this.layerColors = list2;
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        this.clearGlId();
        Resource resource = null;

        BufferedImage bufferedImage2;
        label198: {
            try {
                resource = resourceManager.getResource(this.baseLayerLocation);
                BufferedImage bufferedImage = TextureUtil.readImage(resource.asStream());
                int i = bufferedImage.getType();
                if (i == 0) {
                    i = 6;
                }

                bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), i);
                Graphics graphics = bufferedImage2.getGraphics();
                graphics.drawImage(bufferedImage, 0, 0, null);
                int j = 0;

                while (true) {
                    if (j >= 17 || j >= this.layerMaskPaths.size() || j >= this.layerColors.size()) {
                        break label198;
                    }

                    Resource resource2 = null;

                    try {
                        String string = this.layerMaskPaths.get(j);
                        MapColor mapColor = this.layerColors.get(j).getMapColor();
                        if (string != null) {
                            resource2 = resourceManager.getResource(new Identifier(string));
                            BufferedImage bufferedImage3 = TextureUtil.readImage(resource2.asStream());
                            if (bufferedImage3.getWidth() == bufferedImage2.getWidth()
                                && bufferedImage3.getHeight() == bufferedImage2.getHeight()
                                && bufferedImage3.getType() == 6) {
                                for (int k = 0; k < bufferedImage3.getHeight(); k++) {
                                    for (int l = 0; l < bufferedImage3.getWidth(); l++) {
                                        int m = bufferedImage3.getRGB(l, k);
                                        if ((m & 0xFF000000) != 0) {
                                            int n = (m & 0xFF0000) << 8 & 0xFF000000;
                                            int o = bufferedImage.getRGB(l, k);
                                            int p = MathHelper.mulARGB(o, mapColor.color) & 16777215;
                                            bufferedImage3.setRGB(l, k, n | p);
                                        }
                                    }
                                }

                                bufferedImage2.getGraphics().drawImage(bufferedImage3, 0, 0, null);
                            }
                        }
                    } finally {
                        IOUtils.closeQuietly(resource2);
                    }

                    j++;
                }
            } catch (IOException iOException) {
                LOGGER.error("Couldn't load layered image", iOException);
            } finally {
                IOUtils.closeQuietly(resource);
            }

            return;
        }

        TextureUtil.uploadTexture(this.getGlId(), bufferedImage2);
    }
}

