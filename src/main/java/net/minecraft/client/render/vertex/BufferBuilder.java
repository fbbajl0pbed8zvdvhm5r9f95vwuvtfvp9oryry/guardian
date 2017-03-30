package net.minecraft.client.render.vertex;

import com.google.common.primitives.Floats;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BufferBuilder {
    private static final Logger LOGGER = LogManager.getLogger();
    private ByteBuffer byteBuffer;
    private IntBuffer intBuffer;
    private ShortBuffer shortBuffer;
    private FloatBuffer floatBuffer;
    private int vertexCount;
    private VertexFormatElement currentElement;
    private int color;
    private boolean uncolored;
    private int drawMode;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private VertexFormat format;
    private boolean building;

    public BufferBuilder(int i) {
        this.byteBuffer = MemoryTracker.createByteBuffer(i * 4);
        this.intBuffer = this.byteBuffer.asIntBuffer();
        this.shortBuffer = this.byteBuffer.asShortBuffer();
        this.floatBuffer = this.byteBuffer.asFloatBuffer();
    }

    private void grow(int i) {
        if (MathHelper.roundUp(i, 4) / 4 > this.intBuffer.remaining() || this.vertexCount * this.format.getVertexSize() + i > this.byteBuffer.capacity()) {
            int j = this.byteBuffer.capacity();
            int k = j + MathHelper.roundUp(i, 2097152);
            LOGGER.debug("Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", j, k);
            int l = this.intBuffer.position();
            ByteBuffer byteBuffer = MemoryTracker.createByteBuffer(k);
            ((Buffer)this.byteBuffer).position(0);
            byteBuffer.put(this.byteBuffer);
            ((Buffer)byteBuffer).rewind();
            this.byteBuffer = byteBuffer;
            this.floatBuffer = this.byteBuffer.asFloatBuffer().asReadOnlyBuffer();
            this.intBuffer = this.byteBuffer.asIntBuffer();
            ((Buffer)this.intBuffer).position(l);
            this.shortBuffer = this.byteBuffer.asShortBuffer();
            ((Buffer)this.shortBuffer).position(l << 1);
        }
    }

    public void sortQuads(float f, float g, float h) {
        int i = this.vertexCount / 4;
        final float[] fs = new float[i];

        for (int j = 0; j < i; j++) {
            fs[j] = squaredDistance(
                this.floatBuffer,
                (float)(f + this.offsetX),
                (float)(g + this.offsetY),
                (float)(h + this.offsetZ),
                this.format.getIntSize(),
                j * this.format.getVertexSize()
            );
        }

        Integer[] integers = new Integer[i];

        for (int k = 0; k < integers.length; k++) {
            integers[k] = k;
        }

        Arrays.sort(integers, new Comparator<Integer>() {
            public int compare(Integer integer, Integer integer2) {
                return Floats.compare(fs[integer2], fs[integer]);
            }
        });
        BitSet bitSet = new BitSet();
        int l = this.format.getVertexSize();
        int[] is = new int[l];

        for (int m = bitSet.nextClearBit(0); m < integers.length; m = bitSet.nextClearBit(m + 1)) {
            int n = integers[m];
            if (n != m) {
                ((Buffer)this.intBuffer).limit(n * l + l);
                ((Buffer)this.intBuffer).position(n * l);
                this.intBuffer.get(is);
                int o = n;

                for (int p = integers[o]; o != m; p = integers[o]) {
                    ((Buffer)this.intBuffer).limit(p * l + l);
                    ((Buffer)this.intBuffer).position(p * l);
                    IntBuffer intBuffer = this.intBuffer.slice();
                    ((Buffer)this.intBuffer).limit(o * l + l);
                    ((Buffer)this.intBuffer).position(o * l);
                    this.intBuffer.put(intBuffer);
                    bitSet.set(o);
                    o = p;
                }

                ((Buffer)this.intBuffer).limit(m * l + l);
                ((Buffer)this.intBuffer).position(m * l);
                this.intBuffer.put(is);
            }

            bitSet.set(m);
        }
    }

    public BufferBuilder.State getState() {
        ((Buffer)this.intBuffer).rewind();
        int i = this.getBufferIndex();
        ((Buffer)this.intBuffer).limit(i);
        int[] is = new int[i];
        this.intBuffer.get(is);
        ((Buffer)this.intBuffer).limit(this.intBuffer.capacity());
        ((Buffer)this.intBuffer).position(i);
        return new BufferBuilder.State(is, new VertexFormat(this.format));
    }

    private int getBufferIndex() {
        return this.vertexCount * this.format.getIntSize();
    }

    private static float squaredDistance(FloatBuffer floatBuffer, float f, float g, float h, int i, int j) {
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

    public void setState(BufferBuilder.State state) {
        ((Buffer)this.intBuffer).clear();
        this.grow(state.getBuffer().length * 4);
        this.intBuffer.put(state.getBuffer());
        this.vertexCount = state.getVertexCount();
        this.format = new VertexFormat(state.getFormat());
    }

    public void clear() {
        this.vertexCount = 0;
        this.currentElement = null;
        this.color = 0;
    }

    public void begin(int i, VertexFormat vertexFormat) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }

        this.building = true;
        this.clear();
        this.drawMode = i;
        this.format = vertexFormat;
        this.currentElement = vertexFormat.getElement(this.color);
        this.uncolored = false;
        ((Buffer)this.byteBuffer).limit(this.byteBuffer.capacity());
    }

    public BufferBuilder texture(double d, double e) {
        int i = this.vertexCount * this.format.getVertexSize() + this.format.getOffset(this.color);
        switch (this.currentElement.getType()) {
            case FLOAT:
                this.byteBuffer.putFloat(i, (float)d);
                this.byteBuffer.putFloat(i + 4, (float)e);
                break;
            case UINT:
            case INT:
                this.byteBuffer.putInt(i, (int)d);
                this.byteBuffer.putInt(i + 4, (int)e);
                break;
            case USHORT:
            case SHORT:
                this.byteBuffer.putShort(i, (short)e);
                this.byteBuffer.putShort(i + 2, (short)d);
                break;
            case UBYTE:
            case BYTE:
                this.byteBuffer.put(i, (byte)e);
                this.byteBuffer.put(i + 1, (byte)d);
        }

        this.nextElement();
        return this;
    }

    public BufferBuilder texture(int i, int j) {
        int k = this.vertexCount * this.format.getVertexSize() + this.format.getOffset(this.color);
        switch (this.currentElement.getType()) {
            case FLOAT:
                this.byteBuffer.putFloat(k, i);
                this.byteBuffer.putFloat(k + 4, j);
                break;
            case UINT:
            case INT:
                this.byteBuffer.putInt(k, i);
                this.byteBuffer.putInt(k + 4, j);
                break;
            case USHORT:
            case SHORT:
                this.byteBuffer.putShort(k, (short)j);
                this.byteBuffer.putShort(k + 2, (short)i);
                break;
            case UBYTE:
            case BYTE:
                this.byteBuffer.put(k, (byte)j);
                this.byteBuffer.put(k + 1, (byte)i);
        }

        this.nextElement();
        return this;
    }

    public void lightColor(int i, int j, int k, int l) {
        int m = (this.vertexCount - 4) * this.format.getIntSize() + this.format.getUvOffset(1) / 4;
        int n = this.format.getVertexSize() >> 2;
        this.intBuffer.put(m, i);
        this.intBuffer.put(m + n, j);
        this.intBuffer.put(m + n * 2, k);
        this.intBuffer.put(m + n * 3, l);
    }

    public void postPosition(double d, double e, double f) {
        int i = this.format.getIntSize();
        int j = (this.vertexCount - 4) * i;

        for (int k = 0; k < 4; k++) {
            int l = j + k * i;
            int m = l + 1;
            int n = m + 1;
            this.intBuffer.put(l, Float.floatToRawIntBits((float)(d + this.offsetX) + Float.intBitsToFloat(this.intBuffer.get(l))));
            this.intBuffer.put(m, Float.floatToRawIntBits((float)(e + this.offsetY) + Float.intBitsToFloat(this.intBuffer.get(m))));
            this.intBuffer.put(n, Float.floatToRawIntBits((float)(f + this.offsetZ) + Float.intBitsToFloat(this.intBuffer.get(n))));
        }
    }

    private int getColorIndex(int i) {
        return ((this.vertexCount - i) * this.format.getVertexSize() + this.format.getColorOffset()) / 4;
    }

    public void multiplyColor(float f, float g, float h, int i) {
        int j = this.getColorIndex(i);
        int k = -1;
        if (!this.uncolored) {
            k = this.intBuffer.get(j);
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                int l = (int)((k & 0xFF) * f);
                int m = (int)((k >> 8 & 0xFF) * g);
                int n = (int)((k >> 16 & 0xFF) * h);
                k &= -16777216;
                k |= n << 16 | m << 8 | l;
            } else {
                int o = (int)((k >> 24 & 0xFF) * f);
                int p = (int)((k >> 16 & 0xFF) * g);
                int q = (int)((k >> 8 & 0xFF) * h);
                k &= 255;
                k |= o << 24 | p << 16 | q << 8;
            }
        }

        this.intBuffer.put(j, k);
    }

    private void setColor(int i, int j, float f) {
        int k = this.getColorIndex(j);
        int l = i >> 16 & 0xFF;
        int m = i >> 8 & 0xFF;
        int n = i & 0xFF;
        int o = (int)((i >> 24 & 0xFF) * f);
        this.setColor(k, l, m, n, o);
    }

    public void setColor(float f, float g, float h, int i) {
        int j = this.getColorIndex(i);
        int k = MathHelper.clamp((int)(f * 255.0F), 0, 255);
        int l = MathHelper.clamp((int)(g * 255.0F), 0, 255);
        int m = MathHelper.clamp((int)(h * 255.0F), 0, 255);
        this.setColor(j, k, l, m, 255);
    }

    private void setColor(int i, int j, int k, int l, int m) {
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            this.intBuffer.put(i, m << 24 | l << 16 | k << 8 | j);
        } else {
            this.intBuffer.put(i, j << 24 | k << 16 | l << 8 | m);
        }
    }

    public void uncolored() {
        this.uncolored = true;
    }

    public BufferBuilder color(float f, float g, float h, float i) {
        return this.color((int)(f * 255.0F), (int)(g * 255.0F), (int)(h * 255.0F), (int)(i * 255.0F));
    }

    public BufferBuilder color(int i, int j, int k, int l) {
        if (this.uncolored) {
            return this;
        }

        int m = this.vertexCount * this.format.getVertexSize() + this.format.getOffset(this.color);
        switch (this.currentElement.getType()) {
            case FLOAT:
                this.byteBuffer.putFloat(m, i / 255.0F);
                this.byteBuffer.putFloat(m + 4, j / 255.0F);
                this.byteBuffer.putFloat(m + 8, k / 255.0F);
                this.byteBuffer.putFloat(m + 12, l / 255.0F);
                break;
            case UINT:
            case INT:
                this.byteBuffer.putFloat(m, i);
                this.byteBuffer.putFloat(m + 4, j);
                this.byteBuffer.putFloat(m + 8, k);
                this.byteBuffer.putFloat(m + 12, l);
                break;
            case USHORT:
            case SHORT:
                this.byteBuffer.putShort(m, (short)i);
                this.byteBuffer.putShort(m + 2, (short)j);
                this.byteBuffer.putShort(m + 4, (short)k);
                this.byteBuffer.putShort(m + 6, (short)l);
                break;
            case UBYTE:
            case BYTE:
                if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                    this.byteBuffer.put(m, (byte)i);
                    this.byteBuffer.put(m + 1, (byte)j);
                    this.byteBuffer.put(m + 2, (byte)k);
                    this.byteBuffer.put(m + 3, (byte)l);
                } else {
                    this.byteBuffer.put(m, (byte)l);
                    this.byteBuffer.put(m + 1, (byte)k);
                    this.byteBuffer.put(m + 2, (byte)j);
                    this.byteBuffer.put(m + 3, (byte)i);
                }
        }

        this.nextElement();
        return this;
    }

    public void vertices(int[] is) {
        this.grow(is.length * 4);
        ((Buffer)this.intBuffer).position(this.getBufferIndex());
        this.intBuffer.put(is);
        this.vertexCount = this.vertexCount + is.length / this.format.getIntSize();
    }

    public void nextVertex() {
        this.vertexCount++;
        this.grow(this.format.getVertexSize());
    }

    public BufferBuilder vertex(double d, double e, double f) {
        int i = this.vertexCount * this.format.getVertexSize() + this.format.getOffset(this.color);
        switch (this.currentElement.getType()) {
            case FLOAT:
                this.byteBuffer.putFloat(i, (float)(d + this.offsetX));
                this.byteBuffer.putFloat(i + 4, (float)(e + this.offsetY));
                this.byteBuffer.putFloat(i + 8, (float)(f + this.offsetZ));
                break;
            case UINT:
            case INT:
                this.byteBuffer.putInt(i, Float.floatToRawIntBits((float)(d + this.offsetX)));
                this.byteBuffer.putInt(i + 4, Float.floatToRawIntBits((float)(e + this.offsetY)));
                this.byteBuffer.putInt(i + 8, Float.floatToRawIntBits((float)(f + this.offsetZ)));
                break;
            case USHORT:
            case SHORT:
                this.byteBuffer.putShort(i, (short)(d + this.offsetX));
                this.byteBuffer.putShort(i + 2, (short)(e + this.offsetY));
                this.byteBuffer.putShort(i + 4, (short)(f + this.offsetZ));
                break;
            case UBYTE:
            case BYTE:
                this.byteBuffer.put(i, (byte)(d + this.offsetX));
                this.byteBuffer.put(i + 1, (byte)(e + this.offsetY));
                this.byteBuffer.put(i + 2, (byte)(f + this.offsetZ));
        }

        this.nextElement();
        return this;
    }

    public void postNormal(float f, float g, float h) {
        int i = (byte)(f * 127.0F) & 255;
        int j = (byte)(g * 127.0F) & 255;
        int k = (byte)(h * 127.0F) & 255;
        int l = i | j << 8 | k << 16;
        int m = this.format.getVertexSize() >> 2;
        int n = (this.vertexCount - 4) * m + this.format.getNormalOffset() / 4;
        this.intBuffer.put(n, l);
        this.intBuffer.put(n + m, l);
        this.intBuffer.put(n + m * 2, l);
        this.intBuffer.put(n + m * 3, l);
    }

    private void nextElement() {
        this.color++;
        this.color = this.color % this.format.getElementCount();
        this.currentElement = this.format.getElement(this.color);
        if (this.currentElement.getUsage() == VertexFormatElement.Usage.PADDING) {
            this.nextElement();
        }
    }

    public BufferBuilder normal(float f, float g, float h) {
        int i = this.vertexCount * this.format.getVertexSize() + this.format.getOffset(this.color);
        switch (this.currentElement.getType()) {
            case FLOAT:
                this.byteBuffer.putFloat(i, f);
                this.byteBuffer.putFloat(i + 4, g);
                this.byteBuffer.putFloat(i + 8, h);
                break;
            case UINT:
            case INT:
                this.byteBuffer.putInt(i, (int)f);
                this.byteBuffer.putInt(i + 4, (int)g);
                this.byteBuffer.putInt(i + 8, (int)h);
                break;
            case USHORT:
            case SHORT:
                this.byteBuffer.putShort(i, (short)((int)f * 32767 & 65535));
                this.byteBuffer.putShort(i + 2, (short)((int)g * 32767 & 65535));
                this.byteBuffer.putShort(i + 4, (short)((int)h * 32767 & 65535));
                break;
            case UBYTE:
            case BYTE:
                this.byteBuffer.put(i, (byte)((int)f * 127 & 0xFF));
                this.byteBuffer.put(i + 1, (byte)((int)g * 127 & 0xFF));
                this.byteBuffer.put(i + 2, (byte)((int)h * 127 & 0xFF));
        }

        this.nextElement();
        return this;
    }

    public void offset(double d, double e, double f) {
        this.offsetX = d;
        this.offsetY = e;
        this.offsetZ = f;
    }

    public void end() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }

        this.building = false;
        ((Buffer)this.byteBuffer).position(0);
        ((Buffer)this.byteBuffer).limit(this.getBufferIndex() * 4);
    }

    public ByteBuffer getBuffer() {
        return this.byteBuffer;
    }

    public VertexFormat getFormat() {
        return this.format;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public int getDrawMode() {
        return this.drawMode;
    }

    public void setQuadColor(int i) {
        this.m_46503656(i, 1.0F);
    }

    public void m_46503656(int i, float f) {
        for (int j = 0; j < 4; j++) {
            this.setColor(i, j + 1, f);
        }
    }

    public void setQuadColor(float f, float g, float h) {
        for (int i = 0; i < 4; i++) {
            this.setColor(f, g, h, i + 1);
        }
    }

    @Environment(EnvType.CLIENT)
    public class State {
        private final int[] buffer;
        private final VertexFormat format;

        public State(int[] is, VertexFormat vertexFormat) {
            this.buffer = is;
            this.format = vertexFormat;
        }

        public int[] getBuffer() {
            return this.buffer;
        }

        public int getVertexCount() {
            return this.buffer.length / this.format.getIntSize();
        }

        public VertexFormat getFormat() {
            return this.format;
        }
    }
}

