package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.resource.Resource;

@Environment(EnvType.CLIENT)
public class Sprite implements net.minecraft.client.Texture {
    private final String name;
    protected List frames = Lists.newArrayList();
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
                TextureUtil.method_5868((int[])this.frames.get(var3), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }

    public int[] getFrame(int var1) {
        return (int[])this.frames.get(var1);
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

    public void method_5834(Resource var1) {
        this.nullify();
        InputStream var2 = var1.getInputStream();
        AnimationMetadata var3 = (AnimationMetadata)var1.getMetadata("animation");
        BufferedImage var4 = ImageIO.read(var2);
        this.height = var4.getHeight();
        this.width = var4.getWidth();
        int[] var5 = new int[this.height * this.width];
        var4.getRGB(0, 0, this.width, this.height, var5, 0, this.width);
        if (var3 == null) {
            if (this.height != this.width) {
                throw new RuntimeException("broken aspect ratio and not an animation");
            }

            this.frames.add(var5);
        } else {
            int var6 = this.height / this.width;
            int var7 = this.width;
            int var8 = this.width;
            this.height = this.width;
            if (var3.getMetadataListSize() > 0) {
                for (int var10 : var3.getIndices()) {
                    if (var10 >= var6) {
                        throw new RuntimeException("invalid frameindex " + var10);
                    }

                    this.method_5839(var10);
                    this.frames.set(var10, method_5836(var5, var7, var8, var10));
                }

                this.meta = var3;
            } else {
                ArrayList var11 = Lists.newArrayList();

                for (int var12 = 0; var12 < var6; var12++) {
                    this.frames.add(method_5836(var5, var7, var8, var12));
                    var11.add(new AnimationFrameResourceMetadata(var12, -1));
                }

                this.meta = new AnimationMetadata(var11, this.width, this.height, var3.getTime());
            }
        }
    }

    private void method_5839(int var1) {
        if (this.frames.size() <= var1) {
            for (int var2 = this.frames.size(); var2 <= var1; var2++) {
                this.frames.add(null);
            }
        }
    }

    private static int[] method_5836(int[] var0, int var1, int var2, int var3) {
        int[] var4 = new int[var1 * var2];
        System.arraycopy(var0, var3 * var4.length, var4, 0, var4.length);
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

