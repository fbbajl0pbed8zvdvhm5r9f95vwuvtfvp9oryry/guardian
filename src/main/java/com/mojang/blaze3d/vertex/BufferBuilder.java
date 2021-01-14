package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.primitives.Floats;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BufferBuilder extends DefaultedVertexConsumer implements BufferVertexConsumer {
    private static final Logger LOGGER = LogManager.getLogger();
    private ByteBuffer buffer;
    private final List<BufferBuilder.DrawState> vertexCounts = Lists.newArrayList();
    private int lastRenderedCountIndex = 0;
    private int totalRenderedBytes = 0;
    private int nextElementByte = 0;
    private int totalUploadedBytes = 0;
    private int vertices;
    @Nullable
    private VertexFormatElement currentElement;
    private int elementIndex;
    private int mode;
    private VertexFormat format;
    private boolean fastFormat;
    private boolean fullFormat;
    private boolean building;

    public BufferBuilder(int capacity) {
        this.buffer = MemoryTracker.createByteBuffer(capacity * 4);
    }

    protected void ensureVertexCapacity() {
        this.ensureCapacity(this.format.getVertexSize());
    }

    private void ensureCapacity(int increaseAmount) {
        if (this.nextElementByte + increaseAmount > this.buffer.capacity()) {
            int i = this.buffer.capacity();
            int j = i + roundUp(increaseAmount);
            LOGGER.debug("Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", i, j);
            ByteBuffer byteBuffer = MemoryTracker.createByteBuffer(j);
            ((Buffer)this.buffer).position(0);
            byteBuffer.put(this.buffer);
            ((Buffer)byteBuffer).rewind();
            this.buffer = byteBuffer;
        }
    }

    private static int roundUp(int x) {
        int i = 2097152;
        if (x == 0) {
            return i;
        }

        if (x < 0) {
            i *= -1;
        }

        int j = x % i;
        return j == 0 ? x : x + i - j;
    }

    public void sortQuads(float f, float g, float h) {
        ((Buffer)this.buffer).clear();
        FloatBuffer floatBuffer = this.buffer.asFloatBuffer();
        int i = this.vertices / 4;
        float[] fs = new float[i];

        for (int j = 0; j < i; j++) {
            fs[j] = getQuadDistanceFromPlayer(floatBuffer, f, g, h, this.format.getIntegerSize(), this.totalRenderedBytes / 4 + j * this.format.getVertexSize());
        }

        int[] is = new int[i];
        int k = 0;

        while (k < is.length) {
            is[k] = k++;
        }

        IntArrays.mergeSort(is, (ix, j) -> Floats.compare(fs[j], fs[ix]));
        BitSet bitSet = new BitSet();
        FloatBuffer floatBuffer2 = MemoryTracker.createFloatBuffer(this.format.getIntegerSize() * 4);

        for (int l = bitSet.nextClearBit(0); l < is.length; l = bitSet.nextClearBit(l + 1)) {
            int m = is[l];
            if (m != l) {
                this.limitToVertex(floatBuffer, m);
                ((Buffer)floatBuffer2).clear();
                floatBuffer2.put(floatBuffer);
                int n = m;

                for (int o = is[n]; n != l; o = is[n]) {
                    this.limitToVertex(floatBuffer, o);
                    FloatBuffer floatBuffer3 = floatBuffer.slice();
                    this.limitToVertex(floatBuffer, n);
                    floatBuffer.put(floatBuffer3);
                    bitSet.set(n);
                    n = o;
                }

                this.limitToVertex(floatBuffer, l);
                ((Buffer)floatBuffer2).flip();
                floatBuffer.put(floatBuffer2);
            }

            bitSet.set(l);
        }
    }

    private void limitToVertex(FloatBuffer floatBuffer, int i) {
        int j = this.format.getIntegerSize() * 4;
        ((Buffer)floatBuffer).limit(this.totalRenderedBytes / 4 + (i + 1) * j);
        ((Buffer)floatBuffer).position(this.totalRenderedBytes / 4 + i * j);
    }

    public BufferBuilder.State getState() {
        ((Buffer)this.buffer).limit(this.nextElementByte);
        ((Buffer)this.buffer).position(this.totalRenderedBytes);
        ByteBuffer byteBuffer = ByteBuffer.allocate(this.vertices * this.format.getVertexSize());
        byteBuffer.put(this.buffer);
        ((Buffer)this.buffer).clear();
        return new BufferBuilder.State(byteBuffer, this.format);
    }

    private static float getQuadDistanceFromPlayer(FloatBuffer floatBuffer, float f, float g, float h, int i, int j) {
        float k = floatBuffer.get(j + i * 0 + 0);
        float l = floatBuffer.get(j + i * 0 + 1);
        float m = floatBuffer.get(j + i * 0 + 2);
        float n = floatBuffer.get(j + i * 1 + 0);
        float o = floatBuffer.get(j + i * 1 + 1);
        float p = floatBuffer.get(j + i * 1 + 2);
        float q = floatBuffer.get(j + i * 2 + 0);
        float r = floatBuffer.get(j + i * 2 + 1);
        float s = floatBuffer.get(j + i * 2 + 2);
        float t = floatBuffer.get(j + i * 3 + 0);
        float u = floatBuffer.get(j + i * 3 + 1);
        float v = floatBuffer.get(j + i * 3 + 2);
        float w = (k + n + q + t) * 0.25F - f;
        float x = (l + o + r + u) * 0.25F - g;
        float y = (m + p + s + v) * 0.25F - h;
        return w * w + x * x + y * y;
    }

    public void restoreState(BufferBuilder.State state) {
        ((Buffer)state.data).clear();
        int i = state.data.capacity();
        this.ensureCapacity(i);
        ((Buffer)this.buffer).limit(this.buffer.capacity());
        ((Buffer)this.buffer).position(this.totalRenderedBytes);
        this.buffer.put(state.data);
        ((Buffer)this.buffer).clear();
        VertexFormat vertexFormat = state.format;
        this.switchFormat(vertexFormat);
        this.vertices = i / vertexFormat.getVertexSize();
        this.nextElementByte = this.totalRenderedBytes + this.vertices * vertexFormat.getVertexSize();
    }

    public void begin(int i, VertexFormat vertexFormat) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }

        this.building = true;
        this.mode = i;
        this.switchFormat(vertexFormat);
        this.currentElement = vertexFormat.getElements().get(0);
        this.elementIndex = 0;
        ((Buffer)this.buffer).clear();
    }

    private void switchFormat(VertexFormat format) {
        if (this.format != format) {
            this.format = format;
            boolean bl = format == DefaultVertexFormat.NEW_ENTITY;
            boolean bl2 = format == DefaultVertexFormat.BLOCK;
            this.fastFormat = bl || bl2;
            this.fullFormat = bl;
        }
    }

    public void end() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }

        this.building = false;
        this.vertexCounts.add(new BufferBuilder.DrawState(this.format, this.vertices, this.mode));
        this.totalRenderedBytes = this.totalRenderedBytes + this.vertices * this.format.getVertexSize();
        this.vertices = 0;
        this.currentElement = null;
        this.elementIndex = 0;
    }

    @Override
    public void putByte(int index, byte byteValue) {
        this.buffer.put(this.nextElementByte + index, byteValue);
    }

    @Override
    public void putShort(int index, short shortValue) {
        this.buffer.putShort(this.nextElementByte + index, shortValue);
    }

    @Override
    public void putFloat(int index, float floatValue) {
        this.buffer.putFloat(this.nextElementByte + index, floatValue);
    }

    @Override
    public void endVertex() {
        if (this.elementIndex != 0) {
            throw new IllegalStateException("Not filled all elements of the vertex");
        }

        this.vertices++;
        this.ensureVertexCapacity();
    }

    @Override
    public void nextElement() {
        ImmutableList<VertexFormatElement> immutableList = this.format.getElements();
        this.elementIndex = (this.elementIndex + 1) % immutableList.size();
        this.nextElementByte = this.nextElementByte + this.currentElement.getByteSize();
        VertexFormatElement vertexFormatElement = immutableList.get(this.elementIndex);
        this.currentElement = vertexFormatElement;
        if (vertexFormatElement.getUsage() == VertexFormatElement.Usage.PADDING) {
            this.nextElement();
        }

        if (this.defaultColorSet && this.currentElement.getUsage() == VertexFormatElement.Usage.COLOR) {
            BufferVertexConsumer.super.color(this.defaultR, this.defaultG, this.defaultB, this.defaultA);
        }
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        if (this.defaultColorSet) {
            throw new IllegalStateException();
        } else {
            return BufferVertexConsumer.super.color(red, green, blue, alpha);
        }
    }

    @Override
    public void vertex(
        float x,
        float y,
        float z,
        float red,
        float green,
        float blue,
        float alpha,
        float texU,
        float texV,
        int overlayUV,
        int lightmapUV,
        float normalX,
        float normalY,
        float normalZ
    ) {
        if (this.defaultColorSet) {
            throw new IllegalStateException();
        }

        if (this.fastFormat) {
            this.putFloat(0, x);
            this.putFloat(4, y);
            this.putFloat(8, z);
            this.putByte(12, (byte)(red * 255.0F));
            this.putByte(13, (byte)(green * 255.0F));
            this.putByte(14, (byte)(blue * 255.0F));
            this.putByte(15, (byte)(alpha * 255.0F));
            this.putFloat(16, texU);
            this.putFloat(20, texV);
            int i;
            if (this.fullFormat) {
                this.putShort(24, (short)(overlayUV & 65535));
                this.putShort(26, (short)(overlayUV >> 16 & 65535));
                i = 28;
            } else {
                i = 24;
            }

            this.putShort(i + 0, (short)(lightmapUV & 65535));
            this.putShort(i + 2, (short)(lightmapUV >> 16 & 65535));
            this.putByte(i + 4, BufferVertexConsumer.normalIntValue(normalX));
            this.putByte(i + 5, BufferVertexConsumer.normalIntValue(normalY));
            this.putByte(i + 6, BufferVertexConsumer.normalIntValue(normalZ));
            this.nextElementByte += i + 8;
            this.endVertex();
        } else {
            super.vertex(x, y, z, red, green, blue, alpha, texU, texV, overlayUV, lightmapUV, normalX, normalY, normalZ);
        }
    }

    public Pair<BufferBuilder.DrawState, ByteBuffer> popNextBuffer() {
        BufferBuilder.DrawState drawState = this.vertexCounts.get(this.lastRenderedCountIndex++);
        ((Buffer)this.buffer).position(this.totalUploadedBytes);
        this.totalUploadedBytes = this.totalUploadedBytes + drawState.vertexCount() * drawState.format().getVertexSize();
        ((Buffer)this.buffer).limit(this.totalUploadedBytes);
        if (this.lastRenderedCountIndex == this.vertexCounts.size() && this.vertices == 0) {
            this.clear();
        }

        ByteBuffer byteBuffer = this.buffer.slice();
        ((Buffer)this.buffer).clear();
        return Pair.of(drawState, byteBuffer);
    }

    public void clear() {
        if (this.totalRenderedBytes != this.totalUploadedBytes) {
            LOGGER.warn("Bytes mismatch " + this.totalRenderedBytes + " " + this.totalUploadedBytes);
        }

        this.discard();
    }

    public void discard() {
        this.totalRenderedBytes = 0;
        this.totalUploadedBytes = 0;
        this.nextElementByte = 0;
        this.vertexCounts.clear();
        this.lastRenderedCountIndex = 0;
    }

    @Override
    public VertexFormatElement currentElement() {
        if (this.currentElement == null) {
            throw new IllegalStateException("BufferBuilder not started");
        } else {
            return this.currentElement;
        }
    }

    public boolean building() {
        return this.building;
    }

    @Environment(EnvType.CLIENT)
    public static final class DrawState {
        private final VertexFormat format;
        private final int vertexCount;
        private final int mode;

        private DrawState(VertexFormat vertexFormat, int i, int j) {
            this.format = vertexFormat;
            this.vertexCount = i;
            this.mode = j;
        }

        public VertexFormat format() {
            return this.format;
        }

        public int vertexCount() {
            return this.vertexCount;
        }

        public int mode() {
            return this.mode;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class State {
        private final ByteBuffer data;
        private final VertexFormat format;

        private State(ByteBuffer byteBuffer, VertexFormat vertexFormat) {
            this.data = byteBuffer;
            this.format = vertexFormat;
        }
    }
}

