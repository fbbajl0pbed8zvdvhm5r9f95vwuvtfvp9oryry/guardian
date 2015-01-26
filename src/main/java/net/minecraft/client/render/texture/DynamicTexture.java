package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class DynamicTexture extends AbstractTexture {
    private final int[] pixels;
    private final int width;
    private final int height;

    public DynamicTexture(BufferedImage bufferedImage) {
        this(bufferedImage.getWidth(), bufferedImage.getHeight());
        bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), this.pixels, 0, bufferedImage.getWidth());
        this.upload();
    }

    public DynamicTexture(int i, int j) {
        this.width = i;
        this.height = j;
        this.pixels = new int[i * j];
        TextureUtil.prepare(this.getGlId(), i, j);
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
    }

    public void upload() {
        TextureUtil.uploadTexture(this.getGlId(), this.pixels, this.width, this.height);
    }

    public int[] getPixels() {
        return this.pixels;
    }
}

