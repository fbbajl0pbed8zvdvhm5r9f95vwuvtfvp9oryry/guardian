package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Stitcher {
    private final Set sprites = new HashSet(256);
    private final List regions = new ArrayList(256);
    private int width;
    private int height;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean updateSize;
    private final int holderSize;

    public Stitcher(int var1, int var2, boolean var3) {
        this(var1, var2, var3, 0);
    }

    public Stitcher(int var1, int var2, boolean var3, int var4) {
        this.maxWidth = var1;
        this.maxHeight = var2;
        this.updateSize = var3;
        this.holderSize = var4;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void registerSprite(TextureAtlasSprite var1) {
        Stitcher__Holder var2 = new Stitcher__Holder(var1);
        if (this.holderSize > 0) {
            var2.setSize(this.holderSize);
        }

        this.sprites.add(var2);
    }

    public void stitch() {
        Stitcher__Holder[] var1 = this.sprites.toArray(new Stitcher__Holder[this.sprites.size()]);
        Arrays.sort(var1);

        for (Stitcher__Holder var5 : var1) {
            if (!this.addSprite(var5)) {
                String var6 = String.format(
                    "Unable to fit: %s - size: %dx%d - Maybe try a lowerresolution texturepack?",
                    var5.getSprite().getName(),
                    var5.getSprite().getWidth(),
                    var5.getSprite().getHeight()
                );
                throw new StitcherException(var5, var6);
            }
        }

        if (this.updateSize) {
            this.width = this.smallestEncompassingPowerOfTwo(this.width);
            this.height = this.smallestEncompassingPowerOfTwo(this.height);
        }
    }

    public List collectSprites() {
        ArrayList var1 = Lists.newArrayList();

        for (Stitcher__Region var3 : this.regions) {
            var3.collectRegions(var1);
        }

        ArrayList var7 = Lists.newArrayList();

        for (Stitcher__Region var4 : var1) {
            Stitcher__Holder var5 = var4.getSprite();
            TextureAtlasSprite var6 = var5.getSprite();
            var6.init(this.width, this.height, var4.getX(), var4.getY(), var5.isRotated());
            var7.add(var6);
        }

        return var7;
    }

    private int smallestEncompassingPowerOfTwo(int var1) {
        int var2 = var1 - 1;
        var2 |= var2 >> 1;
        var2 |= var2 >> 2;
        var2 |= var2 >> 4;
        var2 |= var2 >> 8;
        var2 |= var2 >> 16;
        return var2 + 1;
    }

    private boolean addSprite(Stitcher__Holder var1) {
        for (int var2 = 0; var2 < this.regions.size(); var2++) {
            if (((Stitcher__Region)this.regions.get(var2)).add(var1)) {
                return true;
            }

            var1.toggleRotated();
            if (((Stitcher__Region)this.regions.get(var2)).add(var1)) {
                return true;
            }

            var1.toggleRotated();
        }

        return this.expand(var1);
    }

    private boolean expand(Stitcher__Holder var1) {
        int var2 = Math.min(var1.getHeight(), var1.getWidth());
        boolean var3 = this.width == 0 && this.height == 0;
        boolean var4;
        if (this.updateSize) {
            int var5 = this.smallestEncompassingPowerOfTwo(this.width);
            int var6 = this.smallestEncompassingPowerOfTwo(this.height);
            int var7 = this.smallestEncompassingPowerOfTwo(this.width + var2);
            int var8 = this.smallestEncompassingPowerOfTwo(this.height + var2);
            boolean var9 = var7 <= this.maxWidth;
            boolean var10 = var8 <= this.maxHeight;
            if (!var9 && !var10) {
                return false;
            }

            int var11 = Math.max(var1.getHeight(), var1.getWidth());
            if (var3 && !var9 && this.smallestEncompassingPowerOfTwo(this.height + var11) > this.maxHeight) {
                return false;
            }

            boolean var12 = var5 != var7;
            boolean var13 = var6 != var8;
            if (var12 ^ var13) {
                var4 = var12 && var9;
            } else {
                var4 = var9 && var5 <= var6;
            }
        } else {
            boolean var14 = this.width + var2 <= this.maxWidth;
            boolean var16 = this.height + var2 <= this.maxHeight;
            if (!var14 && !var16) {
                return false;
            }

            var4 = (var3 || this.width <= this.height) && var14;
        }

        Stitcher__Region var15;
        if (var4) {
            if (var1.getWidth() > var1.getHeight()) {
                var1.toggleRotated();
            }

            if (this.height == 0) {
                this.height = var1.getHeight();
            }

            var15 = new Stitcher__Region(this.width, 0, var1.getWidth(), this.height);
            this.width = this.width + var1.getWidth();
        } else {
            var15 = new Stitcher__Region(0, this.height, this.width, var1.getHeight());
            this.height = this.height + var1.getHeight();
        }

        var15.add(var1);
        this.regions.add(var15);
        return true;
    }
}

