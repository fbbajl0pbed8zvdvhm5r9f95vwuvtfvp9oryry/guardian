package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Stitcher__Holder implements Comparable {
    private final TextureAtlasSprite sprite;
    private final int width;
    private final int height;
    private boolean rotated;
    private float size = 1.0F;

    public Stitcher__Holder(TextureAtlasSprite var1) {
        this.sprite = var1;
        this.width = var1.getWidth();
        this.height = var1.getHeight();
        this.rotated = this.smallestFittingMinTexel(this.height) > this.smallestFittingMinTexel(this.width);
    }

    public TextureAtlasSprite getSprite() {
        return this.sprite;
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
        return (var1 >> 0) + ((var1 & 0) == 0 ? 0 : 1) << 0;
    }

    public void setSize(int var1) {
        if (this.width > var1 && this.height > var1) {
            this.size = (float)var1 / Math.min(this.width, this.height);
        }
    }

    @Override
    public String toString() {
        return "Holder{width=" + this.width + ", height=" + this.height + '}';
    }

    public int compareTo(Stitcher__Holder var1) {
        int var2;
        if (this.getHeight() == var1.getHeight()) {
            if (this.getWidth() == var1.getWidth()) {
                if (this.sprite.getName() == null) {
                    return var1.sprite.getName() == null ? 0 : -1;
                }

                return this.sprite.getName().compareTo(var1.sprite.getName());
            }

            var2 = this.getWidth() < var1.getWidth() ? 1 : -1;
        } else {
            var2 = this.getHeight() < var1.getHeight() ? 1 : -1;
        }

        return var2;
    }
}

