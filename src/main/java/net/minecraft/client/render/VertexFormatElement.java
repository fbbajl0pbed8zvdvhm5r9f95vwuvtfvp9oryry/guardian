package net.minecraft.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Represents a singular field within a larger {@link
 * net.minecraft.client.render.VertexFormat vertex format}.
 * 
 * <p>This element comprises a component type, the number of components,
 * and a type that describes how the components should be interpreted.
 */
@Environment(EnvType.CLIENT)
public record VertexFormatElement(int id, int uvIndex, VertexFormatElement.ComponentType type, VertexFormatElement.Usage usage, int count) {
    public static final int field_52106 = 32;
    private static final VertexFormatElement[] ELEMENTS = new VertexFormatElement[32];
    private static final List<VertexFormatElement> ELEMENTS_LIST = new ArrayList<>(32);
    public static final VertexFormatElement POSITION = register(0, 0, VertexFormatElement.ComponentType.FLOAT, VertexFormatElement.Usage.POSITION, 3);
    public static final VertexFormatElement COLOR = register(1, 0, VertexFormatElement.ComponentType.UBYTE, VertexFormatElement.Usage.COLOR, 4);
    public static final VertexFormatElement UV_0 = register(2, 0, VertexFormatElement.ComponentType.FLOAT, VertexFormatElement.Usage.UV, 2);
    public static final VertexFormatElement UV = UV_0;
    public static final VertexFormatElement UV_1 = register(3, 1, VertexFormatElement.ComponentType.SHORT, VertexFormatElement.Usage.UV, 2);
    public static final VertexFormatElement UV_2 = register(4, 2, VertexFormatElement.ComponentType.SHORT, VertexFormatElement.Usage.UV, 2);
    public static final VertexFormatElement NORMAL = register(5, 0, VertexFormatElement.ComponentType.BYTE, VertexFormatElement.Usage.NORMAL, 3);

    public VertexFormatElement {
        if (id < 0 || id >= ELEMENTS.length) {
            throw new IllegalArgumentException("Element ID must be in range [0; " + ELEMENTS.length + ")");
        }

        if (!this.isValidType(uvIndex, usage)) {
            throw new IllegalStateException("Multiple vertex elements of the same type other than UVs are not supported");
        }
    }

    public static VertexFormatElement register(int id, int uvIndex, VertexFormatElement.ComponentType type, VertexFormatElement.Usage usage, int count) {
        VertexFormatElement vertexFormatElement = new VertexFormatElement(id, uvIndex, type, usage, count);
        if (ELEMENTS[id] != null) {
            throw new IllegalArgumentException("Duplicate element registration for: " + id);
        }

        ELEMENTS[id] = vertexFormatElement;
        ELEMENTS_LIST.add(vertexFormatElement);
        return vertexFormatElement;
    }

    private boolean isValidType(int uvIndex, VertexFormatElement.Usage type) {
        return uvIndex == 0 || type == VertexFormatElement.Usage.UV;
    }

    @Override
    public String toString() {
        return this.count + "," + this.usage + "," + this.type + " (" + this.id + ")";
    }

    public int getBit() {
        return 1 << this.id;
    }

    public int getSizeInBytes() {
        return this.type.getByteLength() * this.count;
    }

    @Nullable
    public static VertexFormatElement get(int id) {
        return ELEMENTS[id];
    }

    public static Stream<VertexFormatElement> streamFromMask(int mask) {
        return ELEMENTS_LIST.stream().filter(element -> element != null && (mask & element.getBit()) != 0);
    }

    /**
     * Represents a type of components in an element.
     */
    @Environment(EnvType.CLIENT)
    public enum ComponentType {
        FLOAT(4, "Float"),
        UBYTE(1, "Unsigned Byte"),
        BYTE(1, "Byte"),
        USHORT(2, "Unsigned Short"),
        SHORT(2, "Short"),
        UINT(4, "Unsigned Int"),
        INT(4, "Int");

        private final int byteLength;
        private final String name;

        ComponentType(final int byteLength, final String name) {
            this.byteLength = byteLength;
            this.name = name;
        }

        public int getByteLength() {
            return this.byteLength;
        }

        @Override
        public String toString() {
            return this.name;
        }
    }

    /**
     * Describes how the components should be interpreted.
     */
    @Environment(EnvType.CLIENT)
    public enum Usage {
        POSITION("Position"),
        NORMAL("Normal"),
        COLOR("Vertex Color"),
        UV("UV"),
        GENERIC("Generic");

        private final String name;

        Usage(final String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return this.name;
        }
    }
}

