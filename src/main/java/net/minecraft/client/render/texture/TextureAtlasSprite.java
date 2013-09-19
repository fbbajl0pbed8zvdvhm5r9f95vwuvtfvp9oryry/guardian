package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.metadata.AnimationFrame;
import net.minecraft.client.resource.metadata.AnimationMetadata;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite implements Sprite {
    private final String name;
    protected List frames = Lists.newArrayList();
    private AnimationMetadata animation;
    protected boolean rotated;
    private boolean anisotropicFiltering;
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    private float uMin;
    private float uMax;
    private float vMin;
    private float vMax;
    protected int activeFrame;
    protected int frameTicks;

    protected TextureAtlasSprite(String var1) {
        this.name = var1;
    }

    public void init(int var1, int var2, int var3, int var4, boolean var5) {
        this.x = var3;
        this.y = var4;
        this.rotated = var5;
        float var6 = (float)(0.01F / var1);
        float var7 = (float)(0.01F / var2);
        this.uMin = var3 / (float)var1 + var6;
        this.uMax = (var3 + this.width) / (float)var1 - var6;
        this.vMin = (float)var4 / var2 + var7;
        this.vMax = (float)(var4 + this.height) / var2 - var7;
        if (this.anisotropicFiltering) {
            float var8 = 8.0F / var1;
            float var9 = 8.0F / var2;
            this.uMin += var8;
            this.uMax -= var8;
            this.vMin += var9;
            this.vMax -= var9;
        }
    }

    public void set(TextureAtlasSprite var1) {
        this.x = var1.x;
        this.y = var1.y;
        this.width = var1.width;
        this.height = var1.height;
        this.rotated = var1.rotated;
        this.uMin = var1.uMin;
        this.uMax = var1.uMax;
        this.vMin = var1.vMin;
        this.vMax = var1.vMax;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public float getUMin() {
        return this.uMin;
    }

    @Override
    public float getUMax() {
        return this.uMax;
    }

    @Override
    public float getU(double var1) {
        float var3 = this.uMax - this.uMin;
        return this.uMin + var3 * (float)var1 / 16.0F;
    }

    @Override
    public float getVMin() {
        return this.vMin;
    }

    @Override
    public float getVMax() {
        return this.vMax;
    }

    @Override
    public float getV(double var1) {
        float var3 = this.vMax - this.vMin;
        return this.vMin + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public String getName() {
        return this.name;
    }

    public void tick() {
        this.frameTicks++;
        if (this.frameTicks >= this.animation.getFrameTime(this.activeFrame)) {
            int var1 = this.animation.getFrameIndex(this.activeFrame);
            int var2 = this.animation.getFrameCount() == 0 ? this.frames.size() : this.animation.getFrameCount();
            this.activeFrame = (this.activeFrame + 1) % var2;
            this.frameTicks = 0;
            int var3 = this.animation.getFrameIndex(this.activeFrame);
            if (var1 != var3 && var3 >= 0 && var3 < this.frames.size()) {
                TextureUtil.upload((int[][])this.frames.get(var3), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }

    public int[][] getFrame(int var1) {
        return (int[][])this.frames.get(var1);
    }

    public int getFrameCount() {
        return this.frames.size();
    }

    public void setWidth(int var1) {
        this.width = var1;
    }

    public void setHeight(int var1) {
        this.height = var1;
    }

    public void load(Resource var1, int var2, boolean var3) {
        this.clear();
        this.anisotropicFiltering = var3;
        InputStream var4 = var1.asStream();
        AnimationMetadata var5 = (AnimationMetadata)var1.getMetadata("animation");
        BufferedImage var6 = ImageIO.read(var4);
        int var7 = var6.getWidth();
        int var8 = var6.getHeight();
        this.width = var7;
        this.height = var8;
        if (var3) {
            this.width += 16;
            this.height += 16;
        }

        int[] var9 = new int[var8 * var7];
        var6.getRGB(0, 0, var7, var8, var9, 0, var7);
        if (var5 == null) {
            if (var8 != var7) {
                throw new RuntimeException("broken aspect ratio and not an animation");
            }

            this.interpolateColor(var9);
            this.frames.add(TextureUtil.generateMipmaps(var2, this.width, this.applyAnisotropicFiltering(var9, var7)));
        } else {
            int var10 = var8 / var7;
            int var11 = var7;
            int var12 = var7;
            this.height = this.width;
            if (var5.getFrameCount() > 0) {
                for (int var14 : var5.getUniqueFrameIndices()) {
                    if (var14 >= var10) {
                        throw new RuntimeException("invalid frameindex " + var14);
                    }

                    this.expandFrames(var14);
                    this.frames
                        .set(var14, TextureUtil.generateMipmaps(var2, this.width, this.applyAnisotropicFiltering(resize(var9, var11, var12, var14), var11)));
                }

                this.animation = var5;
            } else {
                ArrayList var15 = Lists.newArrayList();

                for (int var16 = 0; var16 < var10; var16++) {
                    this.frames.add(TextureUtil.generateMipmaps(var2, this.width, this.applyAnisotropicFiltering(resize(var9, var11, var12, var16), var11)));
                    var15.add(new AnimationFrame(var16, -1));
                }

                this.animation = new AnimationMetadata(var15, this.width, this.height, var5.getDefaultFrameTime());
            }
        }
    }

    private void interpolateColor(int[] var1) {
        int var2 = 0;
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = 0; var6 < var1.length; var6++) {
            if ((var1[var6] & 0xFF000000) != 0) {
                var3 += var1[var6] >> 16 & 0xFF;
                var4 += var1[var6] >> 8 & 0xFF;
                var5 += var1[var6] >> 0 & 0xFF;
                var2++;
            }
        }

        if (var2 != 0) {
            var3 /= var2;
            var4 /= var2;
            var5 /= var2;

            for (int var10 = 0; var10 < var1.length; var10++) {
                if ((var1[var10] & 0xFF000000) == 0) {
                    var1[var10] = var3 << 16 | var4 << 8 | var5;
                }
            }
        }
    }

    private int[] applyAnisotropicFiltering(int[] var1, int var2) {
        if (!this.anisotropicFiltering) {
            return var1;
        }

        int[] var3 = new int[this.width * this.height];
        System.arraycopy(var1, 0, var3, 0, var1.length);
        return TextureUtil.setTextureFrames(var3, var2, var1.length / var2);
    }

    private void expandFrames(int var1) {
        if (this.frames.size() <= var1) {
            for (int var2 = this.frames.size(); var2 <= var1; var2++) {
                this.frames.add(null);
            }
        }
    }

    private static int[] resize(int[] var0, int var1, int var2, int var3) {
        int[] var4 = new int[var1 * var2];
        System.arraycopy(var0, var3 * var4.length, var4, 0, var4.length);
        return var4;
    }

    public void clearFrames() {
        this.frames.clear();
    }

    public boolean isAnimated() {
        return this.animation != null;
    }

    public void setFrames(List var1) {
        this.frames = var1;
    }

    private void clear() {
        this.animation = null;
        this.setFrames(Lists.newArrayList());
        this.activeFrame = 0;
        this.frameTicks = 0;
    }

    @Override
    public String toString() {
        return "TextureAtlasSprite{name='"
            + this.name
            + '\''
            + ", frameCount="
            + this.frames.size()
            + ", rotated="
            + this.rotated
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", height="
            + this.height
            + ", width="
            + this.width
            + ", u0="
            + this.uMin
            + ", u1="
            + this.uMax
            + ", v0="
            + this.vMin
            + ", v1="
            + this.vMax
            + '}';
    }
}

