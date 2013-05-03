package net.minecraft.client.render.texture;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationMetadata;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite implements Sprite {
    private final String name;
    private final String f_58109992;
    protected List frames;
    private AnimationMetadata animation;
    protected boolean rotated;
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    private float uMin;
    private float uMax;
    private float vMin;
    private float vMax;
    protected int activeFrame = 0;
    protected int frameTicks = 0;

    public TextureAtlasSprite(String var1, String var2) {
        this.f_58109992 = var1;
        this.name = var2;
    }

    protected TextureAtlasSprite(String var1) {
        this("", var1);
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
    }

    public void setFrames(List var1) {
        this.frames = var1;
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
        return this.uMin + var3 * ((float)var1 / 16.0F);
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
        if (this.animation != null) {
            this.frameTicks++;
            if (this.frameTicks >= this.animation.getFrameTime(this.activeFrame)) {
                int var1 = this.animation.getFrameIndex(this.activeFrame);
                this.activeFrame = (this.activeFrame + 1) % this.animation.getFrameCount();
                this.frameTicks = 0;
                int var2 = this.animation.getFrameIndex(this.activeFrame);
                if (var1 != var2 && var2 >= 0 && var2 < this.frames.size()) {
                    TextureUtil.upload((int[])this.frames.get(var2), this.width, this.height, this.x, this.y, false, false);
                }
            }
        } else {
            int var3 = this.activeFrame;
            this.activeFrame = (this.activeFrame + 1) % this.frames.size();
            if (var3 != this.activeFrame) {
                TextureUtil.upload((int[])this.frames.get(this.activeFrame), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }

    public int[] getFrame(int var1) {
        return (int[])this.frames.get(var1);
    }

    public int getFrameCount() {
        return this.frames.size();
    }

    public void setAnimation(AnimationMetadata var1) {
        this.animation = var1 != null && var1.getFrameCount() == 0 ? null : var1;
        this.activeFrame = 0;
        this.frameTicks = 0;
    }

    public void setWidth(int var1) {
        this.width = var1;
    }

    public void setHeight(int var1) {
        this.height = var1;
    }
}

