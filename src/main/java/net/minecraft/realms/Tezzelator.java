package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static Tesselator tesselator = Tesselator.getInstance();
    public static final Tezzelator INSTANCE = new Tezzelator();

    public int end() {
        return tesselator.end();
    }

    public void vertex(double var1, double var3, double var5) {
        tesselator.getBuffer().vertex(var1, var3, var5);
    }

    public void color(float var1, float var2, float var3, float var4) {
        tesselator.getBuffer().color(var1, var2, var3, var4);
    }

    public void m_77695665(int var1, int var2, int var3) {
        tesselator.getBuffer().color(var1, var2, var3);
    }

    public void texture2(int var1) {
        tesselator.getBuffer().brightness(var1);
    }

    public void normal(float var1, float var2, float var3) {
        tesselator.getBuffer().normal(var1, var2, var3);
    }

    public void m_19319636() {
        tesselator.getBuffer().uncolored();
    }

    public void m_25694794(int var1) {
        tesselator.getBuffer().color(var1);
    }

    public void m_98564710(float var1, float var2, float var3) {
        tesselator.getBuffer().color(var1, var2, var3);
    }

    public BufferBuilder__State m_10202730(float var1, float var2, float var3) {
        return tesselator.getBuffer().buildState(var1, var2, var3);
    }

    public void m_29127201(BufferBuilder__State var1) {
        tesselator.getBuffer().setState(var1);
    }

    public void begin(int var1) {
        tesselator.getBuffer().begin(var1);
    }

    public void nextVertex() {
        tesselator.getBuffer().begin();
    }

    public void m_41996996(double var1, double var3, double var5, double var7, double var9) {
        tesselator.getBuffer().vertex(var1, var3, var5, var7, var9);
    }

    public void m_58429043(int var1, int var2) {
        tesselator.getBuffer().color(var1, var2);
    }

    public void offset(double var1, double var3, double var5) {
        tesselator.getBuffer().offset(var1, var3, var5);
    }

    public void copyWithColor(int var1, int var2, int var3, int var4) {
        tesselator.getBuffer().color(var1, var2, var3, var4);
    }

    public void texture(double var1, double var3) {
        tesselator.getBuffer().texture(var1, var3);
    }

    public void m_50822990(byte var1, byte var2, byte var3) {
        tesselator.getBuffer().color(var1, var2, var3);
    }
}

