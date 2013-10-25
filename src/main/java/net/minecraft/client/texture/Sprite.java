package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1882;
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
public class Sprite implements net.minecraft.client.Texture {
    private final String name;
    protected List frames = Lists.newArrayList();
    private AnimationMetadata meta;
    protected boolean rotation;
    private boolean field_8096;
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

    protected Sprite(String var1) {
        this.name = var1;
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
        if (this.field_8096) {
            float var8 = 8.0F / var1;
            float var9 = 8.0F / var2;
            this.uMin += var8;
            this.uMax -= var8;
            this.vMin += var9;
            this.vMax -= var9;
        }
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

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public float getMinU() {
        return this.uMin;
    }

    @Override
    public float getMaxU() {
        return this.uMax;
    }

    @Override
    public float getFrameU(double var1) {
        float var3 = this.uMax - this.uMin;
        return this.uMin + var3 * (float)var1 / 16.0F;
    }

    @Override
    public float getMinV() {
        return this.vMin;
    }

    @Override
    public float getMaxV() {
        return this.vMax;
    }

    @Override
    public float getFrameV(double var1) {
        float var3 = this.vMax - this.vMin;
        return this.vMin + var3 * ((float)var1 / 16.0F);
    }

    @Override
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

    public void method_7009(BufferedImage[] var1, AnimationMetadata var2, boolean var3) {
        this.nullify();
        this.field_8096 = var3;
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

            this.method_7010(var6);
            this.frames.add(this.method_7011(var6, var4, var5));
        } else {
            int var12 = var5 / var4;
            int var13 = var4;
            int var9 = var4;
            this.height = this.width;
            if (var2.getMetadataListSize() > 0) {
                for (int var11 : var2.getIndices()) {
                    if (var11 >= var12) {
                        throw new RuntimeException("invalid frameindex " + var11);
                    }

                    this.method_5839(var11);
                    this.frames.set(var11, this.method_7011(method_7012(var6, var13, var9, var11), var13, var9));
                }

                this.meta = var2;
            } else {
                ArrayList var14 = Lists.newArrayList();

                for (int var15 = 0; var15 < var12; var15++) {
                    this.frames.add(this.method_7011(method_7012(var6, var13, var9, var15), var13, var9));
                    var14.add(new AnimationFrameResourceMetadata(var15, -1));
                }

                this.meta = new AnimationMetadata(var14, this.width, this.height, var2.getTime());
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
                    var7.add("Frame sizes", new class_1882(this, var4));
                    throw new CrashException(var6);
                }
            }
        }

        this.setFrames(var2);
    }

    private void method_7010(int[][] var1) {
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

    private int[][] method_7011(int[][] var1, int var2, int var3) {
        if (!this.field_8096) {
            return var1;
        }

        int[][] var4 = new int[var1.length][];

        for (int var5 = 0; var5 < var1.length; var5++) {
            int[] var6 = var1[var5];
            if (var6 != null) {
                int[] var7 = new int[(var2 + 16 >> var5) * (var3 + 16 >> var5)];
                System.arraycopy(var6, 0, var7, 0, var6.length);
                var4[var5] = TextureUtil.method_7026(var7, var2 >> var5, var3 >> var5, 8 >> var5);
            }
        }

        return var4;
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

