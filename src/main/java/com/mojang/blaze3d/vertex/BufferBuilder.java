package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.primitives.Floats;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.logging.LogUtils;
import com.mojang.math.Vector3f;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.mutable.MutableInt;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class BufferBuilder extends DefaultedVertexConsumer implements BufferVertexConsumer {
    private static final int GROWTH_SIZE = 2097152;
    private static final Logger LOGGER = LogUtils.getLogger();
    private ByteBuffer buffer;
    private int renderedBufferCount;
    private int renderedBufferPointer;
    private int nextElementByte;
    private int vertices;
    @Nullable
    private VertexFormatElement currentElement;
    private int elementIndex;
    private VertexFormat format;
    private VertexFormat.Mode mode;
    private boolean fastFormat;
    private boolean fullFormat;
    private boolean building;
    @Nullable
    private Vector3f[] sortingPoints;
    private float sortX = Float.NaN;
    private float sortY = Float.NaN;
    private float sortZ = Float.NaN;
    private boolean indexOnly;

    public BufferBuilder(int i) {
        this.buffer = MemoryTracker.create(i * 6);
    }

    private void ensureVertexCapacity() {
        this.ensureCapacity(this.format.getVertexSize());
    }

    private void ensureCapacity(int i) {
        if (this.nextElementByte + i > this.buffer.capacity()) {
            int j = this.buffer.capacity();
            int k = j + roundUp(i);
            LOGGER.debug((String)"Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", (Object)j, (Object)k);
            ByteBuffer byteBuffer = MemoryTracker.resize(this.buffer, k);
            byteBuffer.rewind();
            this.buffer = byteBuffer;
        }
    }

    private static int roundUp(int i) {
        int j = 2097152;
        if (i == 0) {
            return j;
        } else {
            if (i < 0) {
                j *= -1;
            }

            int k = i % j;
            return k == 0 ? i : i + j - k;
        }
    }

    public void setQuadSortOrigin(float f, float g, float h) {
        if (this.mode == VertexFormat.Mode.QUADS) {
            if (this.sortX != f || this.sortY != g || this.sortZ != h) {
                this.sortX = f;
                this.sortY = g;
                this.sortZ = h;
                if (this.sortingPoints == null) {
                    this.sortingPoints = this.makeQuadSortingPoints();
                }
            }

        }
    }

    public SortState getSortState() {
        return new SortState(this.mode, this.vertices, this.sortingPoints, this.sortX, this.sortY, this.sortZ);
    }

    public void restoreSortState(SortState sortState) {
        this.buffer.rewind();
        this.mode = sortState.mode;
        this.vertices = sortState.vertices;
        this.nextElementByte = this.renderedBufferPointer;
        this.sortingPoints = sortState.sortingPoints;
        this.sortX = sortState.sortX;
        this.sortY = sortState.sortY;
        this.sortZ = sortState.sortZ;
        this.indexOnly = true;
    }

    public void begin(VertexFormat.Mode mode, VertexFormat vertexFormat) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        } else {
            this.building = true;
            this.mode = mode;
            this.switchFormat(vertexFormat);
            this.currentElement = (VertexFormatElement)vertexFormat.getElements().get(0);
            this.elementIndex = 0;
            this.buffer.rewind();
        }
    }

    private void switchFormat(VertexFormat vertexFormat) {
        if (this.format != vertexFormat) {
            this.format = vertexFormat;
            boolean bl = vertexFormat == DefaultVertexFormat.NEW_ENTITY;
            boolean bl2 = vertexFormat == DefaultVertexFormat.BLOCK;
            this.fastFormat = bl || bl2;
            this.fullFormat = bl;
        }
    }

    private IntConsumer intConsumer(int i, VertexFormat.IndexType indexType) {
        MutableInt mutableInt = new MutableInt(i);
        IntConsumer var10000;
        switch (indexType) {
            case BYTE:
                var10000 = (ix) -> {
                    this.buffer.put(mutableInt.getAndIncrement(), (byte)ix);
                };
                break;
            case SHORT:
                var10000 = (ix) -> {
                    this.buffer.putShort(mutableInt.getAndAdd(2), (short)ix);
                };
                break;
            case INT:
                var10000 = (ix) -> {
                    this.buffer.putInt(mutableInt.getAndAdd(4), ix);
                };
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    private Vector3f[] makeQuadSortingPoints() {
        FloatBuffer floatBuffer = this.buffer.asFloatBuffer();
        int i = this.renderedBufferPointer / 4;
        int j = this.format.getIntegerSize();
        int k = j * this.mode.primitiveStride;
        int l = this.vertices / this.mode.primitiveStride;
        Vector3f[] vector3fs = new Vector3f[l];

        for(int m = 0; m < l; ++m) {
            float f = floatBuffer.get(i + m * k + 0);
            float g = floatBuffer.get(i + m * k + 1);
            float h = floatBuffer.get(i + m * k + 2);
            float n = floatBuffer.get(i + m * k + j * 2 + 0);
            float o = floatBuffer.get(i + m * k + j * 2 + 1);
            float p = floatBuffer.get(i + m * k + j * 2 + 2);
            float q = (f + n) / 2.0F;
            float r = (g + o) / 2.0F;
            float s = (h + p) / 2.0F;
            vector3fs[m] = new Vector3f(q, r, s);
        }

        return vector3fs;
    }

    private void putSortedQuadIndices(VertexFormat.IndexType indexType) {
        float[] fs = new float[this.sortingPoints.length];
        int[] is = new int[this.sortingPoints.length];

        for(int i = 0; i < this.sortingPoints.length; is[i] = i++) {
            float f = this.sortingPoints[i].x() - this.sortX;
            float g = this.sortingPoints[i].y() - this.sortY;
            float h = this.sortingPoints[i].z() - this.sortZ;
            fs[i] = f * f + g * g + h * h;
        }

        IntArrays.mergeSort(is, (ix, jx) -> {
            return Floats.compare(fs[jx], fs[ix]);
        });
        IntConsumer intConsumer = this.intConsumer(this.nextElementByte, indexType);
        int[] var10 = is;
        int var11 = is.length;

        for(int var12 = 0; var12 < var11; ++var12) {
            int j = var10[var12];
            intConsumer.accept(j * this.mode.primitiveStride + 0);
            intConsumer.accept(j * this.mode.primitiveStride + 1);
            intConsumer.accept(j * this.mode.primitiveStride + 2);
            intConsumer.accept(j * this.mode.primitiveStride + 2);
            intConsumer.accept(j * this.mode.primitiveStride + 3);
            intConsumer.accept(j * this.mode.primitiveStride + 0);
        }

    }

    public boolean isCurrentBatchEmpty() {
        return this.vertices == 0;
    }

    @Nullable
    public RenderedBuffer endOrDiscardIfEmpty() {
        this.ensureDrawing();
        if (this.isCurrentBatchEmpty()) {
            this.reset();
            return null;
        } else {
            RenderedBuffer renderedBuffer = this.storeRenderedBuffer();
            this.reset();
            return renderedBuffer;
        }
    }

    public RenderedBuffer end() {
        this.ensureDrawing();
        RenderedBuffer renderedBuffer = this.storeRenderedBuffer();
        this.reset();
        return renderedBuffer;
    }

    private void ensureDrawing() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
    }

    private RenderedBuffer storeRenderedBuffer() {
        int i = this.mode.indexCount(this.vertices);
        int j = !this.indexOnly ? this.vertices * this.format.getVertexSize() : 0;
        VertexFormat.IndexType indexType = VertexFormat.IndexType.least(i);
        boolean bl2;
        int m;
        int n;
        if (this.sortingPoints != null) {
            n = Mth.roundToward(i * indexType.bytes, 4);
            this.ensureCapacity(n);
            this.putSortedQuadIndices(indexType);
            bl2 = false;
            this.nextElementByte += n;
            m = j + n;
        } else {
            bl2 = true;
            m = j;
        }

        n = this.renderedBufferPointer;
        this.renderedBufferPointer += m;
        ++this.renderedBufferCount;
        DrawState drawState = new DrawState(this.format, this.vertices, i, this.mode, indexType, this.indexOnly, bl2);
        return new RenderedBuffer(n, drawState);
    }

    private void reset() {
        this.building = false;
        this.vertices = 0;
        this.currentElement = null;
        this.elementIndex = 0;
        this.sortingPoints = null;
        this.sortX = Float.NaN;
        this.sortY = Float.NaN;
        this.sortZ = Float.NaN;
        this.indexOnly = false;
    }

    public void putByte(int i, byte b) {
        this.buffer.put(this.nextElementByte + i, b);
    }

    public void putShort(int i, short s) {
        this.buffer.putShort(this.nextElementByte + i, s);
    }

    public void putFloat(int i, float f) {
        this.buffer.putFloat(this.nextElementByte + i, f);
    }

    public void endVertex() {
        if (this.elementIndex != 0) {
            throw new IllegalStateException("Not filled all elements of the vertex");
        } else {
            ++this.vertices;
            this.ensureVertexCapacity();
            if (this.mode == VertexFormat.Mode.LINES || this.mode == VertexFormat.Mode.LINE_STRIP) {
                int i = this.format.getVertexSize();
                this.buffer.put(this.nextElementByte, this.buffer, this.nextElementByte - i, i);
                this.nextElementByte += i;
                ++this.vertices;
                this.ensureVertexCapacity();
            }

        }
    }

    public void nextElement() {
        ImmutableList<VertexFormatElement> immutableList = this.format.getElements();
        this.elementIndex = (this.elementIndex + 1) % immutableList.size();
        this.nextElementByte += this.currentElement.getByteSize();
        VertexFormatElement vertexFormatElement = (VertexFormatElement)immutableList.get(this.elementIndex);
        this.currentElement = vertexFormatElement;
        if (vertexFormatElement.getUsage() == VertexFormatElement.Usage.PADDING) {
            this.nextElement();
        }

        if (this.defaultColorSet && this.currentElement.getUsage() == VertexFormatElement.Usage.COLOR) {
            BufferVertexConsumer.super.color(this.defaultR, this.defaultG, this.defaultB, this.defaultA);
        }

    }

    public VertexConsumer color(int i, int j, int k, int l) {
        if (this.defaultColorSet) {
            throw new IllegalStateException();
        } else {
            return BufferVertexConsumer.super.color(i, j, k, l);
        }
    }

    public void vertex(float f, float g, float h, float i, float j, float k, float l, float m, float n, int o, int p, float q, float r, float s) {
        if (this.defaultColorSet) {
            throw new IllegalStateException();
        } else if (this.fastFormat) {
            this.putFloat(0, f);
            this.putFloat(4, g);
            this.putFloat(8, h);
            this.putByte(12, (byte)((int)(i * 255.0F)));
            this.putByte(13, (byte)((int)(j * 255.0F)));
            this.putByte(14, (byte)((int)(k * 255.0F)));
            this.putByte(15, (byte)((int)(l * 255.0F)));
            this.putFloat(16, m);
            this.putFloat(20, n);
            byte u;
            if (this.fullFormat) {
                this.putShort(24, (short)(o & '\uffff'));
                this.putShort(26, (short)(o >> 16 & '\uffff'));
                u = 28;
            } else {
                u = 24;
            }

            this.putShort(u + 0, (short)(p & '\uffff'));
            this.putShort(u + 2, (short)(p >> 16 & '\uffff'));
            this.putByte(u + 4, BufferVertexConsumer.normalIntValue(q));
            this.putByte(u + 5, BufferVertexConsumer.normalIntValue(r));
            this.putByte(u + 6, BufferVertexConsumer.normalIntValue(s));
            this.nextElementByte += u + 8;
            this.endVertex();
        } else {
            super.vertex(f, g, h, i, j, k, l, m, n, o, p, q, r, s);
        }
    }

    void releaseRenderedBuffer() {
        if (this.renderedBufferCount > 0 && --this.renderedBufferCount == 0) {
            this.clear();
        }

    }

    public void clear() {
        if (this.renderedBufferCount > 0) {
            LOGGER.warn("Clearing BufferBuilder with unused batches");
        }

        this.discard();
    }

    public void discard() {
        this.renderedBufferCount = 0;
        this.renderedBufferPointer = 0;
        this.nextElementByte = 0;
    }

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

    ByteBuffer bufferSlice(int i, int j) {
        return MemoryUtil.memSlice(this.buffer, i, j - i);
    }

    @Environment(EnvType.CLIENT)
    public static class SortState {
        final VertexFormat.Mode mode;
        final int vertices;
        @Nullable
        final Vector3f[] sortingPoints;
        final float sortX;
        final float sortY;
        final float sortZ;

        SortState(VertexFormat.Mode mode, int i, @Nullable Vector3f[] vector3fs, float f, float g, float h) {
            this.mode = mode;
            this.vertices = i;
            this.sortingPoints = vector3fs;
            this.sortX = f;
            this.sortY = g;
            this.sortZ = h;
        }
    }

    @Environment(EnvType.CLIENT)
    public class RenderedBuffer {
        private final int pointer;
        private final DrawState drawState;
        private boolean released;

        RenderedBuffer(int i, DrawState drawState) {
            this.pointer = i;
            this.drawState = drawState;
        }

        public ByteBuffer vertexBuffer() {
            int i = this.pointer + this.drawState.vertexBufferStart();
            int j = this.pointer + this.drawState.vertexBufferEnd();
            return BufferBuilder.this.bufferSlice(i, j);
        }

        public ByteBuffer indexBuffer() {
            int i = this.pointer + this.drawState.indexBufferStart();
            int j = this.pointer + this.drawState.indexBufferEnd();
            return BufferBuilder.this.bufferSlice(i, j);
        }

        public DrawState drawState() {
            return this.drawState;
        }

        public boolean isEmpty() {
            return this.drawState.vertexCount == 0;
        }

        public void release() {
            if (this.released) {
                throw new IllegalStateException("Buffer has already been released!");
            } else {
                BufferBuilder.this.releaseRenderedBuffer();
                this.released = true;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record DrawState(VertexFormat format, int vertexCount, int indexCount, VertexFormat.Mode mode, VertexFormat.IndexType indexType, boolean indexOnly, boolean sequentialIndex) {
        public DrawState(VertexFormat vertexFormat, int i, int j, VertexFormat.Mode mode, VertexFormat.IndexType indexType, boolean bl, boolean bl2) {
            this.format = vertexFormat;
            this.vertexCount = i;
            this.indexCount = j;
            this.mode = mode;
            this.indexType = indexType;
            this.indexOnly = bl;
            this.sequentialIndex = bl2;
        }

        public int vertexBufferSize() {
            return this.vertexCount * this.format.getVertexSize();
        }

        public int vertexBufferStart() {
            return 0;
        }

        public int vertexBufferEnd() {
            return this.vertexBufferSize();
        }

        public int indexBufferStart() {
            return this.indexOnly ? 0 : this.vertexBufferEnd();
        }

        public int indexBufferEnd() {
            return this.indexBufferStart() + this.indexBufferSize();
        }

        private int indexBufferSize() {
            return this.sequentialIndex ? 0 : this.indexCount * this.indexType.bytes;
        }

        public int bufferSize() {
            return this.indexBufferEnd();
        }

        public VertexFormat format() {
            return this.format;
        }

        public int vertexCount() {
            return this.vertexCount;
        }

        public int indexCount() {
            return this.indexCount;
        }

        public VertexFormat.Mode mode() {
            return this.mode;
        }

        public VertexFormat.IndexType indexType() {
            return this.indexType;
        }

        public boolean indexOnly() {
            return this.indexOnly;
        }

        public boolean sequentialIndex() {
            return this.sequentialIndex;
        }
    }
}

