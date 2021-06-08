package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexFormat {
    private final ImmutableList<VertexFormatElement> elements;
    private final ImmutableMap<String, VertexFormatElement> elementMapping;
    private final IntList offsets = new IntArrayList();
    private final int vertexSize;
    private int vertexArrayObject;
    private int vertexBufferObject;
    private int indexBufferObject;

    public VertexFormat(ImmutableMap<String, VertexFormatElement> elementMapping) {
        this.elementMapping = elementMapping;
        this.elements = elementMapping.values().asList();
        int i = 0;

        for (VertexFormatElement vertexFormatElement : elementMapping.values()) {
            this.offsets.add(i);
            i += vertexFormatElement.getByteSize();
        }

        this.vertexSize = i;
    }

    @Override
    public String toString() {
        return "format: "
            + this.elementMapping.size()
            + " elements: "
            + this.elementMapping.entrySet().stream().map(Object::toString).collect(Collectors.joining(" "));
    }

    public int getIntegerSize() {
        return this.getVertexSize() / 4;
    }

    public int getVertexSize() {
        return this.vertexSize;
    }

    public ImmutableList<VertexFormatElement> getElements() {
        return this.elements;
    }

    public ImmutableList<String> getElementAttributeNames() {
        return this.elementMapping.keySet().asList();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other != null && this.getClass() == other.getClass()) {
            VertexFormat vertexFormat = (VertexFormat)other;
            return this.vertexSize != vertexFormat.vertexSize ? false : this.elementMapping.equals(vertexFormat.elementMapping);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.elementMapping.hashCode();
    }

    public void setupBufferState() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::_setupBufferState);
        } else {
            this._setupBufferState();
        }
    }

    private void _setupBufferState() {
        int i = this.getVertexSize();
        List<VertexFormatElement> list = this.getElements();

        for (int j = 0; j < list.size(); j++) {
            list.get(j).setupBufferState(j, this.offsets.getInt(j), i);
        }
    }

    public void clearBufferState() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::_clearBufferState);
        } else {
            this._clearBufferState();
        }
    }

    private void _clearBufferState() {
        ImmutableList<VertexFormatElement> immutableList = this.getElements();

        for (int i = 0; i < immutableList.size(); i++) {
            VertexFormatElement vertexFormatElement = immutableList.get(i);
            vertexFormatElement.clearBufferState(i);
        }
    }

    public int getOrCreateVertexArrayObject() {
        if (this.vertexArrayObject == 0) {
            this.vertexArrayObject = GlStateManager._glGenVertexArrays();
        }

        return this.vertexArrayObject;
    }

    public int getOrCreateVertexBufferObject() {
        if (this.vertexBufferObject == 0) {
            this.vertexBufferObject = GlStateManager._glGenBuffers();
        }

        return this.vertexBufferObject;
    }

    public int getOrCreateIndexBufferObject() {
        if (this.indexBufferObject == 0) {
            this.indexBufferObject = GlStateManager._glGenBuffers();
        }

        return this.indexBufferObject;
    }

    @Environment(EnvType.CLIENT)
    public enum IndexType {
        BYTE(5121, 1),
        SHORT(5123, 2),
        INT(5125, 4);

        public final int asGLType;
        public final int bytes;

        IndexType(int asGLType, int bytes) {
            this.asGLType = asGLType;
            this.bytes = bytes;
        }

        public static VertexFormat.IndexType least(int indexCount) {
            if ((indexCount & -65536) != 0) {
                return INT;
            } else {
                return (indexCount & 0xFF00) != 0 ? SHORT : BYTE;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Mode {
        LINES(4, 2, 2),
        LINE_STRIP(5, 2, 1),
        DEBUG_LINES(1, 2, 2),
        DEBUG_LINE_STRIP(3, 2, 1),
        TRIANGLES(4, 3, 3),
        TRIANGLE_STRIP(5, 3, 1),
        TRIANGLE_FAN(6, 3, 1),
        QUADS(4, 4, 4);

        public final int asGLMode;
        public final int primitiveLength;
        public final int primitiveStride;

        Mode(int asGLMode, int primitiveLength, int primitiveStride) {
            this.asGLMode = asGLMode;
            this.primitiveLength = primitiveLength;
            this.primitiveStride = primitiveStride;
        }

        public int indexCount(int vertices) {
            return switch (this) {
                case LINE_STRIP, DEBUG_LINES, DEBUG_LINE_STRIP, TRIANGLES, TRIANGLE_STRIP, TRIANGLE_FAN -> vertices;
                case LINES, QUADS -> vertices / 4 * 6;
                default -> 0;
            };
        }
    }
}

