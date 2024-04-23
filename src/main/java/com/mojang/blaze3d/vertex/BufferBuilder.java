package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.mutable.MutableInt;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class BufferBuilder extends DefaultedVertexConsumer implements BufferVertexConsumer {
    private static final int MAX_GROWTH_SIZE = 2097152;
    private static final Logger LOGGER = LogUtils.getLogger();
    private ByteBuffer buffer;
    private boolean closed;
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
    @Nullable
    private VertexSorting sorting;
    private boolean indexOnly;

    public BufferBuilder(int capacity) {
        this.buffer = MemoryTracker.create(capacity);
    }

    private void ensureVertexCapacity() {
        this.ensureCapacity(this.format.getVertexSize());
    }

    private void ensureCapacity(int increaseAmount) {
        if (this.nextElementByte + increaseAmount > this.buffer.capacity()) {
            int i = this.buffer.capacity();
            int j = Math.min(i, 2097152);
            int k = i + increaseAmount;
            int l = Math.max(i + j, k);
            LOGGER.debug("Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", i, l);
            ByteBuffer byteBuffer = MemoryTracker.resize(this.buffer, l);
            byteBuffer.rewind();
            this.buffer = byteBuffer;
        }
    }

    public void setQuadSorting(VertexSorting quadSorting) {
        if (this.mode == VertexFormat.Mode.QUADS) {
            this.sorting = quadSorting;
            if (this.sortingPoints == null) {
                this.sortingPoints = this.makeQuadSortingPoints();
            }
        }
    }

    public BufferBuilder.SortState getSortState() {
        return new BufferBuilder.SortState(this.mode, this.vertices, this.sortingPoints, this.sorting);
    }

    private void checkOpen() {
        if (this.closed) {
            throw new IllegalStateException("This BufferBuilder has been closed");
        }
    }

    public void restoreSortState(BufferBuilder.SortState sortState) {
        this.checkOpen();
        this.buffer.rewind();
        this.mode = sortState.mode;
        this.vertices = sortState.vertices;
        this.nextElementByte = this.renderedBufferPointer;
        this.sortingPoints = sortState.sortingPoints;
        this.sorting = sortState.sorting;
        this.indexOnly = true;
    }

    public void begin(VertexFormat.Mode mode, VertexFormat format) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }

        this.checkOpen();
        this.building = true;
        this.mode = mode;
        this.switchFormat(format);
        this.currentElement = format.getElements().get(0);
        this.elementIndex = 0;
        this.buffer.rewind();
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

    private IntConsumer intConsumer(int nextElementByte, VertexFormat.IndexType indexType) {
        MutableInt mutableInt = new MutableInt(nextElementByte);

        return switch (indexType) {
            case SHORT -> i -> this.buffer.putShort(mutableInt.getAndAdd(2), (short)i);
            case INT -> i -> this.buffer.putInt(mutableInt.getAndAdd(4), i);
        };
    }

    private Vector3f[] makeQuadSortingPoints() {
        FloatBuffer floatBuffer = this.buffer.asFloatBuffer();
        int i = this.renderedBufferPointer / 4;
        int j = this.format.getIntegerSize();
        int k = j * this.mode.primitiveStride;
        int l = this.vertices / this.mode.primitiveStride;
        Vector3f[] vector3fs = new Vector3f[l];

        for (int m = 0; m < l; m++) {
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
        if (this.sortingPoints != null && this.sorting != null) {
            int[] is = this.sorting.sort(this.sortingPoints);
            IntConsumer intConsumer = this.intConsumer(this.nextElementByte, indexType);

            for (int i : is) {
                intConsumer.accept(i * this.mode.primitiveStride + 0);
                intConsumer.accept(i * this.mode.primitiveStride + 1);
                intConsumer.accept(i * this.mode.primitiveStride + 2);
                intConsumer.accept(i * this.mode.primitiveStride + 2);
                intConsumer.accept(i * this.mode.primitiveStride + 3);
                intConsumer.accept(i * this.mode.primitiveStride + 0);
            }
        } else {
            throw new IllegalStateException("Sorting state uninitialized");
        }
    }

    public boolean isCurrentBatchEmpty() {
        return this.vertices == 0;
    }

    @Nullable
    public BufferBuilder.RenderedBuffer endOrDiscardIfEmpty() {
        this.ensureDrawing();
        if (this.isCurrentBatchEmpty()) {
            this.reset();
            return null;
        } else {
            BufferBuilder.RenderedBuffer renderedBuffer = this.storeRenderedBuffer();
            this.reset();
            return renderedBuffer;
        }
    }

    public BufferBuilder.RenderedBuffer end() {
        this.ensureDrawing();
        BufferBuilder.RenderedBuffer renderedBuffer = this.storeRenderedBuffer();
        this.reset();
        return renderedBuffer;
    }

    private void ensureDrawing() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
    }

    private BufferBuilder.RenderedBuffer storeRenderedBuffer() {
        int i = this.mode.indexCount(this.vertices);
        int j = !this.indexOnly ? this.vertices * this.format.getVertexSize() : 0;
        VertexFormat.IndexType indexType = VertexFormat.IndexType.least(this.vertices);
        boolean bl;
        int l;
        if (this.sortingPoints != null) {
            int k = Mth.roundToward(i * indexType.bytes, 4);
            this.ensureCapacity(k);
            this.putSortedQuadIndices(indexType);
            bl = false;
            this.nextElementByte += k;
            l = j + k;
        } else {
            bl = true;
            l = j;
        }

        int n = this.renderedBufferPointer;
        this.renderedBufferPointer += l;
        this.renderedBufferCount++;
        BufferBuilder.DrawState drawState = new BufferBuilder.DrawState(this.format, this.vertices, i, this.mode, indexType, this.indexOnly, bl);
        return new BufferBuilder.RenderedBuffer(n, drawState);
    }

    private void reset() {
        this.building = false;
        this.vertices = 0;
        this.currentElement = null;
        this.elementIndex = 0;
        this.sortingPoints = null;
        this.sorting = null;
        this.indexOnly = false;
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
        if (this.mode == VertexFormat.Mode.LINES || this.mode == VertexFormat.Mode.LINE_STRIP) {
            int i = this.format.getVertexSize();
            this.buffer.put(this.nextElementByte, this.buffer, this.nextElementByte - i, i);
            this.nextElementByte += i;
            this.vertices++;
            this.ensureVertexCapacity();
        }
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

    public void release() {
        if (this.renderedBufferCount > 0) {
            throw new IllegalStateException("BufferBuilder closed with unused batches");
        }

        if (this.building) {
            throw new IllegalStateException("Cannot close BufferBuilder while it is building");
        }

        if (!this.closed) {
            this.closed = true;
            MemoryTracker.free(this.buffer);
        }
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

    ByteBuffer bufferSlice(int startPointer, int endPointer) {
        return MemoryUtil.memSlice(this.buffer, startPointer, endPointer - startPointer);
    }

    @Environment(EnvType.CLIENT)
    public record DrawState(
        VertexFormat format,
        int vertexCount,
        int indexCount,
        VertexFormat.Mode mode,
        VertexFormat.IndexType indexType,
        boolean indexOnly,
        boolean sequentialIndex
    ) {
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
    }

    @Environment(EnvType.CLIENT)
    public class RenderedBuffer {
        private final int pointer;
        private final BufferBuilder.DrawState drawState;
        private boolean released;

        RenderedBuffer(final int pointer, final BufferBuilder.DrawState drawState) {
            this.pointer = pointer;
            this.drawState = drawState;
        }

        @Nullable
        public ByteBuffer vertexBuffer() {
            if (this.drawState.indexOnly()) {
                return null;
            }

            int i = this.pointer + this.drawState.vertexBufferStart();
            int j = this.pointer + this.drawState.vertexBufferEnd();
            return BufferBuilder.this.bufferSlice(i, j);
        }

        @Nullable
        public ByteBuffer indexBuffer() {
            if (this.drawState.sequentialIndex()) {
                return null;
            }

            int i = this.pointer + this.drawState.indexBufferStart();
            int j = this.pointer + this.drawState.indexBufferEnd();
            return BufferBuilder.this.bufferSlice(i, j);
        }

        public BufferBuilder.DrawState drawState() {
            return this.drawState;
        }

        public boolean isEmpty() {
            return this.drawState.vertexCount == 0;
        }

        public void release() {
            if (this.released) {
                throw new IllegalStateException("Buffer has already been released!");
            }

            BufferBuilder.this.releaseRenderedBuffer();
            this.released = true;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SortState {
        final VertexFormat.Mode mode;
        final int vertices;
        @Nullable
        final Vector3f[] sortingPoints;
        @Nullable
        final VertexSorting sorting;

        SortState(VertexFormat.Mode mode, int vertices, @Nullable Vector3f[] sortingPoints, @Nullable VertexSorting sorting) {
            this.mode = mode;
            this.vertices = vertices;
            this.sortingPoints = sortingPoints;
            this.sorting = sorting;
        }
    }
}

