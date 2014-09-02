package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2394;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static Tessellator tessellator = Tessellator.getInstance();
    public static final Tezzelator instance = new Tezzelator();

    public int end() {
        return tessellator.method_9927();
    }

    public void vertex(double var1, double var3, double var5) {
        tessellator.getBuffer().method_9742(var1, var3, var5);
    }

    public void color(float var1, float var2, float var3, float var4) {
        tessellator.getBuffer().method_9731(var1, var2, var3, var4);
    }

    public void color(int var1, int var2, int var3) {
        tessellator.getBuffer().method_21801(var1, var2, var3);
    }

    public void tex2(int var1) {
        tessellator.getBuffer().method_21804(var1);
    }

    public void normal(float var1, float var2, float var3) {
        tessellator.getBuffer().method_21808(var1, var2, var3);
    }

    public void noColor() {
        tessellator.getBuffer().enableTexture();
    }

    public void color(int var1) {
        tessellator.getBuffer().method_21807(var1);
    }

    public void color(float var1, float var2, float var3) {
        tessellator.getBuffer().method_21803(var1, var2, var3);
    }

    public class_2394 sortQuads(float var1, float var2, float var3) {
        return tessellator.getBuffer().method_9730(var1, var2, var3);
    }

    public void restoreState(class_2394 var1) {
        tessellator.getBuffer().method_9738(var1);
    }

    public void begin(int var1) {
        tessellator.getBuffer().method_9737(var1);
    }

    public void begin() {
        tessellator.getBuffer().method_21806();
    }

    public void vertexUV(double var1, double var3, double var5, double var7, double var9) {
        tessellator.getBuffer().method_9728(var1, var3, var5, var7, var9);
    }

    public void color(int var1, int var2) {
        tessellator.getBuffer().method_21800(var1, var2);
    }

    public void offset(double var1, double var3, double var5) {
        tessellator.getBuffer().offset(var1, var3, var5);
    }

    public void color(int var1, int var2, int var3, int var4) {
        tessellator.getBuffer().method_21805(var1, var2, var3, var4);
    }

    public void tex(double var1, double var3) {
        tessellator.getBuffer().method_21799(var1, var3);
    }

    public void color(byte var1, byte var2, byte var3) {
        tessellator.getBuffer().method_21824(var1, var2, var3);
    }
}

