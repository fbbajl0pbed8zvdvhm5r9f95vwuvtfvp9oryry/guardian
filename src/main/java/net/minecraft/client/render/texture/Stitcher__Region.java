package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Stitcher__Region {
    private final int originX;
    private final int originY;
    private final int width;
    private final int height;
    private List subSlots;
    private Stitcher__Holder sprite;

    public Stitcher__Region(int var1, int var2, int var3, int var4) {
        this.originX = var1;
        this.originY = var2;
        this.width = var3;
        this.height = var4;
    }

    public Stitcher__Holder getSprite() {
        return this.sprite;
    }

    public int getX() {
        return this.originX;
    }

    public int getY() {
        return this.originY;
    }

    public boolean add(Stitcher__Holder var1) {
        if (this.sprite != null) {
            return false;
        }

        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        if (var2 <= this.width && var3 <= this.height) {
            if (var2 == this.width && var3 == this.height) {
                this.sprite = var1;
                return true;
            }

            if (this.subSlots == null) {
                this.subSlots = Lists.newArrayListWithCapacity(1);
                this.subSlots.add(new Stitcher__Region(this.originX, this.originY, var2, var3));
                int var4 = this.width - var2;
                int var5 = this.height - var3;
                if (var5 > 0 && var4 > 0) {
                    int var6 = Math.max(this.height, var4);
                    int var7 = Math.max(this.width, var5);
                    if (var6 >= var7) {
                        this.subSlots.add(new Stitcher__Region(this.originX, this.originY + var3, var2, var5));
                        this.subSlots.add(new Stitcher__Region(this.originX + var2, this.originY, var4, this.height));
                    } else {
                        this.subSlots.add(new Stitcher__Region(this.originX + var2, this.originY, var4, var3));
                        this.subSlots.add(new Stitcher__Region(this.originX, this.originY + var3, this.width, var5));
                    }
                } else if (var4 == 0) {
                    this.subSlots.add(new Stitcher__Region(this.originX, this.originY + var3, var2, var5));
                } else if (var5 == 0) {
                    this.subSlots.add(new Stitcher__Region(this.originX + var2, this.originY, var4, var3));
                }
            }

            for (Stitcher__Region var9 : this.subSlots) {
                if (var9.add(var1)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public void collectRegions(List var1) {
        if (this.sprite != null) {
            var1.add(this);
        } else if (this.subSlots != null) {
            for (Stitcher__Region var3 : this.subSlots) {
                var3.collectRegions(var1);
            }
        }
    }

    @Override
    public String toString() {
        return "Slot{originX="
            + this.originX
            + ", originY="
            + this.originY
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", texture="
            + this.sprite
            + ", subSlots="
            + this.subSlots
            + '}';
    }
}

