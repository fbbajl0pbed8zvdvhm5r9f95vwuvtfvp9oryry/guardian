package net.minecraft.client.render.texture;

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
    private int width = 0;
    private int height = 0;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean updateSize;
    private final int holderSize;
    private Texture texture;
    private final String name;

    public Stitcher(String var1, int var2, int var3, boolean var4) {
        this(var1, var2, var3, var4, 0);
    }

    public Stitcher(String var1, int var2, int var3, boolean var4, int var5) {
        this.name = var1;
        this.maxWidth = var2;
        this.maxHeight = var3;
        this.updateSize = var4;
        this.holderSize = var5;
    }

    public void registerSprite(SpriteHolder var1) {
        if (this.holderSize > 0) {
            var1.setSize(this.holderSize);
        }

        this.sprites.add(var1);
    }

    public Texture rebuild() {
        if (this.updateSize) {
            this.width = this.smallestEncompassingPowerOfTwo(this.width);
            this.height = this.smallestEncompassingPowerOfTwo(this.height);
        }

        this.texture = TextureRegistry.getInstance().register(this.name, 1, this.width, this.height, 6408);
        this.texture.move(this.texture.getCoordinates(), -65536);
        List var1 = this.collectSprites();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            TextureRegion var3 = (TextureRegion)var1.get(var2);
            SpriteHolder var4 = var3.getSprite();
            this.texture.transferFromTexture(var3.getX(), var3.getY(), var4.getTexture(), var4.isRotated());
        }

        TextureRegistry.getInstance().registerAtlas(this.name, this.texture);
        return this.texture;
    }

    public void stitch() {
        SpriteHolder[] var1 = this.sprites.toArray(new SpriteHolder[this.sprites.size()]);
        Arrays.sort(var1);
        this.texture = null;

        for (int var2 = 0; var2 < var1.length; var2++) {
            SpriteHolder var3 = var1[var2];
            if (!this.addSprite(var3)) {
                throw new StitcherException(var3);
            }
        }
    }

    public List collectSprites() {
        ArrayList var1 = new ArrayList();

        for (TextureRegion var3 : this.regions) {
            var3.collectRegions(var1);
        }

        return var1;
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

    private boolean addSprite(SpriteHolder var1) {
        for (int var2 = 0; var2 < this.regions.size(); var2++) {
            if (((TextureRegion)this.regions.get(var2)).add(var1)) {
                return true;
            }

            var1.toggleRotated();
            if (((TextureRegion)this.regions.get(var2)).add(var1)) {
                return true;
            }

            var1.toggleRotated();
        }

        return this.expand(var1);
    }

    private boolean expand(SpriteHolder var1) {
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

        TextureRegion var15;
        if (var4) {
            if (var1.getWidth() > var1.getHeight()) {
                var1.toggleRotated();
            }

            if (this.height == 0) {
                this.height = var1.getHeight();
            }

            var15 = new TextureRegion(this.width, 0, var1.getWidth(), this.height);
            this.width = this.width + var1.getWidth();
        } else {
            var15 = new TextureRegion(0, this.height, this.width, var1.getHeight());
            this.height = this.height + var1.getHeight();
        }

        var15.add(var1);
        this.regions.add(var15);
        return true;
    }
}

