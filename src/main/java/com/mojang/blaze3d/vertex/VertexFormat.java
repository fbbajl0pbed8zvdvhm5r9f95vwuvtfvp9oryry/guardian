package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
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
    private final IntList offsets = new IntArrayList();
    private final int vertexSize;

    public VertexFormat(ImmutableList<VertexFormatElement> immutableList) {
        this.elements = immutableList;
        int i = 0;

        VertexFormatElement vertexFormatElement;
        for(UnmodifiableIterator var3 = immutableList.iterator(); var3.hasNext(); i += vertexFormatElement.getByteSize()) {
            vertexFormatElement = (VertexFormatElement)var3.next();
            this.offsets.add(i);
        }

        this.vertexSize = i;
    }

    public String toString() {
        return "format: " + this.elements.size() + " elements: " + (String)this.elements.stream().map(Object::toString).collect(Collectors.joining(" "));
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

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            VertexFormat vertexFormat = (VertexFormat)object;
            return this.vertexSize != vertexFormat.vertexSize ? false : this.elements.equals(vertexFormat.elements);
        } else {
            return false;
        }
    }

    public int hashCode() {
        return this.elements.hashCode();
    }

    public void setupBufferState(long l) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> {
                this.setupBufferState(l);
            });
        } else {
            int i = this.getVertexSize();
            List<VertexFormatElement> list = this.getElements();

            for(int j = 0; j < list.size(); ++j) {
                ((VertexFormatElement)list.get(j)).setupBufferState(l + (long)this.offsets.getInt(j), i);
            }

        }
    }

    public void clearBufferState() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::clearBufferState);
        } else {
            UnmodifiableIterator var1 = this.getElements().iterator();

            while(var1.hasNext()) {
                VertexFormatElement vertexFormatElement = (VertexFormatElement)var1.next();
                vertexFormatElement.clearBufferState();
            }

        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode {
        LINES(1, 2, 2),
        LINE_STRIP(3, 2, 1),
        TRIANGLES(4, 3, 3),
        TRIANGLE_STRIP(5, 3, 1),
        TRIANGLE_FAN(6, 3, 1),
        QUADS(4, 4, 4);

        public final int asGLMode;
        public final int primitiveLength;
        public final int primitiveStride;

        private Mode(int i, int j, int k) {
            this.asGLMode = i;
            this.primitiveLength = j;
            this.primitiveStride = k;
        }

        public int indexCount(int i) {
            int l;
            switch (this) {
                case LINES:
                case LINE_STRIP:
                case TRIANGLES:
                case TRIANGLE_STRIP:
                case TRIANGLE_FAN:
                    l = i;
                    break;
                case QUADS:
                    l = i / 4 * 6;
                    break;
                default:
                    l = 0;
            }

            return l;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum IndexType {
        BYTE(5121, 1),
        SHORT(5123, 2),
        INT(5125, 4);

        public final int asGLType;
        public final int bytes;

        private IndexType(int i, int j) {
            this.asGLType = i;
            this.bytes = j;
        }

        public static IndexType least(int i) {
            if ((i & -65536) != 0) {
                return INT;
            } else {
                return (i & '\uff00') != 0 ? SHORT : BYTE;
            }
        }
    }
}

