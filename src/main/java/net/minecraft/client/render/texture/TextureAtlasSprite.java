package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationFrame;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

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

    public void load(BufferedImage[] var1, AnimationMetadata var2, boolean var3) {
        this.clear();
        this.anisotropicFiltering = var3;
        int var4 = var1[0].getWidth();
        int var5 = var1[0].getHeight();
        this.width = var4;
        this.height = var5;
        if (var3) {
            this.width += 16;
            this.height += 16;
        }

        int[][] var6 = new int[var1.length][];

        for (int var7 = 0; var7 < var1.length; var7++) {
            BufferedImage var8 = var1[var7];
            if (var8 != null) {
                if (var7 > 0 && (var8.getWidth() != var4 >> var7 || var8.getHeight() != var5 >> var7)) {
                    throw new RuntimeException(
                        String.format(
                            "Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d",
                            var7,
                            var8.getWidth(),
                            var8.getHeight(),
                            var4 >> var7,
                            var5 >> var7
                        )
                    );
                }

                var6[var7] = new int[var8.getWidth() * var8.getHeight()];
                var8.getRGB(0, 0, var8.getWidth(), var8.getHeight(), var6[var7], 0, var8.getWidth());
            }
        }

        if (var2 == null) {
            if (var5 != var4) {
                throw new RuntimeException("broken aspect ratio and not an animation");
            }

            this.interpolateColor(var6);
            this.frames.add(this.applyAnisotropicFiltering(var6, var4, var5));
        } else {
            int var12 = var5 / var4;
            int var13 = var4;
            int var9 = var4;
            this.height = this.width;
            if (var2.getFrameCount() > 0) {
                for (int var11 : var2.getUniqueFrameIndices()) {
                    if (var11 >= var12) {
                        throw new RuntimeException("invalid frameindex " + var11);
                    }

                    this.expandFrames(var11);
                    this.frames.set(var11, this.applyAnisotropicFiltering(resize(var6, var13, var9, var11), var13, var9));
                }

                this.animation = var2;
            } else {
                ArrayList var14 = Lists.newArrayList();

                for (int var15 = 0; var15 < var12; var15++) {
                    this.frames.add(this.applyAnisotropicFiltering(resize(var6, var13, var9, var15), var13, var9));
                    var14.add(new AnimationFrame(var15, -1));
                }

                this.animation = new AnimationMetadata(var14, this.width, this.height, var2.getDefaultFrameTime());
            }
        }
    }

    public void applyMipmaps(int var1) {
        ArrayList var2 = Lists.newArrayList();

        for (int var3 = 0; var3 < this.frames.size(); var3++) {
            int[][] var4 = (int[][])this.frames.get(var3);
            if (var4 != null) {
                try {
                    var2.add(TextureUtil.generateMipmaps(var1, this.width, var4));
                } catch (Throwable var8) {
                    CrashReport var6 = CrashReport.of(var8, "Generating mipmaps for frame");
                    CrashReportCategory var7 = var6.addCategory("Frame being iterated");
                    var7.add("Frame index", var3);
                    var7.add("Frame sizes", new TextureAtlasSprite__03531630(this, var4));
                    throw new CrashException(var6);
                }
            }
        }

        this.setFrames(var2);
    }

    private void interpolateColor(int[][] var1) {
        int[] var2 = var1[0];
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;

        for (int var7 = 0; var7 < var2.length; var7++) {
            if ((var2[var7] & 0xFF000000) != 0) {
                var4 += var2[var7] >> 16 & 0xFF;
                var5 += var2[var7] >> 8 & 0xFF;
                var6 += var2[var7] >> 0 & 0xFF;
                var3++;
            }
        }

        if (var3 != 0) {
            var4 /= var3;
            var5 /= var3;
            var6 /= var3;

            for (int var11 = 0; var11 < var2.length; var11++) {
                if ((var2[var11] & 0xFF000000) == 0) {
                    var2[var11] = var4 << 16 | var5 << 8 | var6;
                }
            }
        }
    }

    private int[][] applyAnisotropicFiltering(int[][] var1, int var2, int var3) {
        if (!this.anisotropicFiltering) {
            return var1;
        }

        int[][] var4 = new int[var1.length][];

        for (int var5 = 0; var5 < var1.length; var5++) {
            int[] var6 = var1[var5];
            if (var6 != null) {
                int[] var7 = new int[(var2 + 16 >> var5) * (var3 + 16 >> var5)];
                System.arraycopy(var6, 0, var7, 0, var6.length);
                var4[var5] = TextureUtil.setTextureFrames(var7, var2 >> var5, var3 >> var5, 8 >> var5);
            }
        }

        return var4;
    }

    private void expandFrames(int var1) {
        if (this.frames.size() <= var1) {
            for (int var2 = this.frames.size(); var2 <= var1; var2++) {
                this.frames.add(null);
            }
        }
    }

    private static int[][] resize(int[][] var0, int var1, int var2, int var3) {
        int[][] var4 = new int[var0.length][];

        for (int var5 = 0; var5 < var0.length; var5++) {
            int[] var6 = var0[var5];
            if (var6 != null) {
                var4[var5] = new int[(var1 >> var5) * (var2 >> var5)];
                System.arraycopy(var6, var3 * var4[var5].length, var4[var5], 0, var4[var5].length);
            }
        }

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

