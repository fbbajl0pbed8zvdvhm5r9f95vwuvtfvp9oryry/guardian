package net.minecraft.client.render.texture;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredColorMaskTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Identifier baseLayerLocation;
    private final List layerMaskPaths;
    private final List layerColors;

    public LayeredColorMaskTexture(Identifier var1, List var2, List var3) {
        this.baseLayerLocation = var1;
        this.layerMaskPaths = var2;
        this.layerColors = var3;
    }

    @Override
    public void load(ResourceManager var1) {
        this.clearGlId();

        BufferedImage var2;
        try {
            BufferedImage var3 = TextureUtil.readImage(var1.getResource(this.baseLayerLocation).asStream());
            var2 = new BufferedImage(var3.getWidth(), var3.getHeight(), var3.getType());
            Graphics var4 = var2.getGraphics();
            var4.drawImage(var3, 0, 0, null);

            for (int var5 = 0; var5 < this.layerMaskPaths.size() && var5 < this.layerColors.size(); var5++) {
                String var6 = (String)this.layerMaskPaths.get(var5);
                MapColor var7 = ((DyeColor)this.layerColors.get(var5)).getMapColor();
                if (var6 != null) {
                    InputStream var8 = var1.getResource(new Identifier(var6)).asStream();
                    BufferedImage var9 = TextureUtil.readImage(var8);
                    if (var9.getWidth() == var2.getWidth() && var9.getHeight() == var2.getHeight() && var9.getType() == 6) {
                        for (int var10 = 0; var10 < var9.getHeight(); var10++) {
                            for (int var11 = 0; var11 < var9.getWidth(); var11++) {
                                int var12 = var9.getRGB(var11, var10);
                                if ((var12 & 0xFF000000) != 0) {
                                    int var13 = (var12 & 0xFF0000) << 8 & 0xFF000000;
                                    int var14 = var3.getRGB(var11, var10);
                                    int var15 = MathHelper.mulARGB(var14, var7.color) & 16777215;
                                    var9.setRGB(var11, var10, var13 | var15);
                                }
                            }
                        }

                        var2.getGraphics().drawImage(var9, 0, 0, null);
                    }
                }
            }
        } catch (IOException var16) {
            LOGGER.error("Couldn't load layered image", var16);
            return;
        }

        TextureUtil.uploadTexture(this.getGlId(), var2);
    }
}

