package net.minecraft.client.render.texture;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.renderer.system.TextureUtil;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.math.MathHelper;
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
        try (
            Resource resource = resourceManager.getResource(this.baseLayerLocation);
            NativeImage nativeImage = NativeImage.read(resource.asStream());
            NativeImage nativeImage2 = new NativeImage(nativeImage.getWidth(), nativeImage.getHeight(), false);
        ) {
            nativeImage2.copyFrom(nativeImage);

            for (int i = 0; i < 17 && i < this.layerMaskPaths.size() && i < this.layerColors.size(); i++) {
                String string = this.layerMaskPaths.get(i);
                if (string != null) {
                    try (
                        Resource resource2 = resourceManager.getResource(new Identifier(string));
                        NativeImage nativeImage3 = NativeImage.read(resource2.asStream());
                    ) {
                        int j = this.layerColors.get(i).getTextureDiffuseColor();
                        if (nativeImage3.getWidth() == nativeImage2.getWidth() && nativeImage3.getHeight() == nativeImage2.getHeight()) {
                            for (int k = 0; k < nativeImage3.getHeight(); k++) {
                                for (int l = 0; l < nativeImage3.getWidth(); l++) {
                                    int m = nativeImage3.getPixelRGBA(l, k);
                                    if ((m & 0xFF000000) != 0) {
                                        int n = (m & 0xFF) << 24 & 0xFF000000;
                                        int o = nativeImage.getPixelRGBA(l, k);
                                        int p = MathHelper.mulARGB(o, j) & 16777215;
                                        nativeImage2.blendPixel(l, k, n | p);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            TextureUtil.prepareImage(this.getGlId(), nativeImage2.getWidth(), nativeImage2.getHeight());
            GlStateManager.pixelTransfer(3357, Float.MAX_VALUE);
            nativeImage2.upload(0, 0, 0, false);
            GlStateManager.pixelTransfer(3357, 0.0F);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load layered color mask image", iOException);
        }
    }
}

