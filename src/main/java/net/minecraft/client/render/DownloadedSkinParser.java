package net.minecraft.client.render;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DownloadedSkinParser implements BufferedImageSkinProvider {
    private int[] data;
    private int width;
    private int height;

    @Override
    public BufferedImage parseSkin(BufferedImage var1) {
        if (var1 == null) {
            return null;
        }

        this.width = 64;
        this.height = 32;
        BufferedImage var2 = new BufferedImage(this.width, this.height, 2);
        Graphics var3 = var2.getGraphics();
        var3.drawImage(var1, 0, 0, null);
        var3.dispose();
        this.data = ((DataBufferInt)var2.getRaster().getDataBuffer()).getData();
        this.setOpaque(0, 0, 32, 16);
        this.setTransparent(32, 0, 64, 32);
        this.setOpaque(0, 16, 64, 32);
        boolean var4 = false;

        for (int var5 = 32; var5 < 64; var5++) {
            for (int var6 = 0; var6 < 16; var6++) {
                int var7 = this.data[var5 + var6 * 64];
                if ((var7 >> 24 & 0xFF) < 128) {
                    var4 = true;
                }
            }
        }

        if (!var4) {
            for (int var9 = 32; var9 < 64; var9++) {
                for (int var10 = 0; var10 < 16; var10++) {
                    int var11 = this.data[var9 + var10 * 64];
                    if ((var11 >> 24 & 0xFF) < 128) {
                        var4 = true;
                    }
                }
            }
        }

        return var2;
    }

    private void setTransparent(int var1, int var2, int var3, int var4) {
        if (!this.hasTransparency(var1, var2, var3, var4)) {
            for (int var5 = var1; var5 < var3; var5++) {
                for (int var6 = var2; var6 < var4; var6++) {
                    this.data[var5 + var6 * this.width] = this.data[var5 + var6 * this.width] & 16777215;
                }
            }
        }
    }

    private void setOpaque(int var1, int var2, int var3, int var4) {
        for (int var5 = var1; var5 < var3; var5++) {
            for (int var6 = var2; var6 < var4; var6++) {
                this.data[var5 + var6 * this.width] = this.data[var5 + var6 * this.width] | 0xFF000000;
            }
        }
    }

    private boolean hasTransparency(int var1, int var2, int var3, int var4) {
        for (int var5 = var1; var5 < var3; var5++) {
            for (int var6 = var2; var6 < var4; var6++) {
                int var7 = this.data[var5 + var6 * this.width];
                if ((var7 >> 24 & 0xFF) < 128) {
                    return true;
                }
            }
        }

        return false;
    }
}

