package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1863;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static Tessellator tessellator = Tessellator.INSTANCE;
    public static final Tezzelator instance = new Tezzelator();

    public int end() {
        return tessellator.end();
    }

    public void vertex(double var1, double var3, double var5) {
        tessellator.vertex(var1, var3, var5);
    }

    public void color(float var1, float var2, float var3, float var4) {
        tessellator.color(var1, var2, var3, var4);
    }

    public void color(int var1, int var2, int var3) {
        tessellator.color(var1, var2, var3);
    }

    public void tex2(int var1) {
        tessellator.setLight(var1);
    }

    public void normal(float var1, float var2, float var3) {
        tessellator.normal(var1, var2, var3);
    }

    public void noColor() {
        tessellator.setFixedColor();
    }

    public void color(int var1) {
        tessellator.color(var1);
    }

    public void color(float var1, float var2, float var3) {
        tessellator.color(var1, var2, var3);
    }

    public class_1863 sortQuads(float var1, float var2, float var3) {
        return tessellator.method_6903(var1, var2, var3);
    }

    public void restoreState(class_1863 var1) {
        tessellator.method_6904(var1);
    }

    public void begin(int var1) {
        tessellator.begin(var1);
    }

    public void begin() {
        tessellator.begin();
    }

    public void vertexUV(double var1, double var3, double var5, double var7, double var9) {
        tessellator.vertex(var1, var3, var5, var7, var9);
    }

    public void color(int var1, int var2) {
        tessellator.color(var1, var2);
    }

    public void offset(double var1, double var3, double var5) {
        tessellator.offset(var1, var3, var5);
    }

    public void color(int var1, int var2, int var3, int var4) {
        tessellator.color(var1, var2, var3, var4);
    }

    public void addOffset(float var1, float var2, float var3) {
        tessellator.addOffset(var1, var2, var3);
    }

    public void tex(double var1, double var3) {
        tessellator.texture(var1, var3);
    }

    public void color(byte var1, byte var2, byte var3) {
        tessellator.method_6902(var1, var2, var3);
    }
}

