package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.GraphicsWorkarounds;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;

@Environment(EnvType.CLIENT)
@DontObfuscate
public class VertexFormat {
    public static final int UNKNOWN_ELEMENT = -1;
    private static final boolean USE_STAGING_BUFFER_WORKAROUND = Util.getPlatform() == Util.OS.WINDOWS && Util.isAarch64();
    @Nullable
    private static GpuBuffer UPLOAD_STAGING_BUFFER;
    private final List<VertexFormatElement> elements;
    private final List<String> names;
    private final int vertexSize;
    private final int elementsMask;
    private final int[] offsetsByElement = new int[32];
    @Nullable
    private GpuBuffer immediateDrawVertexBuffer;
    @Nullable
    private GpuBuffer immediateDrawIndexBuffer;

    VertexFormat(List<VertexFormatElement> elements, List<String> names, IntList offsets, int vertexSize) {
        this.elements = elements;
        this.names = names;
        this.vertexSize = vertexSize;
        this.elementsMask = elements.stream().mapToInt(VertexFormatElement::mask).reduce(0, (ix, jx) -> ix | jx);

        for (int i = 0; i < this.offsetsByElement.length; i++) {
            VertexFormatElement vertexFormatElement = VertexFormatElement.byId(i);
            int j = vertexFormatElement != null ? elements.indexOf(vertexFormatElement) : -1;
            this.offsetsByElement[i] = j != -1 ? offsets.getInt(j) : -1;
        }
    }

    public static VertexFormat.Builder builder() {
        return new VertexFormat.Builder();
    }

    @Override
    public String toString() {
        return "VertexFormat" + this.names;
    }

    public int getVertexSize() {
        return this.vertexSize;
    }

    public List<VertexFormatElement> getElements() {
        return this.elements;
    }

    public List<String> getElementAttributeNames() {
        return this.names;
    }

    public int[] getOffsetsByElement() {
        return this.offsetsByElement;
    }

    public int getOffset(VertexFormatElement element) {
        return this.offsetsByElement[element.id()];
    }

    public boolean contains(VertexFormatElement element) {
        return (this.elementsMask & element.mask()) != 0;
    }

    public int getElementsMask() {
        return this.elementsMask;
    }

    public String getElementName(VertexFormatElement element) {
        int i = this.elements.indexOf(element);
        if (i == -1) {
            throw new IllegalArgumentException(element + " is not contained in format");
        } else {
            return this.names.get(i);
        }
    }

    @Override
    public boolean equals(Object other) {
        return this == other
            ? true
            : other instanceof VertexFormat vertexFormat
                && this.elementsMask == vertexFormat.elementsMask
                && this.vertexSize == vertexFormat.vertexSize
                && this.names.equals(vertexFormat.names)
                && Arrays.equals(this.offsetsByElement, vertexFormat.offsetsByElement);
    }

    @Override
    public int hashCode() {
        return this.elementsMask * 31 + Arrays.hashCode(this.offsetsByElement);
    }

    private static GpuBuffer uploadToBuffer(@Nullable GpuBuffer buffer, ByteBuffer data, int usage, Supplier<String> label) {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (buffer == null) {
            buffer = gpuDevice.createBuffer(label, usage, data);
        } else {
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            if (buffer.size() < data.remaining()) {
                buffer.close();
                buffer = gpuDevice.createBuffer(label, usage, data);
            } else {
                commandEncoder.writeToBuffer(buffer.slice(), data);
            }
        }

        return buffer;
    }

    private GpuBuffer uploadToBufferWithWorkaround(@Nullable GpuBuffer buffer, ByteBuffer data, int usage, Supplier<String> label) {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (USE_STAGING_BUFFER_WORKAROUND) {
            if (buffer == null) {
                buffer = gpuDevice.createBuffer(label, usage, data);
            } else {
                CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
                if (buffer.size() < data.remaining()) {
                    buffer.close();
                    buffer = gpuDevice.createBuffer(label, usage, data);
                } else {
                    UPLOAD_STAGING_BUFFER = uploadToBuffer(UPLOAD_STAGING_BUFFER, data, usage, label);
                    commandEncoder.copyToBuffer(UPLOAD_STAGING_BUFFER.slice(0, data.remaining()), buffer.slice(0, data.remaining()));
                }
            }

            return buffer;
        } else if (GraphicsWorkarounds.get(gpuDevice).alwaysCreateFreshImmediateBuffer()) {
            if (buffer != null) {
                buffer.close();
            }

            return gpuDevice.createBuffer(label, usage, data);
        } else {
            return uploadToBuffer(buffer, data, usage, label);
        }
    }

    public GpuBuffer uploadImmediateVertexBuffer(ByteBuffer buffer) {
        this.immediateDrawVertexBuffer = this.uploadToBufferWithWorkaround(
            this.immediateDrawVertexBuffer, buffer, 40, () -> "Immediate vertex buffer for " + this
        );
        return this.immediateDrawVertexBuffer;
    }

    public GpuBuffer uploadImmediateIndexBuffer(ByteBuffer buffer) {
        this.immediateDrawIndexBuffer = this.uploadToBufferWithWorkaround(this.immediateDrawIndexBuffer, buffer, 72, () -> "Immediate index buffer for " + this);
        return this.immediateDrawIndexBuffer;
    }

    @Environment(EnvType.CLIENT)
    @DontObfuscate
    public static class Builder {
        private final ImmutableMap.Builder<String, VertexFormatElement> elements = ImmutableMap.builder();
        private final IntList offsets = new IntArrayList();
        private int offset;

        Builder() {
        }

        public VertexFormat.Builder add(String name, VertexFormatElement element) {
            this.elements.put(name, element);
            this.offsets.add(this.offset);
            this.offset = this.offset + element.byteSize();
            return this;
        }

        public VertexFormat.Builder padding(int padding) {
            this.offset += padding;
            return this;
        }

        public VertexFormat build() {
            ImmutableMap<String, VertexFormatElement> immutableMap = this.elements.buildOrThrow();
            ImmutableList<VertexFormatElement> immutableList = immutableMap.values().asList();
            ImmutableList<String> immutableList2 = immutableMap.keySet().asList();
            return new VertexFormat(immutableList, immutableList2, this.offsets, this.offset);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum IndexType {
        SHORT(2),
        INT(4);

        public final int bytes;

        IndexType(final int bytes) {
            this.bytes = bytes;
        }

        public static VertexFormat.IndexType least(int indexCount) {
            return (indexCount & -65536) != 0 ? INT : SHORT;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Mode {
        LINES(2, 2, false),
        LINE_STRIP(2, 1, true),
        DEBUG_LINES(2, 2, false),
        DEBUG_LINE_STRIP(2, 1, true),
        TRIANGLES(3, 3, false),
        TRIANGLE_STRIP(3, 1, true),
        TRIANGLE_FAN(3, 1, true),
        QUADS(4, 4, false);

        public final int primitiveLength;
        public final int primitiveStride;
        public final boolean connectedPrimitives;

        Mode(final int primitiveLength, final int primitiveStride, final boolean connectedPrimitives) {
            this.primitiveLength = primitiveLength;
            this.primitiveStride = primitiveStride;
            this.connectedPrimitives = connectedPrimitives;
        }

        public int indexCount(int vertices) {
            return switch (this) {
                case LINES, QUADS -> vertices / 4 * 6;
                case LINE_STRIP, DEBUG_LINES, DEBUG_LINE_STRIP, TRIANGLES, TRIANGLE_STRIP, TRIANGLE_FAN -> vertices;
                default -> 0;
            };
        }
    }
}

