package net.minecraft.realms;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.VertexFormat;

@Environment(EnvType.CLIENT)
public class RealmsBufferBuilder {
    public BufferBuilder f_93408902;

    public RealmsBufferBuilder(BufferBuilder bufferBuilder) {
        this.f_93408902 = bufferBuilder;
    }

    public RealmsBufferBuilder of(BufferBuilder bufferBuilder) {
        this.f_93408902 = bufferBuilder;
        return this;
    }

    public void sortQuads(float f, float g, float h) {
        this.f_93408902.sortQuads(f, g, h);
    }

    public void setQuadColor(int i) {
        this.f_93408902.setQuadColor(i);
    }

    public ByteBuffer getBuffer() {
        return this.f_93408902.getBuffer();
    }

    public void postNormal(float f, float g, float h) {
        this.f_93408902.postNormal(f, g, h);
    }

    public int getDrawMode() {
        return this.f_93408902.getDrawMode();
    }

    public void offset(double d, double e, double f) {
        this.f_93408902.offset(d, e, f);
    }

    public void setState(BufferBuilder.State state) {
        this.f_93408902.setState(state);
    }

    public void nextVertex() {
        this.f_93408902.nextVertex();
    }

    public RealmsBufferBuilder normal(float f, float g, float h) {
        return this.of(this.f_93408902.normal(f, g, h));
    }

    public void end() {
        this.f_93408902.end();
    }

    public void begin(int i, VertexFormat vertexFormat) {
        this.f_93408902.begin(i, vertexFormat);
    }

    public RealmsBufferBuilder color(int i, int j, int k, int l) {
        return this.of(this.f_93408902.color(i, j, k, l));
    }

    public void lightColor(int i, int j, int k, int l) {
        this.f_93408902.lightColor(i, j, k, l);
    }

    public void postPosition(double d, double e, double f) {
        this.f_93408902.postPosition(d, e, f);
    }

    public void setColor(float f, float g, float h, int i) {
        this.f_93408902.setColor(f, g, h, i);
    }

    public RealmsBufferBuilder color(float f, float g, float h, float i) {
        return this.of(this.f_93408902.color(f, g, h, i));
    }

    public VertexFormat getFormat() {
        return this.f_93408902.getFormat();
    }

    public BufferBuilder.State m_92449593() {
        return this.f_93408902.getState();
    }

    public void multiplyColor(float f, float g, float h, int i) {
        this.f_93408902.multiplyColor(f, g, h, i);
    }

    public RealmsBufferBuilder texture2(int i, int j) {
        return this.of(this.f_93408902.texture(i, j));
    }

    public void vertices(int[] is) {
        this.f_93408902.vertices(is);
    }

    public RealmsBufferBuilder texture(double d, double e) {
        return this.of(this.f_93408902.texture(d, e));
    }

    public int getVertexCount() {
        return this.f_93408902.getVertexCount();
    }

    public void clear() {
        this.f_93408902.clear();
    }

    public RealmsBufferBuilder vertex(double d, double e, double f) {
        return this.of(this.f_93408902.vertex(d, e, f));
    }

    public void setQuadColor(float f, float g, float h) {
        this.f_93408902.setQuadColor(f, g, h);
    }

    public void uncolored() {
        this.f_93408902.uncolored();
    }
}

