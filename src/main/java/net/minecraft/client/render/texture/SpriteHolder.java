package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SpriteHolder implements Comparable<SpriteHolder> {
    private String f_45879834;
    private final int width;
    private final int height;
    private boolean rotated;
    public float size = 1.0F;

    public SpriteHolder(String var1, int var2, int var3) {
        this.f_45879834 = var1;
        this.rotated = this.smallestFittingMinTexel(var3) > this.smallestFittingMinTexel(var2);
        this.width = var2;
        this.height = var3;
    }

    public int getWidth() {
        return this.rotated ? this.smallestFittingMinTexel((int)(this.height * this.size)) : this.smallestFittingMinTexel((int)(this.width * this.size));
    }

    public int getHeight() {
        return this.rotated ? this.smallestFittingMinTexel((int)(this.width * this.size)) : this.smallestFittingMinTexel((int)(this.height * this.size));
    }

    public String m_58685381() {
        return this.f_45879834;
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
        return "TextureHolder{name='" + this.f_45879834 + '\'' + ", width=" + this.width + ", height=" + this.height + '}';
    }

    public int compareTo(SpriteHolder var1) {
        int var2;
        if (this.getHeight() == var1.getHeight()) {
            if (this.getWidth() == var1.getWidth()) {
                if (this.f_45879834 == null && var1.f_45879834 != null) {
                    return -1;
                }

                if (this.f_45879834 == null && var1.f_45879834 == null) {
                    return 0;
                }

                return this.f_45879834.compareTo(var1.f_45879834);
            }

            var2 = this.getWidth() < var1.getWidth() ? 1 : -1;
        } else {
            var2 = this.getHeight() < var1.getHeight() ? 1 : -1;
        }

        return var2;
    }
}

