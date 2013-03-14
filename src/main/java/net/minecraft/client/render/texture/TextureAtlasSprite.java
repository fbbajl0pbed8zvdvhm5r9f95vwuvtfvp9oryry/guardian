package net.minecraft.client.render.texture;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Pair;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite implements Sprite {
    private final String name;
    protected Texture meta;
    protected List frames;
    private List animation;
    protected boolean rotated;
    protected int x;
    protected int y;
    private int width;
    private int height;
    private float uMin;
    private float uMax;
    private float vMin;
    private float vMax;
    private float uScale;
    private float vScale;
    protected int activeFrame = 0;
    protected int frameTicks = 0;

    public static TextureAtlasSprite of(String var0) {
        if ("clock".equals(var0)) {
            return new ClockSprite();
        } else {
            return "compass".equals(var0) ? new CompassSprite() : new TextureAtlasSprite(var0);
        }
    }

    protected TextureAtlasSprite(String var1) {
        this.name = var1;
    }

    public void set(Texture var1, List var2, int var3, int var4, int var5, int var6, boolean var7) {
        this.meta = var1;
        this.frames = var2;
        this.x = var3;
        this.y = var4;
        this.width = var5;
        this.height = var6;
        this.rotated = var7;
        float var8 = 0.01F / var1.getWidth();
        float var9 = 0.01F / var1.getHeight();
        this.uMin = (float)var3 / var1.getWidth() + var8;
        this.uMax = (float)(var3 + var5) / var1.getWidth() - var8;
        this.vMin = (float)var4 / var1.getHeight() + var9;
        this.vMax = (float)(var4 + var6) / var1.getHeight() - var9;
        this.uScale = var5 / 16.0F;
        this.vScale = var6 / 16.0F;
    }

    public void set(TextureAtlasSprite var1) {
        this.set(var1.meta, var1.frames, var1.x, var1.y, var1.width, var1.height, var1.rotated);
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public int getY() {
        return this.y;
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

    @Override
    public int getWidth() {
        return this.meta.getWidth();
    }

    @Override
    public int getHeight() {
        return this.meta.getHeight();
    }

    public void tick() {
        if (this.animation != null) {
            Pair var1 = (Pair)this.animation.get(this.activeFrame);
            this.frameTicks++;
            if (this.frameTicks >= (Integer)var1.getRight()) {
                int var2 = (Integer)var1.getLeft();
                this.activeFrame = (this.activeFrame + 1) % this.animation.size();
                this.frameTicks = 0;
                var1 = (Pair)this.animation.get(this.activeFrame);
                int var3 = (Integer)var1.getLeft();
                if (var2 != var3 && var3 >= 0 && var3 < this.frames.size()) {
                    this.meta.transferFromTexture(this.x, this.y, (Texture)this.frames.get(var3), this.rotated);
                }
            }
        } else {
            int var5 = this.activeFrame;
            this.activeFrame = (this.activeFrame + 1) % this.frames.size();
            if (var5 != this.activeFrame) {
                this.meta.transferFromTexture(this.x, this.y, (Texture)this.frames.get(this.activeFrame), this.rotated);
            }
        }
    }

    public void loadAnimation(BufferedReader var1) {
        ArrayList var2 = new ArrayList();

        try {
            for (String var3 = var1.readLine(); var3 != null; var3 = var1.readLine()) {
                var3 = var3.trim();
                if (var3.length() > 0) {
                    String[] var4 = var3.split(",");

                    for (String var8 : var4) {
                        int var9 = var8.indexOf(42);
                        if (var9 > 0) {
                            Integer var10 = new Integer(var8.substring(0, var9));
                            Integer var11 = new Integer(var8.substring(var9 + 1));
                            var2.add(new Pair(var10, var11));
                        } else {
                            var2.add(new Pair(new Integer(var8), 1));
                        }
                    }
                }
            }
        } catch (Exception var12) {
            System.err.println("Failed to read animation info for " + this.name + ": " + var12.getMessage());
        }

        if (!var2.isEmpty() && var2.size() < 600) {
            this.animation = var2;
        }
    }
}

