package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceManager;

@Environment(EnvType.CLIENT)
public class NativeImageBackedTexture extends AbstractTexture {
    private final int[] pixels;
    private final int width;
    private final int height;

    public NativeImageBackedTexture(BufferedImage var1) {
        this(var1.getWidth(), var1.getHeight());
        var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), this.pixels, 0, var1.getWidth());
        this.upload();
    }

    public NativeImageBackedTexture(int var1, int var2) {
        this.width = var1;
        this.height = var2;
        this.pixels = new int[var1 * var2];
        TextureUtil.prepareImage(this.getGlId(), var1, var2);
    }

    @Override
    public void load(ResourceManager var1) {
    }

    public void upload() {
        TextureUtil.method_5861(this.getGlId(), this.pixels, this.width, this.height);
    }

    public int[] getPixels() {
        return this.pixels;
    }
}

