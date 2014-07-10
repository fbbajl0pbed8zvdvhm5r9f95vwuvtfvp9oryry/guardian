package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static Tesselator tesselator = Tesselator.getInstance();
    public static final Tezzelator instance = new Tezzelator();

    public int end() {
        return tesselator.end();
    }

    public void vertex(double var1, double var3, double var5) {
        tesselator.getBuffer().vertex(var1, var3, var5);
    }

    public void color(float var1, float var2, float var3, float var4) {
        tesselator.getBuffer().color(var1, var2, var3, var4);
    }

    public void color(int var1, int var2, int var3) {
        tesselator.getBuffer().color(var1, var2, var3);
    }

    public void tex2(int var1) {
        tesselator.getBuffer().brightness(var1);
    }

    public void normal(float var1, float var2, float var3) {
        tesselator.getBuffer().normal(var1, var2, var3);
    }

    public void noColor() {
        tesselator.getBuffer().uncolored();
    }

    public void color(int var1) {
        tesselator.getBuffer().color(var1);
    }

    public void color(float var1, float var2, float var3) {
        tesselator.getBuffer().color(var1, var2, var3);
    }

    public BufferBuilder__State sortQuads(float var1, float var2, float var3) {
        return tesselator.getBuffer().buildState(var1, var2, var3);
    }

    public void restoreState(BufferBuilder__State var1) {
        tesselator.getBuffer().setState(var1);
    }

    public void begin(int var1) {
        tesselator.getBuffer().begin(var1);
    }

    public void begin() {
        tesselator.getBuffer().begin();
    }

    public void vertexUV(double var1, double var3, double var5, double var7, double var9) {
        tesselator.getBuffer().vertex(var1, var3, var5, var7, var9);
    }

    public void color(int var1, int var2) {
        tesselator.getBuffer().color(var1, var2);
    }

    public void offset(double var1, double var3, double var5) {
        tesselator.getBuffer().offset(var1, var3, var5);
    }

    public void color(int var1, int var2, int var3, int var4) {
        tesselator.getBuffer().color(var1, var2, var3, var4);
    }

    public void tex(double var1, double var3) {
        tesselator.getBuffer().texture(var1, var3);
    }

    public void color(byte var1, byte var2, byte var3) {
        tesselator.getBuffer().color(var1, var2, var3);
    }
}

