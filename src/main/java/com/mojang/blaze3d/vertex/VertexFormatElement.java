package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexFormatElement {
    private final Type type;
    private final Usage usage;
    private final int index;
    private final int count;
    private final int byteSize;

    public VertexFormatElement(int i, Type type, Usage usage, int j) {
        if (this.supportsUsage(i, usage)) {
            this.usage = usage;
            this.type = type;
            this.index = i;
            this.count = j;
            this.byteSize = type.getSize() * this.count;
        } else {
            throw new IllegalStateException("Multiple vertex elements of the same type other than UVs are not supported");
        }
    }

    private boolean supportsUsage(int i, Usage usage) {
        return i == 0 || usage == VertexFormatElement.Usage.UV;
    }

    public final Type getType() {
        return this.type;
    }

    public final Usage getUsage() {
        return this.usage;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getIndex() {
        return this.index;
    }

    public String toString() {
        int var10000 = this.count;
        return "" + var10000 + "," + this.usage.getName() + "," + this.type.getName();
    }

    public final int getByteSize() {
        return this.byteSize;
    }

    public final boolean isPosition() {
        return this.usage == VertexFormatElement.Usage.POSITION;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            VertexFormatElement vertexFormatElement = (VertexFormatElement)object;
            if (this.count != vertexFormatElement.count) {
                return false;
            } else if (this.index != vertexFormatElement.index) {
                return false;
            } else if (this.type != vertexFormatElement.type) {
                return false;
            } else {
                return this.usage == vertexFormatElement.usage;
            }
        } else {
            return false;
        }
    }

    public int hashCode() {
        int i = this.type.hashCode();
        i = 31 * i + this.usage.hashCode();
        i = 31 * i + this.index;
        i = 31 * i + this.count;
        return i;
    }

    public void setupBufferState(int i, long l, int j) {
        this.usage.setupBufferState(this.count, this.type.getGlType(), j, l, this.index, i);
    }

    public void clearBufferState(int i) {
        this.usage.clearBufferState(this.index, i);
    }

    @Environment(EnvType.CLIENT)
    public static enum Usage {
        POSITION("Position", (i, j, k, l, m, n) -> {
            GlStateManager._enableVertexAttribArray(n);
            GlStateManager._vertexAttribPointer(n, i, j, false, k, l);
        }, (i, j) -> {
            GlStateManager._disableVertexAttribArray(j);
        }),
        NORMAL("Normal", (i, j, k, l, m, n) -> {
            GlStateManager._enableVertexAttribArray(n);
            GlStateManager._vertexAttribPointer(n, i, j, true, k, l);
        }, (i, j) -> {
            GlStateManager._disableVertexAttribArray(j);
        }),
        COLOR("Vertex Color", (i, j, k, l, m, n) -> {
            GlStateManager._enableVertexAttribArray(n);
            GlStateManager._vertexAttribPointer(n, i, j, true, k, l);
        }, (i, j) -> {
            GlStateManager._disableVertexAttribArray(j);
        }),
        UV("UV", (i, j, k, l, m, n) -> {
            GlStateManager._enableVertexAttribArray(n);
            if (j == 5126) {
                GlStateManager._vertexAttribPointer(n, i, j, false, k, l);
            } else {
                GlStateManager._vertexAttribIPointer(n, i, j, k, l);
            }

        }, (i, j) -> {
            GlStateManager._disableVertexAttribArray(j);
        }),
        PADDING("Padding", (i, j, k, l, m, n) -> {
        }, (i, j) -> {
        }),
        GENERIC("Generic", (i, j, k, l, m, n) -> {
            GlStateManager._enableVertexAttribArray(n);
            GlStateManager._vertexAttribPointer(n, i, j, false, k, l);
        }, (i, j) -> {
            GlStateManager._disableVertexAttribArray(j);
        });

        private final String name;
        private final SetupState setupState;
        private final ClearState clearState;

        private Usage(String string, SetupState setupState, ClearState clearState) {
            this.name = string;
            this.setupState = setupState;
            this.clearState = clearState;
        }

        void setupBufferState(int i, int j, int k, long l, int m, int n) {
            this.setupState.setupBufferState(i, j, k, l, m, n);
        }

        public void clearBufferState(int i, int j) {
            this.clearState.clearBufferState(i, j);
        }

        public String getName() {
            return this.name;
        }

        @FunctionalInterface
        @Environment(EnvType.CLIENT)
        private interface SetupState {
            void setupBufferState(int var1, int var2, int var3, long var4, int var6, int var7);
        }

        @FunctionalInterface
        @Environment(EnvType.CLIENT)
        private interface ClearState {
            void clearBufferState(int var1, int var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Type {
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

        private Type(int i, String string, int j) {
            this.size = i;
            this.name = string;
            this.glType = j;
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
}

