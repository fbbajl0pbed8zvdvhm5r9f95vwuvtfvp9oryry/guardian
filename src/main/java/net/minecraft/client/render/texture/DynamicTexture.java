package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class DynamicTexture extends AbstractTexture {
    private final int[] pixels;
    private final int width;
    private final int height;

    public DynamicTexture(int var1, int var2) {
        this.width = var1;
        this.height = var2;
        this.pixels = new int[var1 * var2];
        TextureUtil.prepare(this.getGlId(), var1, var2);
    }

    @Override
    public void load(ResourceManager var1) {
    }

    public void upload() {
        int var1 = this.getGlId();
        TextureUtil.uploadTexture(var1, this.pixels, this.width, this.height);
    }

    public int[] getPixels() {
        return this.pixels;
    }
}

