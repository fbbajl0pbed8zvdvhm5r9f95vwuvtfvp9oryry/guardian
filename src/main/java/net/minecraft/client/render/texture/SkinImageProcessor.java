package net.minecraft.client.render.texture;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SkinImageProcessor implements HttpImageProcessor {
    private int[] data;
    private int width;
    private int height;

    @Override
    public BufferedImage process(BufferedImage bufferedImage) {
        if (bufferedImage == null) {
            return null;
        }

        this.width = 64;
        this.height = 64;
        BufferedImage bufferedImage2 = new BufferedImage(this.width, this.height, 2);
        Graphics graphics = bufferedImage2.getGraphics();
        graphics.drawImage(bufferedImage, 0, 0, null);
        if (bufferedImage.getHeight() == 32) {
            graphics.drawImage(bufferedImage2, 24, 48, 20, 52, 4, 16, 8, 20, null);
            graphics.drawImage(bufferedImage2, 28, 48, 24, 52, 8, 16, 12, 20, null);
            graphics.drawImage(bufferedImage2, 20, 52, 16, 64, 8, 20, 12, 32, null);
            graphics.drawImage(bufferedImage2, 24, 52, 20, 64, 4, 20, 8, 32, null);
            graphics.drawImage(bufferedImage2, 28, 52, 24, 64, 0, 20, 4, 32, null);
            graphics.drawImage(bufferedImage2, 32, 52, 28, 64, 12, 20, 16, 32, null);
            graphics.drawImage(bufferedImage2, 40, 48, 36, 52, 44, 16, 48, 20, null);
            graphics.drawImage(bufferedImage2, 44, 48, 40, 52, 48, 16, 52, 20, null);
            graphics.drawImage(bufferedImage2, 36, 52, 32, 64, 48, 20, 52, 32, null);
            graphics.drawImage(bufferedImage2, 40, 52, 36, 64, 44, 20, 48, 32, null);
            graphics.drawImage(bufferedImage2, 44, 52, 40, 64, 40, 20, 44, 32, null);
            graphics.drawImage(bufferedImage2, 48, 52, 44, 64, 52, 20, 56, 32, null);
        }

        graphics.dispose();
        this.data = ((DataBufferInt)bufferedImage2.getRaster().getDataBuffer()).getData();
        this.setOpaque(0, 0, 32, 16);
        this.setTransparent(32, 0, 64, 32);
        this.setOpaque(0, 16, 64, 32);
        this.setTransparent(0, 32, 16, 48);
        this.setTransparent(16, 32, 40, 48);
        this.setTransparent(40, 32, 56, 48);
        this.setTransparent(0, 48, 16, 64);
        this.setOpaque(16, 48, 48, 64);
        this.setTransparent(48, 48, 64, 64);
        return bufferedImage2;
    }

    @Override
    public void onTextureDownloaded() {
    }

    private void setTransparent(int i, int j, int k, int l) {
        if (!this.hasTransperancy(i, j, k, l)) {
            for (int m = i; m < k; m++) {
                for (int n = j; n < l; n++) {
                    this.data[m + n * this.width] = this.data[m + n * this.width] & 16777215;
                }
            }
        }
    }

    private void setOpaque(int i, int j, int k, int l) {
        for (int m = i; m < k; m++) {
            for (int n = j; n < l; n++) {
                this.data[m + n * this.width] = this.data[m + n * this.width] | 0xFF000000;
            }
        }
    }

    private boolean hasTransperancy(int i, int j, int k, int l) {
        for (int m = i; m < k; m++) {
            for (int n = j; n < l; n++) {
                int o = this.data[m + n * this.width];
                if ((o >> 24 & 0xFF) < 128) {
                    return true;
                }
            }
        }

        return false;
    }
}

