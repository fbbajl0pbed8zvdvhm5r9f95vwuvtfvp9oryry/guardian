package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static Tesselator tesselator = Tesselator.getInstance();
    public static final Tezzelator instance = new Tezzelator();

    public void end() {
        tesselator.end();
    }

    public Tezzelator vertex(double d, double e, double f) {
        tesselator.getBuffer().vertex(d, e, f);
        return this;
    }

    public void color(float f, float g, float h, float i) {
        tesselator.getBuffer().color(f, g, h, i);
    }

    public void tex2(short s, short t) {
        tesselator.getBuffer().texture(s, t);
    }

    public void normal(float f, float g, float h) {
        tesselator.getBuffer().normal(f, g, h);
    }

    public void begin(int i, RealmsVertexFormat realmsVertexFormat) {
        tesselator.getBuffer().begin(i, realmsVertexFormat.getVertexFormat());
    }

    public void endVertex() {
        tesselator.getBuffer().nextVertex();
    }

    public void offset(double d, double e, double f) {
        tesselator.getBuffer().offset(d, e, f);
    }

    public RealmsBufferBuilder color(int i, int j, int k, int l) {
        return new RealmsBufferBuilder(tesselator.getBuffer().color(i, j, k, l));
    }

    public Tezzelator tex(double d, double e) {
        tesselator.getBuffer().texture(d, e);
        return this;
    }
}

