package net.minecraft.realms;

import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static final Tessellator tesselator = Tessellator.getInstance();
    public static final Tezzelator INSTANCE = new Tezzelator();

    public void m_58652306() {
        tesselator.end();
    }

    public Tezzelator m_74800724(double d, double e, double f) {
        tesselator.getBuffer().vertex(d, e, f);
        return this;
    }

    public void m_23014281(float f, float g, float h, float i) {
        tesselator.getBuffer().color(f, g, h, i);
    }

    public void m_77908187(short s, short t) {
        tesselator.getBuffer().texture(s, t);
    }

    public void m_82779053(float f, float g, float h) {
        tesselator.getBuffer().normal(f, g, h);
    }

    public void m_79053454(int i, RealmsVertexFormat realmsVertexFormat) {
        tesselator.getBuffer().begin(i, realmsVertexFormat.m_09607970());
    }

    public void m_21119267() {
        tesselator.getBuffer().nextVertex();
    }

    public void m_25891976(double d, double e, double f) {
        tesselator.getBuffer().offset(d, e, f);
    }

    public RealmsBufferBuilder m_88702480(int i, int j, int k, int l) {
        return new RealmsBufferBuilder(tesselator.getBuffer().color(i, j, k, l));
    }

    public Tezzelator m_26401576(double d, double e) {
        tesselator.getBuffer().texture(d, e);
        return this;
    }
}

