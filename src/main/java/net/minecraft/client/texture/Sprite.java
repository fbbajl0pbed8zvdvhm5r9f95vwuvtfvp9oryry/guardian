package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4833;
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
public class Sprite {
    private final String name;
    protected List frames = Lists.newArrayList();
    protected int[][] field_11198;
    private AnimationMetadata meta;
    protected boolean rotation;
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    private float uMin;
    private float uMax;
    private float vMin;
    private float vMax;
    protected int frameIndex;
    protected int frameTicks;
    private static String clockTexture = "builtin/clock";
    private static String compassTexture = "builtin/compass";

    protected Sprite(String var1) {
        this.name = var1;
    }

    protected static Sprite get(Identifier var0) {
        String var1 = var0.toString();
        if (clockTexture.equals(var1)) {
            return new ClockSprite(var1);
        } else {
            return compassTexture.equals(var1) ? new CompassSprite(var1) : new Sprite(var1);
        }
    }

    public static void setClockTex(String var0) {
        clockTexture = var0;
    }

    public static void setCompassTex(String var0) {
        compassTexture = var0;
    }

    public void reInitialize(int var1, int var2, int var3, int var4, boolean var5) {
        this.x = var3;
        this.y = var4;
        this.rotation = var5;
        float var6 = (float)(0.01F / var1);
        float var7 = (float)(0.01F / var2);
        this.uMin = var3 / (float)var1 + var6;
        this.uMax = (var3 + this.width) / (float)var1 - var6;
        this.vMin = (float)var4 / var2 + var7;
        this.vMax = (float)(var4 + this.height) / var2 - var7;
    }

