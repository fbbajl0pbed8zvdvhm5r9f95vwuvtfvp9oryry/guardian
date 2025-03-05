package net.minecraft.client.render;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.RenderBackend;

/**
 * Defines what {@link VertexFormatElement elements} a vertex has.
 */
@Environment(EnvType.CLIENT)
public class VertexFormat {
    public static final int field_52099 = -1;
    private final List<VertexFormatElement> elements;
    private final List<String> names;
    private final int vertexSizeByte;
    private final int requiredMask;
    private final int[] offsetsByElementId = new int[32];
    @Nullable
    private GpuBuffer vertexBuffer;
    @Nullable
    private GpuBuffer indexBuffer;

    VertexFormat(List<VertexFormatElement> elements, List<String> names, IntList offsets, int vertexSizeByte) {
        this.elements = elements;
        this.names = names;
        this.vertexSizeByte = vertexSizeByte;
        this.requiredMask = elements.stream().mapToInt(VertexFormatElement::getBit).reduce(0, (a, b) -> a | b);

        for (int i = 0; i < this.offsetsByElementId.length; i++) {
            VertexFormatElement vertexFormatElement = VertexFormatElement.get(i);
            int j = vertexFormatElement != null ? elements.indexOf(vertexFormatElement) : -1;
            this.offsetsByElementId[i] = j != -1 ? offsets.getInt(j) : -1;
        }
    }

    public static VertexFormat.Builder builder() {
        return new VertexFormat.Builder();
    }

    @Override
    public String toString() {
        return "VertexFormat" + this.names;
    }

    public int getVertexSizeByte() {
        return this.vertexSizeByte;
    }

    public List<VertexFormatElement> getElements() {
        return this.elements;
    }

    public List<String> getAttributeNames() {
        return this.names;
    }

    public int[] getOffsetsByElementId() {
        return this.offsetsByElementId;
    }

    public int getOffset(VertexFormatElement element) {
        return this.offsetsByElementId[element.id()];
    }

    public boolean has(VertexFormatElement element) {
        return (this.requiredMask & element.getBit()) != 0;
    }

    public int getRequiredMask() {
        return this.requiredMask;
    }

    public String getName(VertexFormatElement element) {
        int i = this.elements.indexOf(element);
        if (i == -1) {
            throw new IllegalArgumentException(element + " is not contained in format");
        } else {
            return this.names.get(i);
        }
    }

    @Override
    public boolean equals(Object o) {
        return this == o
            ? true
            : o instanceof VertexFormat vertexFormat
                && this.requiredMask == vertexFormat.requiredMask
                && this.vertexSizeByte == vertexFormat.vertexSizeByte
                && this.names.equals(vertexFormat.names)
                && Arrays.equals(this.offsetsByElementId, vertexFormat.offsetsByElementId);
    }

    @Override
    public int hashCode() {
        return this.requiredMask * 31 + Arrays.hashCode(this.offsetsByElementId);
    }

    public GpuBuffer uploadVertices(ByteBuffer buffer) {
        RenderBackend renderBackend = RenderSystem.getDevice();
        if (this.vertexBuffer == null) {
            this.vertexBuffer = renderBackend.createBuffer(() -> "Immediate vertex buffer for " + this, GlBufferTarget.VERTICES, GlUsage.DYNAMIC_WRITE, buffer);
        } else {
            RenderResourceManager renderResourceManager = renderBackend.getResourceManager();
            if (this.vertexBuffer.getSize() < buffer.remaining()) {
                this.vertexBuffer.close();
                this.vertexBuffer = renderBackend.createBuffer(
                    () -> "Immediate vertex buffer for " + this, GlBufferTarget.VERTICES, GlUsage.DYNAMIC_WRITE, buffer
                );
            } else {
                renderResourceManager.copyDataInto(this.vertexBuffer, buffer, 0);
            }
        }

        return this.vertexBuffer;
    }

    public GpuBuffer uploadIndex(ByteBuffer buffer) {
        RenderBackend renderBackend = RenderSystem.getDevice();
        if (this.indexBuffer == null) {
            this.indexBuffer = RenderSystem.getDevice()
                .createBuffer(() -> "Immediate index buffer for " + this, GlBufferTarget.INDICES, GlUsage.DYNAMIC_WRITE, buffer);
        } else {
            RenderResourceManager renderResourceManager = renderBackend.getResourceManager();
            if (this.indexBuffer.getSize() < buffer.remaining()) {
                this.indexBuffer.close();
                this.indexBuffer = RenderSystem.getDevice()
                    .createBuffer(() -> "Immediate index buffer for " + this, GlBufferTarget.INDICES, GlUsage.DYNAMIC_WRITE, buffer);
            } else {
                renderResourceManager.copyDataInto(this.indexBuffer, buffer, 0);
            }
        }

        return this.indexBuffer;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final ImmutableMap.Builder<String, VertexFormatElement> elements = ImmutableMap.builder();
        private final IntList offsets = new IntArrayList();
        private int currentOffset;

        Builder() {
        }

        public VertexFormat.Builder add(String name, VertexFormatElement element) {
            this.elements.put(name, element);
            this.offsets.add(this.currentOffset);
            this.currentOffset = this.currentOffset + element.getSizeInBytes();
            return this;
        }

        public VertexFormat.Builder skip(int offset) {
            this.currentOffset += offset;
            return this;
        }

        public VertexFormat build() {
            ImmutableMap<String, VertexFormatElement> immutableMap = this.elements.buildOrThrow();
            ImmutableList<VertexFormatElement> immutableList = immutableMap.values().asList();
            ImmutableList<String> immutableList2 = immutableMap.keySet().asList();
            return new VertexFormat(immutableList, immutableList2, this.offsets, this.currentOffset);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum DrawMode {
        LINES(2, 2, false),
        LINE_STRIP(2, 1, true),
        DEBUG_LINES(2, 2, false),
        DEBUG_LINE_STRIP(2, 1, true),
        TRIANGLES(3, 3, false),
        TRIANGLE_STRIP(3, 1, true),
        TRIANGLE_FAN(3, 1, true),
        QUADS(4, 4, false);

        /**
         * The number of vertices needed to form a first shape.
         */
        public final int firstVertexCount;
        /**
         * The number of vertices needed to form an additional shape. In other
         * words, it's {@code firstVertexCount - s} where {@code s} is the number
         * of vertices shared with the previous shape.
         */
        public final int additionalVertexCount;
        /**
         * Whether there are shared vertices in consecutive shapes.
         */
        public final boolean shareVertices;

        DrawMode(final int glMode, final int firstVertexCount, final boolean shareVertices) {
            this.firstVertexCount = glMode;
            this.additionalVertexCount = firstVertexCount;
            this.shareVertices = shareVertices;
        }

        public int getIndexCount(int vertexCount) {
            return switch (this) {
                case LINES, QUADS -> vertexCount / 4 * 6;
                case LINE_STRIP, DEBUG_LINES, DEBUG_LINE_STRIP, TRIANGLES, TRIANGLE_STRIP, TRIANGLE_FAN -> vertexCount;
                default -> 0;
            };
        }
    }

    @Environment(EnvType.CLIENT)
    public enum IndexType {
        SHORT(2),
        INT(4);

        public final int size;

        IndexType(final int glType) {
            this.size = glType;
        }

        /**
         * {@return the smallest type in which {@code indexCount} fits}
         */
        public static VertexFormat.IndexType smallestFor(int indexCount) {
            return (indexCount & -65536) != 0 ? INT : SHORT;
        }
    }
}

