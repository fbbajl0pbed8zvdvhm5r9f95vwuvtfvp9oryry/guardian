package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DrawableTexture implements AutoCloseable {
    private final TextureType type;
    private final int width;
    private final int height;
    private final int mipLevels;
    private final String name;
    protected TextureClampMode clampedU = TextureClampMode.REPEAT;
    protected TextureClampMode clampedV = TextureClampMode.REPEAT;
    protected FilteredTexture nearFilter = FilteredTexture.NEAREST;
    protected FilteredTexture farFilter = FilteredTexture.LINEAR;
    protected boolean hasMipmap = true;

    public DrawableTexture(String name, TextureType type, int width, int height, int mipLevels) {
        this.name = name;
        this.type = type;
        this.width = width;
        this.height = height;
        this.mipLevels = mipLevels;
    }

    public int getMippedWidth(int mipLevel) {
        return this.width >> mipLevel;
    }

    public int getMippedHeight(int mipLevel) {
        return this.height >> mipLevel;
    }

    public int getMipLevels() {
        return this.mipLevels;
    }

    public TextureType getType() {
        return this.type;
    }

    public void setClamp(TextureClampMode uv) {
        this.setClamp(uv, uv);
    }

    public void setClamp(TextureClampMode u, TextureClampMode v) {
        this.clampedU = u;
        this.clampedV = v;
    }

    public void setFilter(FilteredTexture all, boolean hasMipMap) {
        this.setFilter(all, all, hasMipMap);
    }

    public void setFilter(FilteredTexture near, FilteredTexture far, boolean hasMipMap) {
        this.nearFilter = near;
        this.farFilter = far;
        this.hasMipmap = hasMipMap;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public abstract void close();
}

