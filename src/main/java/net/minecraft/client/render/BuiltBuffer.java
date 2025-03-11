package net.minecraft.client.render;

import com.mojang.blaze3d.systems.VertexSorter;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.BufferAllocator;
import org.apache.commons.lang3.mutable.MutableLong;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class BuiltBuffer implements AutoCloseable {
    private final BufferAllocator.CloseableBuffer buffer;
    @Nullable
    private BufferAllocator.CloseableBuffer sortedBuffer;
    private final BuiltBuffer.DrawParameters drawParameters;

    public BuiltBuffer(BufferAllocator.CloseableBuffer buffer, BuiltBuffer.DrawParameters drawParameters) {
        this.buffer = buffer;
        this.drawParameters = drawParameters;
    }

    private static Vector3f[] collectCentroids(ByteBuffer byteBuffer, int i, VertexFormat vertexFormat) {
        int j = vertexFormat.getOffset(VertexFormatElement.POSITION);
        if (j == -1) {
            throw new IllegalArgumentException("Cannot identify quad centers with no position element");
        }

        FloatBuffer floatBuffer = byteBuffer.asFloatBuffer();
        int k = vertexFormat.getVertexSize() / 4;
        int l = k * 4;
        int m = i / 4;
        Vector3f[] vector3fs = new Vector3f[m];

        for (int n = 0; n < m; n++) {
            int o = n * l + j;
            int p = o + k * 2;
            float f = floatBuffer.get(o + 0);
            float g = floatBuffer.get(o + 1);
            float h = floatBuffer.get(o + 2);
            float q = floatBuffer.get(p + 0);
            float r = floatBuffer.get(p + 1);
            float s = floatBuffer.get(p + 2);
            vector3fs[n] = new Vector3f((f + q) / 2.0F, (g + r) / 2.0F, (h + s) / 2.0F);
        }

        return vector3fs;
    }

    public ByteBuffer getBuffer() {
        return this.buffer.getBuffer();
    }

    @Nullable
    public ByteBuffer getSortedBuffer() {
        return this.sortedBuffer != null ? this.sortedBuffer.getBuffer() : null;
    }

    public BuiltBuffer.DrawParameters getDrawParameters() {
        return this.drawParameters;
    }

    @Nullable
    public BuiltBuffer.SortState sortQuads(BufferAllocator allocator, VertexSorter sorter) {
        if (this.drawParameters.mode() != VertexFormat.DrawMode.QUADS) {
            return null;
        }

        Vector3f[] vector3fs = collectCentroids(this.buffer.getBuffer(), this.drawParameters.vertexCount(), this.drawParameters.format());
        BuiltBuffer.SortState sortState = new BuiltBuffer.SortState(vector3fs, this.drawParameters.indexType());
        this.sortedBuffer = sortState.sortAndStore(allocator, sorter);
        return sortState;
    }

    @Override
    public void close() {
        this.buffer.close();
        if (this.sortedBuffer != null) {
            this.sortedBuffer.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public record DrawParameters(VertexFormat format, int vertexCount, int indexCount, VertexFormat.DrawMode mode, VertexFormat.IndexType indexType) {
    }

    @Environment(EnvType.CLIENT)
    public record SortState(Vector3f[] centroids, VertexFormat.IndexType indexType) {
        @Nullable
        public BufferAllocator.CloseableBuffer sortAndStore(BufferAllocator allocator, VertexSorter sorter) {
            int[] is = sorter.sort(this.centroids);
            long l = allocator.allocate(is.length * 6 * this.indexType.size);
            IntConsumer intConsumer = this.getStorer(l, this.indexType);

            for (int i : is) {
                intConsumer.accept(i * 4 + 0);
                intConsumer.accept(i * 4 + 1);
                intConsumer.accept(i * 4 + 2);
                intConsumer.accept(i * 4 + 2);
                intConsumer.accept(i * 4 + 3);
                intConsumer.accept(i * 4 + 0);
            }

            return allocator.getAllocated();
        }

        private IntConsumer getStorer(long l, VertexFormat.IndexType indexType) {
            MutableLong mutableLong = new MutableLong(l);

            return switch (indexType) {
                case SHORT -> i -> MemoryUtil.memPutShort(mutableLong.getAndAdd(2L), (short)i);
                case INT -> i -> MemoryUtil.memPutInt(mutableLong.getAndAdd(4L), i);
            };
        }
    }
}

