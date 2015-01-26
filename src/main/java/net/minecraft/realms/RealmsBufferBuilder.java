package net.minecraft.realms;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.VertexFormat;

@Environment(EnvType.CLIENT)
public class RealmsBufferBuilder {
    public BufferBuilder f_7321008;

    public RealmsBufferBuilder(BufferBuilder bufferBuilder) {
        this.f_7321008 = bufferBuilder;
    }

    public RealmsBufferBuilder from(BufferBuilder bufferBuilder) {
        this.f_7321008 = bufferBuilder;
        return this;
    }

    public void sortQuads(float f, float g, float h) {
        this.f_7321008.sortQuads(f, g, h);
    }

    public void fixupQuadColor(int i) {
        this.f_7321008.setQuadColor(i);
    }

    public ByteBuffer getBuffer() {
        return this.f_7321008.getBuffer();
    }

    public void postNormal(float f, float g, float h) {
        this.f_7321008.postNormal(f, g, h);
    }

    public int getDrawMode() {
        return this.f_7321008.getDrawMode();
    }

    public void offset(double d, double e, double f) {
        this.f_7321008.offset(d, e, f);
    }

    public void restoreState(BufferBuilder.State state) {
        this.f_7321008.setState(state);
    }

    public void endVertex() {
        this.f_7321008.nextVertex();
    }

    public RealmsBufferBuilder normal(float f, float g, float h) {
        return this.from(this.f_7321008.normal(f, g, h));
    }

    public void end() {
        this.f_7321008.end();
    }

    public void begin(int i, VertexFormat vertexFormat) {
        this.f_7321008.begin(i, vertexFormat);
    }

    public RealmsBufferBuilder color(int i, int j, int k, int l) {
        return this.from(this.f_7321008.color(i, j, k, l));
    }

    public void faceTex2(int i, int j, int k, int l) {
        this.f_7321008.lightColor(i, j, k, l);
    }

    public void postProcessFacePosition(double d, double e, double f) {
        this.f_7321008.postPosition(d, e, f);
    }

    public void fixupVertexColor(float f, float g, float h, int i) {
        this.f_7321008.setColor(f, g, h, i);
    }

    public RealmsBufferBuilder color(float f, float g, float h, float i) {
        return this.from(this.f_7321008.color(f, g, h, i));
    }

    public VertexFormat getVertexFormat() {
        return this.f_7321008.getFormat();
    }

    public BufferBuilder.State getState() {
        return this.f_7321008.getState();
    }

    public void faceTint(float f, float g, float h, int i) {
        this.f_7321008.multiplyColor(f, g, h, i);
    }

    public RealmsBufferBuilder tex2(int i, int j) {
        return this.from(this.f_7321008.texture(i, j));
    }

    public void putBulkData(int[] is) {
        this.f_7321008.vertices(is);
    }

    public RealmsBufferBuilder tex(double d, double e) {
        return this.from(this.f_7321008.texture(d, e));
    }

    public int getVertexCount() {
        return this.f_7321008.getVertexCount();
    }

    public void clear() {
        this.f_7321008.clear();
    }

    public RealmsBufferBuilder vertex(double d, double e, double f) {
        return this.from(this.f_7321008.vertex(d, e, f));
    }

    public void fixupQuadColor(float f, float g, float h) {
        this.f_7321008.setQuadColor(f, g, h);
    }

    public void noColor() {
        this.f_7321008.uncolored();
    }
}

