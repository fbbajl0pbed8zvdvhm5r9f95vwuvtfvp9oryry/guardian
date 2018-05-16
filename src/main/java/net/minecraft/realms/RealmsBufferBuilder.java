package net.minecraft.realms;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.VertexFormat;

@Environment(EnvType.CLIENT)
public class RealmsBufferBuilder {
    private BufferBuilder f_93408902;

    public RealmsBufferBuilder(BufferBuilder bufferBuilder) {
        this.f_93408902 = bufferBuilder;
    }

    public RealmsBufferBuilder m_49088839(BufferBuilder bufferBuilder) {
        this.f_93408902 = bufferBuilder;
        return this;
    }

    public void m_29004972(float f, float g, float h) {
        this.f_93408902.sortQuads(f, g, h);
    }

    public void m_98465643(int i) {
        this.f_93408902.setQuadColor(i);
    }

    public ByteBuffer m_41386528() {
        return this.f_93408902.getBuffer();
    }

    public void m_07964825(float f, float g, float h) {
        this.f_93408902.postNormal(f, g, h);
    }

    public int m_26780044() {
        return this.f_93408902.getDrawMode();
    }

    public void m_16727360(double d, double e, double f) {
        this.f_93408902.offset(d, e, f);
    }

    public void m_73636159(BufferBuilder.State state) {
        this.f_93408902.setState(state);
    }

    public void m_34013104() {
        this.f_93408902.nextVertex();
    }

    public RealmsBufferBuilder m_18042457(float f, float g, float h) {
        return this.m_49088839(this.f_93408902.normal(f, g, h));
    }

    public void m_60508896() {
        this.f_93408902.end();
    }

    public void m_53342756(int i, VertexFormat vertexFormat) {
        this.f_93408902.begin(i, vertexFormat);
    }

    public RealmsBufferBuilder m_52746973(int i, int j, int k, int l) {
        return this.m_49088839(this.f_93408902.color(i, j, k, l));
    }

    public void m_02344551(int i, int j, int k, int l) {
        this.f_93408902.lightColor(i, j, k, l);
    }

    public void m_32452326(double d, double e, double f) {
        this.f_93408902.postPosition(d, e, f);
    }

    public void m_40632589(float f, float g, float h, int i) {
        this.f_93408902.setColor(f, g, h, i);
    }

    public RealmsBufferBuilder m_80204622(float f, float g, float h, float i) {
        return this.m_49088839(this.f_93408902.color(f, g, h, i));
    }

    public RealmsVertexFormat m_14644124() {
        return new RealmsVertexFormat(this.f_93408902.getFormat());
    }

    public void m_10745947(float f, float g, float h, int i) {
        this.f_93408902.multiplyColor(f, g, h, i);
    }

    public RealmsBufferBuilder m_02737614(int i, int j) {
        return this.m_49088839(this.f_93408902.texture(i, j));
    }

    public void m_74203740(int[] is) {
        this.f_93408902.vertices(is);
    }

    public RealmsBufferBuilder m_37350418(double d, double e) {
        return this.m_49088839(this.f_93408902.texture(d, e));
    }

    public int m_54576320() {
        return this.f_93408902.getVertexCount();
    }

    public void m_39764063() {
        this.f_93408902.clear();
    }

    public RealmsBufferBuilder m_97099053(double d, double e, double f) {
        return this.m_49088839(this.f_93408902.vertex(d, e, f));
    }

    public void m_29339061(float f, float g, float h) {
        this.f_93408902.setQuadColor(f, g, h);
    }

    public void m_44790270() {
        this.f_93408902.uncolored();
    }
}

