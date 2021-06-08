package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.primitives.Floats;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Vector3f;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BufferBuilder extends DefaultedVertexConsumer implements BufferVertexConsumer {
    private static final int GROWTH_SIZE = 2097152;
    private static final Logger LOGGER = LogManager.getLogger();
    private ByteBuffer buffer;
    private final List<BufferBuilder.DrawState> drawStates = Lists.newArrayList();
    private int lastPoppedStateIndex;
    private int totalRenderedBytes;
    private int nextElementByte;
    private int totalUploadedBytes;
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

    public BufferBuilder(int capacity) {
        this.buffer = MemoryTracker.createByteBuffer(capacity * 6);
    }

    private void ensureVertexCapacity() {
        this.ensureCapacity(this.format.getVertexSize());
    }

    private void ensureCapacity(int increaseAmount) {
        if (this.nextElementByte + increaseAmount > this.buffer.capacity()) {
            int i = this.buffer.capacity();
            int j = i + roundUp(increaseAmount);
            LOGGER.debug("Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", i, j);
            ByteBuffer byteBuffer = MemoryTracker.createByteBuffer(j);
            this.buffer.position(0);
            byteBuffer.put(this.buffer);
            byteBuffer.rewind();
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

    public void setQuadSortOrigin(float sortX, float sortY, float sortZ) {
        if (this.mode == VertexFormat.Mode.QUADS) {
            if (this.sortX != sortX || this.sortY != sortY || this.sortZ != sortZ) {
                this.sortX = sortX;
                this.sortY = sortY;
                this.sortZ = sortZ;
                if (this.sortingPoints == null) {
                    this.sortingPoints = this.makeQuadSortingPoints();
                }
            }
        }
    }

    public BufferBuilder.SortState getSortState() {
        return new BufferBuilder.SortState(this.mode, this.vertices, this.sortingPoints, this.sortX, this.sortY, this.sortZ);
    }

    public void restoreSortState(BufferBuilder.SortState sortState) {
        this.buffer.clear();
        this.mode = sortState.mode;
        this.vertices = sortState.vertices;
        this.nextElementByte = this.totalRenderedBytes;
        this.sortingPoints = sortState.sortingPoints;
        this.sortX = sortState.sortX;
        this.sortY = sortState.sortY;
        this.sortZ = sortState.sortZ;
        this.indexOnly = true;
    }

    public void begin(VertexFormat.Mode mode, VertexFormat format) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }

        this.building = true;
        this.mode = mode;
        this.switchFormat(format);
        this.currentElement = format.getElements().get(0);
        this.elementIndex = 0;
        this.buffer.clear();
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

    private IntConsumer intConsumer(VertexFormat.IndexType indexType) {
        switch (indexType) {
            case BYTE:
                return indexCount -> this.buffer.put((byte)indexCount);
            case SHORT:
                return indexCount -> this.buffer.putShort((short)indexCount);
            case INT:
            default:
                return indexCount -> this.buffer.putInt(indexCount);
        }
    }

    private Vector3f[] makeQuadSortingPoints() {
        FloatBuffer floatBuffer = this.buffer.asFloatBuffer();
        int i = this.totalRenderedBytes / 4;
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
        float[] fs = new float[this.sortingPoints.length];
        int[] is = new int[this.sortingPoints.length];

        for (int i = 0; i < this.sortingPoints.length; is[i] = i++) {
            float f = this.sortingPoints[i].x() - this.sortX;
            float g = this.sortingPoints[i].y() - this.sortY;
            float h = this.sortingPoints[i].z() - this.sortZ;
            fs[i] = f * f + g * g + h * h;
        }

        IntArrays.mergeSort(is, (index1, index2) -> Floats.compare(fs[index2], fs[index1]));
        IntConsumer intConsumer = this.intConsumer(indexType);
        this.buffer.position(this.nextElementByte);

        for (int j : is) {
            intConsumer.accept(j * this.mode.primitiveStride + 0);
            intConsumer.accept(j * this.mode.primitiveStride + 1);
            intConsumer.accept(j * this.mode.primitiveStride + 2);
            intConsumer.accept(j * this.mode.primitiveStride + 2);
            intConsumer.accept(j * this.mode.primitiveStride + 3);
            intConsumer.accept(j * this.mode.primitiveStride + 0);
        }
    }

    public void end() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }

        int i = this.mode.indexCount(this.vertices);
        VertexFormat.IndexType indexType = VertexFormat.IndexType.least(i);
        boolean bl;
        if (this.sortingPoints != null) {
            int j = Mth.roundToward(i * indexType.bytes, 4);
            this.ensureCapacity(j);
            this.putSortedQuadIndices(indexType);
            bl = false;
            this.nextElementByte += j;
            this.totalRenderedBytes = this.totalRenderedBytes + this.vertices * this.format.getVertexSize() + j;
        } else {
            bl = true;
            this.totalRenderedBytes = this.totalRenderedBytes + this.vertices * this.format.getVertexSize();
        }

        this.building = false;
        this.drawStates.add(new BufferBuilder.DrawState(this.format, this.vertices, i, this.mode, indexType, this.indexOnly, bl));
        this.vertices = 0;
        this.currentElement = null;
        this.elementIndex = 0;
        this.sortingPoints = null;
        this.sortX = Float.NaN;
        this.sortY = Float.NaN;
        this.sortZ = Float.NaN;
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
            this.buffer.position(this.nextElementByte);
            ByteBuffer byteBuffer = this.buffer.duplicate();
            byteBuffer.position(this.nextElementByte - i).limit(this.nextElementByte);
            this.buffer.put(byteBuffer);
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

    public Pair<BufferBuilder.DrawState, ByteBuffer> popNextBuffer() {
        BufferBuilder.DrawState drawState = this.drawStates.get(this.lastPoppedStateIndex++);
        this.buffer.position(this.totalUploadedBytes);
        this.totalUploadedBytes = this.totalUploadedBytes + Mth.roundToward(drawState.bufferSize(), 4);
        this.buffer.limit(this.totalUploadedBytes);
        if (this.lastPoppedStateIndex == this.drawStates.size() && this.vertices == 0) {
            this.clear();
        }

        ByteBuffer byteBuffer = this.buffer.slice();
        this.buffer.clear();
        return Pair.of(drawState, byteBuffer);
    }

    public void clear() {
        if (this.totalRenderedBytes != this.totalUploadedBytes) {
            LOGGER.warn("Bytes mismatch {} {}", this.totalRenderedBytes, this.totalUploadedBytes);
        }

        this.discard();
    }

    public void discard() {
        this.totalRenderedBytes = 0;
        this.totalUploadedBytes = 0;
        this.nextElementByte = 0;
        this.drawStates.clear();
        this.lastPoppedStateIndex = 0;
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
        private final int indexCount;
        private final VertexFormat.Mode mode;
        private final VertexFormat.IndexType indexType;
        private final boolean indexOnly;
        private final boolean sequentialIndex;

        DrawState(
            VertexFormat format,
            int vertexCount,
            int indexCount,
            VertexFormat.Mode mode,
            VertexFormat.IndexType indexType,
            boolean indexOnly,
            boolean sequentialIndex
        ) {
            this.format = format;
            this.vertexCount = vertexCount;
            this.indexCount = indexCount;
            this.mode = mode;
            this.indexType = indexType;
            this.indexOnly = indexOnly;
            this.sequentialIndex = sequentialIndex;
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

        public int vertexBufferSize() {
            return this.vertexCount * this.format.getVertexSize();
        }

        private int indexBufferSize() {
            return this.sequentialIndex ? 0 : this.indexCount * this.indexType.bytes;
        }

        public int bufferSize() {
            return this.vertexBufferSize() + this.indexBufferSize();
        }

        public boolean indexOnly() {
            return this.indexOnly;
        }

        public boolean sequentialIndex() {
            return this.sequentialIndex;
        }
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

        SortState(VertexFormat.Mode mode, int vertices, @Nullable Vector3f[] sortingPoints, float sortX, float sortY, float sortZ) {
            this.mode = mode;
            this.vertices = vertices;
            this.sortingPoints = sortingPoints;
            this.sortX = sortX;
            this.sortY = sortY;
            this.sortZ = sortZ;
        }
    }
}

