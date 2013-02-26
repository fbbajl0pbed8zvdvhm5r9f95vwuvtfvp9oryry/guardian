package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SpriteHolder implements Comparable {
    private final Texture texture;
    private final int width;
    private final int height;
    private boolean rotated;
    private float size = 1.0F;

    public SpriteHolder(Texture var1) {
        this.texture = var1;
        this.width = var1.getWidth();
        this.height = var1.getHeight();
        this.rotated = this.smallestFittingMinTexel(this.height) > this.smallestFittingMinTexel(this.width);
    }

    public Texture getTexture() {
        return this.texture;
    }

    public int getWidth() {
        return this.rotated ? this.smallestFittingMinTexel((int)(this.height * this.size)) : this.smallestFittingMinTexel((int)(this.width * this.size));
    }

    public int getHeight() {
        return this.rotated ? this.smallestFittingMinTexel((int)(this.width * this.size)) : this.smallestFittingMinTexel((int)(this.height * this.size));
    }

    public void toggleRotated() {
        this.rotated = !this.rotated;
    }

    public boolean isRotated() {
        return this.rotated;
    }

    private int smallestFittingMinTexel(int var1) {
        return (var1 >> 4) + ((var1 & 15) == 0 ? 0 : 1) << 4;
    }

    public void setSize(int var1) {
        if (this.width > var1 && this.height > var1) {
            this.size = (float)var1 / Math.min(this.width, this.height);
        }
    }

    @Override
    public String toString() {
        return "TextureHolder{width=" + this.width + ", height=" + this.height + '}';
    }

    public int compareTo(SpriteHolder var1) {
        int var2;
        if (this.getHeight() == var1.getHeight()) {
            if (this.getWidth() == var1.getWidth()) {
                if (this.texture.getPath() == null) {
                    return var1.texture.getPath() == null ? 0 : -1;
                }

                return this.texture.getPath().compareTo(var1.texture.getPath());
            }

            var2 = this.getWidth() < var1.getWidth() ? 1 : -1;
        } else {
            var2 = this.getHeight() < var1.getHeight() ? 1 : -1;
        }

        return var2;
    }
}

