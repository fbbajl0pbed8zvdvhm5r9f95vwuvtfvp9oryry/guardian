package net.minecraft.client.render.texture;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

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
    private int f_10701740;
    private int f_26515457;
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
        this.f_10701740 = 0;
        this.f_26515457 = 0;
    }

    public void registerSprite(SpriteHolder var1) {
        if (this.holderSize > 0) {
            var1.setSize(this.holderSize);
        }

        this.sprites.add(var1);
    }

    public void rebuild(Map var1) {
        if (this.updateSize) {
            this.width = this.smallestEncompassingPowerOfTwo(this.width);
            this.height = this.smallestEncompassingPowerOfTwo(this.height);
        }

        this.texture = TextureRegistry.getInstance().register(1, this.width, this.height, 6408);
        this.texture.move(this.texture.getCoordinates(), -65536);
        List var2 = this.collectSprites();

        for (int var3 = 0; var3 < var2.size(); var3++) {
            TextureRegion var4 = (TextureRegion)var2.get(var3);
            if (var4.getSprite() != null) {
                Texture var5 = (Texture)var1.get(var4);
                this.texture.transferFromTexture(var4.getX(), var4.getY(), var5, var4.getSprite().isRotated());
            }
        }

        this.texture.setPath(this.name);
        TextureRegistry.getInstance().registerAtlas(this.name, this.texture);
    }

    public Texture getTexture() {
        return this.texture;
    }

    public int m_97417421() {
        SpriteHolder[] var1 = this.sprites.toArray(new SpriteHolder[this.sprites.size()]);
        Arrays.sort(var1);
        this.texture = null;
        this.f_10701740 = 0;
        this.f_26515457 = 0;

        for (int var2 = 0; var2 < var1.length; var2++) {
            SpriteHolder var3 = var1[var2];
            boolean var4 = this.addSprite(var3);
            if (!var4) {
                Minecraft.getLogger()
                    .log(
                        Level.WARNING,
                        "Warning: Unable to find room for texture '" + var3.m_58685381() + "'. Downscaling the largest textures and trying again."
                    );
                int var5 = var3.getWidth();
                int var6 = var3.getHeight();
                if (var5 > this.f_10701740) {
                    this.f_10701740 = var5;
                }

                if (var6 > this.f_26515457) {
                    this.f_26515457 = var6;
                }

                this.regions.clear();
                this.sprites.clear();
                if (this.f_10701740 == 16 && this.f_26515457 == 16) {
                    return 2;
                }

                return 1;
            }
        }

        return 0;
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
        boolean var3;
        if (this.updateSize) {
            int var4 = this.smallestEncompassingPowerOfTwo(this.width);
            int var5 = this.smallestEncompassingPowerOfTwo(this.height);
            int var6 = this.smallestEncompassingPowerOfTwo(this.width + var2);
            int var7 = this.smallestEncompassingPowerOfTwo(this.height + var2);
            boolean var8 = var6 <= this.maxWidth;
            boolean var9 = var7 <= this.maxHeight;
            if (!var8 && !var9) {
                return false;
            }

            int var10 = Math.max(var1.getHeight(), var1.getWidth());
            if (this.width == 0 && this.height == 0 && !var8 && this.smallestEncompassingPowerOfTwo(this.height + var10) > this.maxHeight) {
                return false;
            }

            boolean var11 = var4 != var6;
            boolean var12 = var5 != var7;
            if (var11 ^ var12) {
                var3 = !var11 && var8;
            } else {
                var3 = var8 && var4 <= var5;
            }
        } else {
            boolean var13 = this.width + var2 <= this.maxWidth;
            boolean var15 = this.height + var2 <= this.maxHeight;
            if (!var13 && !var15) {
                return false;
            }

            var3 = (this.width == 0 && this.height == 0 || this.width <= this.height) && var13;
        }

        TextureRegion var14;
        if (var3) {
            if (var1.getWidth() > var1.getHeight()) {
                var1.toggleRotated();
            }

            if (this.height == 0) {
                this.height = var1.getHeight();
            }

            var14 = new TextureRegion(this.width, 0, var1.getWidth(), this.height);
            this.width = this.width + var1.getWidth();
        } else {
            var14 = new TextureRegion(0, this.height, this.width, var1.getHeight());
            this.height = this.height + var1.getHeight();
        }

        int var16 = var1.getWidth();
        int var17 = var1.getHeight();
        if (var16 > this.f_10701740) {
            this.f_10701740 = var16;
        }

        if (var17 > this.f_26515457) {
            this.f_26515457 = var17;
        }

        var14.add(var1);
        this.regions.add(var14);
        return true;
    }
}

