package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexFormatElement {
    private final VertexFormatElement.Type type;
    private final VertexFormatElement.Usage usage;
    private final int index;
    private final int count;
    private final int byteSize;

    public VertexFormatElement(int index, VertexFormatElement.Type type, VertexFormatElement.Usage usage, int count) {
        if (this.supportsUsage(index, usage)) {
            this.usage = usage;
            this.type = type;
            this.index = index;
            this.count = count;
            this.byteSize = type.getSize() * this.count;
        } else {
            throw new IllegalStateException("Multiple vertex elements of the same type other than UVs are not supported");
        }
    }

    private boolean supportsUsage(int index, VertexFormatElement.Usage usage) {
        return index == 0 || usage == VertexFormatElement.Usage.UV;
    }

    public final VertexFormatElement.Type getType() {
        return this.type;
    }

    public final VertexFormatElement.Usage getUsage() {
        return this.usage;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getIndex() {
        return this.index;
    }

    @Override
    public String toString() {
        return this.count + "," + this.usage.getName() + "," + this.type.getName();
    }

    public final int getByteSize() {
        return this.byteSize;
    }

    public final boolean isPosition() {
        return this.usage == VertexFormatElement.Usage.POSITION;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (other != null && this.getClass() == other.getClass()) {
            VertexFormatElement vertexFormatElement = (VertexFormatElement)other;
            if (this.count != vertexFormatElement.count) {
                return false;
            } else if (this.index != vertexFormatElement.index) {
                return false;
            } else {
                return this.type != vertexFormatElement.type ? false : this.usage == vertexFormatElement.usage;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = this.type.hashCode();
        i = 31 * i + this.usage.hashCode();
        i = 31 * i + this.index;
        return 31 * i + this.count;
    }

    public void setupBufferState(int stateIndex, long offset, int stride) {
        this.usage.setupBufferState(this.count, this.type.getGlType(), stride, offset, this.index, stateIndex);
    }

    public void clearBufferState(int elementIndex) {
        this.usage.clearBufferState(this.index, elementIndex);
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        FLOAT(4, "Float", 5126),
        UBYTE(1, "Unsigned Byte", 5121),
        BYTE(1, "Byte", 5120),
        USHORT(2, "Unsigned Short", 5123),
        SHORT(2, "Short", 5122),
        UINT(4, "Unsigned Int", 5125),
        INT(4, "Int", 5124);

        private final int size;
        private final String name;
        private final int glType;

        Type(final int size, final String name, final int glType) {
            this.size = size;
            this.name = name;
            this.glType = glType;
        }

        public int getSize() {
            return this.size;
        }

        public String getName() {
            return this.name;
        }

        public int getGlType() {
            return this.glType;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Usage {
        POSITION("Position", (count, glType, vertexSize, offset, index, stateIndex) -> {
            GlStateManager._enableVertexAttribArray(stateIndex);
            GlStateManager._vertexAttribPointer(stateIndex, count, glType, false, vertexSize, offset);
        }, (index, elementIndex) -> GlStateManager._disableVertexAttribArray(elementIndex)),
        NORMAL("Normal", (count, glType, vertexSize, offset, index, stateIndex) -> {
            GlStateManager._enableVertexAttribArray(stateIndex);
            GlStateManager._vertexAttribPointer(stateIndex, count, glType, true, vertexSize, offset);
        }, (index, elementIndex) -> GlStateManager._disableVertexAttribArray(elementIndex)),
        COLOR("Vertex Color", (count, glType, vertexSize, offset, index, stateIndex) -> {
            GlStateManager._enableVertexAttribArray(stateIndex);
            GlStateManager._vertexAttribPointer(stateIndex, count, glType, true, vertexSize, offset);
        }, (index, elementIndex) -> GlStateManager._disableVertexAttribArray(elementIndex)),
        UV("UV", (count, glType, vertexSize, offset, index, stateIndex) -> {
            GlStateManager._enableVertexAttribArray(stateIndex);
            if (glType == 5126) {
                GlStateManager._vertexAttribPointer(stateIndex, count, glType, false, vertexSize, offset);
            } else {
                GlStateManager._vertexAttribIPointer(stateIndex, count, glType, vertexSize, offset);
            }
        }, (index, elementIndex) -> GlStateManager._disableVertexAttribArray(elementIndex)),
        PADDING("Padding", (count, glType, vertexSize, offset, index, stateIndex) -> {}, (index, elementIndex) -> {}),
        GENERIC("Generic", (count, glType, vertexSize, offset, index, stateIndex) -> {
            GlStateManager._enableVertexAttribArray(stateIndex);
            GlStateManager._vertexAttribPointer(stateIndex, count, glType, false, vertexSize, offset);
        }, (index, elementIndex) -> GlStateManager._disableVertexAttribArray(elementIndex));

        private final String name;
        private final VertexFormatElement.Usage.SetupState setupState;
        private final VertexFormatElement.Usage.ClearState clearState;

        Usage(final String name, final VertexFormatElement.Usage.SetupState setupState, final VertexFormatElement.Usage.ClearState clearState) {
            this.name = name;
            this.setupState = setupState;
            this.clearState = clearState;
        }

        void setupBufferState(int count, int glType, int stride, long offset, int index, int stateIndex) {
            this.setupState.setupBufferState(count, glType, stride, offset, index, stateIndex);
        }

        public void clearBufferState(int index, int elementIndex) {
            this.clearState.clearBufferState(index, elementIndex);
        }

        public String getName() {
            return this.name;
        }

        @FunctionalInterface
        @Environment(EnvType.CLIENT)
        interface ClearState {
            void clearBufferState(int index, int elementIndex);
        }

        @FunctionalInterface
        @Environment(EnvType.CLIENT)
        interface SetupState {
            void setupBufferState(int count, int glType, int stride, long offset, int index, int stateIndex);
        }
    }
}

