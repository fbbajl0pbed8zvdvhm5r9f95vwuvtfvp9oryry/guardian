package net.minecraft.client;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.ClockSprite;
import net.minecraft.client.texture.CompassSprite;
import net.minecraft.util.Pair;

@Environment(EnvType.CLIENT)
public class class_1528 implements Texture {
    private final String field_5966;
    protected Sprite field_5959;
    protected List field_5960;
    private List field_5967;
    protected boolean field_5961;
    protected int field_5962;
    protected int field_5963;
    private int field_5968;
    private int field_5969;
    private float field_5970;
    private float field_5971;
    private float field_5972;
    private float field_5973;
    private float field_5974;
    private float field_5975;
    protected int field_5964 = 0;
    protected int field_5965 = 0;

    public static class_1528 method_5195(String var0) {
        if ("clock".equals(var0)) {
            return new ClockSprite();
        } else {
            return "compass".equals(var0) ? new CompassSprite() : new class_1528(var0);
        }
    }

    protected class_1528(String var1) {
        this.field_5966 = var1;
    }

    public void method_5193(Sprite var1, List var2, int var3, int var4, int var5, int var6, boolean var7) {
        this.field_5959 = var1;
        this.field_5960 = var2;
        this.field_5962 = var3;
        this.field_5963 = var4;
        this.field_5968 = var5;
        this.field_5969 = var6;
        this.field_5961 = var7;
        float var8 = 0.01F / var1.method_5213();
        float var9 = 0.01F / var1.method_5214();
        this.field_5970 = (float)var3 / var1.method_5213() + var8;
        this.field_5971 = (float)(var3 + var5) / var1.method_5213() - var8;
        this.field_5972 = (float)var4 / var1.method_5214() + var9;
        this.field_5973 = (float)(var4 + var6) / var1.method_5214() - var9;
        this.field_5974 = var5 / 16.0F;
        this.field_5975 = var6 / 16.0F;
    }

    public void method_5192(class_1528 var1) {
        this.method_5193(var1.field_5959, var1.field_5960, var1.field_5962, var1.field_5963, var1.field_5968, var1.field_5969, var1.field_5961);
    }

    @Override
    public int getWidth() {
        return this.field_5962;
    }

    @Override
    public int getHeight() {
        return this.field_5963;
    }

    @Override
    public float getMinU() {
        return this.field_5970;
    }

    @Override
    public float getMaxU() {
        return this.field_5971;
    }

    @Override
    public float getFrameU(double var1) {
        float var3 = this.field_5971 - this.field_5970;
        return this.field_5970 + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public float getMinV() {
        return this.field_5972;
    }

    @Override
    public float getMaxV() {
        return this.field_5973;
    }

    @Override
    public float getFrameV(double var1) {
        float var3 = this.field_5973 - this.field_5972;
        return this.field_5972 + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public String getName() {
        return this.field_5966;
    }

    @Override
    public int method_5349() {
        return this.field_5959.method_5213();
    }

    @Override
    public int method_5350() {
        return this.field_5959.method_5214();
    }

    public void method_5196() {
        if (this.field_5967 != null) {
            Pair var1 = (Pair)this.field_5967.get(this.field_5964);
            this.field_5965++;
            if (this.field_5965 >= (Integer)var1.getRight()) {
                int var2 = (Integer)var1.getLeft();
                this.field_5964 = (this.field_5964 + 1) % this.field_5967.size();
                this.field_5965 = 0;
                var1 = (Pair)this.field_5967.get(this.field_5964);
                int var3 = (Integer)var1.getLeft();
                if (var2 != var3 && var3 >= 0 && var3 < this.field_5960.size()) {
                    this.field_5959.method_5206(this.field_5962, this.field_5963, (Sprite)this.field_5960.get(var3), this.field_5961);
                }
            }
        } else {
            int var5 = this.field_5964;
            this.field_5964 = (this.field_5964 + 1) % this.field_5960.size();
            if (var5 != this.field_5964) {
                this.field_5959.method_5206(this.field_5962, this.field_5963, (Sprite)this.field_5960.get(this.field_5964), this.field_5961);
            }
        }
    }

    public void method_5194(BufferedReader var1) {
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
            System.err.println("Failed to read animation info for " + this.field_5966 + ": " + var12.getMessage());
        }

        if (!var2.isEmpty() && var2.size() < 600) {
            this.field_5967 = var2;
        }
    }
}

