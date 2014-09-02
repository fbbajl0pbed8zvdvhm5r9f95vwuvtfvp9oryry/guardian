package net.minecraft.client.texture;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ColorMaskTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Identifier identifier;
    private final List names;
    private final List colors;

    public ColorMaskTexture(Identifier var1, List var2, List var3) {
        this.identifier = var1;
        this.names = var2;
        this.colors = var3;
    }

    @Override
    public void load(ResourceManager var1) {
        this.clearGlId();

        BufferedImage var2;
        try {
            BufferedImage var3 = TextureUtil.create(var1.getResource(this.identifier).getInputStream());
            int var4 = var3.getType();
            if (var4 == 0) {
                var4 = 6;
            }

            var2 = new BufferedImage(var3.getWidth(), var3.getHeight(), var4);
            Graphics var5 = var2.getGraphics();
            var5.drawImage(var3, 0, 0, null);

            for (int var6 = 0; var6 < this.names.size() && var6 < this.colors.size(); var6++) {
                String var7 = (String)this.names.get(var6);
                MaterialColor var8 = ((DyeColor)this.colors.get(var6)).getMaterialColor();
                if (var7 != null) {
                    InputStream var9 = var1.getResource(new Identifier(var7)).getInputStream();
                    BufferedImage var10 = TextureUtil.create(var9);
                    if (var10.getWidth() == var2.getWidth() && var10.getHeight() == var2.getHeight() && var10.getType() == 6) {
                        for (int var11 = 0; var11 < var10.getHeight(); var11++) {
                            for (int var12 = 0; var12 < var10.getWidth(); var12++) {
                                int var13 = var10.getRGB(var12, var11);
                                if ((var13 & 0xFF000000) != 0) {
                                    int var14 = (var13 & 0xFF0000) << 8 & 0xFF000000;
                                    int var15 = var3.getRGB(var12, var11);
                                    int var16 = MathHelper.multiplyColors(var15, var8.color) & 16777215;
                                    var10.setRGB(var12, var11, var14 | var16);
                                }
                            }
                        }

                        var2.getGraphics().drawImage(var10, 0, 0, null);
                    }
                }
            }
        } catch (IOException var17) {
            LOGGER.error("Couldn't load layered image", var17);
            return;
        }

        TextureUtil.method_5858(this.getGlId(), var2);
    }
}