    public void copyData(Sprite var1) {
        this.x = var1.x;
        this.y = var1.y;
        this.width = var1.width;
        this.height = var1.height;
        this.rotation = var1.rotation;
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

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public float getMinU() {
        return this.uMin;
    }

    public float getMaxU() {
        return this.uMax;
    }

    public float getFrameU(double var1) {
        float var3 = this.uMax - this.uMin;
        return this.uMin + var3 * (float)var1 / 16.0F;
    }

    public float getMinV() {
        return this.vMin;
    }

    public float getMaxV() {
        return this.vMax;
    }

    public float getFrameV(double var1) {
        float var3 = this.vMax - this.vMin;
        return this.vMin + var3 * ((float)var1 / 16.0F);
    }

    public String getName() {
        return this.name;
    }

    public void update() {
        this.frameTicks++;
        if (this.frameTicks >= this.meta.getTime(this.frameIndex)) {
            int var1 = this.meta.getIndex(this.frameIndex);
            int var2 = this.meta.getMetadataListSize() == 0 ? this.frames.size() : this.meta.getMetadataListSize();
            this.frameIndex = (this.frameIndex + 1) % var2;
            this.frameTicks = 0;
            int var3 = this.meta.getIndex(this.frameIndex);
            if (var1 != var3 && var3 >= 0 && var3 < this.frames.size()) {
                TextureUtil.method_7027((int[][])this.frames.get(var3), this.width, this.height, this.x, this.y, false, false);
            }
        } else if (this.meta.shouldInterpolate()) {
            this.method_10321();
        }
    }

    private void method_10321() {
        double var1 = 1.0 - (double)this.frameTicks / this.meta.getTime(this.frameIndex);
        int var3 = this.meta.getIndex(this.frameIndex);
        int var4 = this.meta.getMetadataListSize() == 0 ? this.frames.size() : this.meta.getMetadataListSize();
        int var5 = this.meta.getIndex((this.frameIndex + 1) % var4);
        if (var3 != var5 && var5 >= 0 && var5 < this.frames.size()) {
            int[][] var6 = (int[][])this.frames.get(var3);
            int[][] var7 = (int[][])this.frames.get(var5);
            if (this.field_11198 == null || this.field_11198.length != var6.length) {
                this.field_11198 = new int[var6.length][];
            }

            for (int var8 = 0; var8 < var6.length; var8++) {
                if (this.field_11198[var8] == null) {
                    this.field_11198[var8] = new int[var6[var8].length];
                }

                if (var8 < var7.length && var7[var8].length == var6[var8].length) {
                    for (int var9 = 0; var9 < var6[var8].length; var9++) {
                        int var10 = var6[var8][var9];
                        int var11 = var7[var8][var9];
                        int var12 = (int)(((var10 & 0xFF0000) >> 16) * var1 + ((var11 & 0xFF0000) >> 16) * (1.0 - var1));
                        int var13 = (int)(((var10 & 0xFF00) >> 8) * var1 + ((var11 & 0xFF00) >> 8) * (1.0 - var1));
                        int var14 = (int)((var10 & 0xFF) * var1 + (var11 & 0xFF) * (1.0 - var1));
                        this.field_11198[var8][var9] = var10 & 0xFF000000 | var12 << 16 | var13 << 8 | var14;
                    }
                }
            }

            TextureUtil.method_7027(this.field_11198, this.width, this.height, this.x, this.y, false, false);
        }
    }

    public int[][] method_5831(int var1) {
        return (int[][])this.frames.get(var1);
    }

    public int getSize() {
        return this.frames.size();
    }

    public void setWidth(int var1) {
        this.width = var1;
    }

    public void setHeight(int var1) {
        this.height = var1;
    }

    public void method_7009(BufferedImage[] var1, AnimationMetadata var2) {
        this.nullify();
        int var3 = var1[0].getWidth();
        int var4 = var1[0].getHeight();
        this.width = var3;
        this.height = var4;
        int[][] var5 = new int[var1.length][];

        for (int var6 = 0; var6 < var1.length; var6++) {
            BufferedImage var7 = var1[var6];
            if (var7 != null) {
                if (var6 > 0 && (var7.getWidth() != var3 >> var6 || var7.getHeight() != var4 >> var6)) {
                    throw new RuntimeException(
                        String.format(
                            "Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d",
                            var6,
                            var7.getWidth(),
                            var7.getHeight(),
                            var3 >> var6,
                            var4 >> var6
                        )
                    );
                }

                var5[var6] = new int[var7.getWidth() * var7.getHeight()];
                var7.getRGB(0, 0, var7.getWidth(), var7.getHeight(), var5[var6], 0, var7.getWidth());
            }
        }

        if (var2 == null) {
            if (var4 != var3) {
                throw new RuntimeException("broken aspect ratio and not an animation");
            }

            this.frames.add(var5);
        } else {
            int var11 = var4 / var3;
            int var12 = var3;
            int var8 = var3;
            this.height = this.width;
            if (var2.getMetadataListSize() > 0) {
                for (int var10 : var2.getIndices()) {
                    if (var10 >= var11) {
                        throw new RuntimeException("invalid frameindex " + var10);
                    }

                    this.method_5839(var10);
                    this.frames.set(var10, method_7012(var5, var12, var8, var10));
                }

                this.meta = var2;
            } else {
                ArrayList var13 = Lists.newArrayList();

                for (int var14 = 0; var14 < var11; var14++) {
                    this.frames.add(method_7012(var5, var12, var8, var14));
                    var13.add(new AnimationFrameResourceMetadata(var14, -1));
                }

                this.meta = new AnimationMetadata(var13, this.width, this.height, var2.getTime(), var2.shouldInterpolate());
            }
        }
    }

    public void method_7013(int var1) {
        ArrayList var2 = Lists.newArrayList();

        for (int var3 = 0; var3 < this.frames.size(); var3++) {
            int[][] var4 = (int[][])this.frames.get(var3);
            if (var4 != null) {
                try {
                    var2.add(TextureUtil.method_7021(var1, this.width, var4));
                } catch (Throwable var8) {
                    CrashReport var6 = CrashReport.create(var8, "Generating mipmaps for frame");
                    CrashReportSection var7 = var6.addElement("Frame being iterated");
                    var7.add("Frame index", var3);
                    var7.add("Frame sizes", new class_4833(this, var4));
                    throw new CrashException(var6);
                }
            }
        }

        this.setFrames(var2);
    }

    private void method_5839(int var1) {
        if (this.frames.size() <= var1) {
            for (int var2 = this.frames.size(); var2 <= var1; var2++) {
                this.frames.add(null);
            }
        }
    }

    private static int[][] method_7012(int[][] var0, int var1, int var2, int var3) {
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

    public boolean hasMeta() {
        return this.meta != null;
    }

    public void setFrames(List var1) {
        this.frames = var1;
    }

    private void nullify() {
        this.meta = null;
        this.setFrames(Lists.newArrayList());
        this.frameIndex = 0;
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
            + this.rotation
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

