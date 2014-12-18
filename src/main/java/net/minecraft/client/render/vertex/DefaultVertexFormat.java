package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultVertexFormat {
    public static final VertexFormat BLOCK = new VertexFormat();
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat();
    public static final VertexFormatElement POSITION_ELEMENT = new VertexFormatElement(
        0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.POSITION, 3
    );
    public static final VertexFormatElement COLOR_ELEMENT = new VertexFormatElement(0, VertexFormatElement__Type.UBYTE, VertexFormatElement__Usage.COLOR, 4);
    public static final VertexFormatElement UV0_ELEMENT = new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.UV, 2);
    public static final VertexFormatElement UV1_ELEMENT = new VertexFormatElement(1, VertexFormatElement__Type.SHORT, VertexFormatElement__Usage.UV, 2);
    public static final VertexFormatElement NORMAL_ELEMENT = new VertexFormatElement(0, VertexFormatElement__Type.BYTE, VertexFormatElement__Usage.NORMAL, 3);
    public static final VertexFormatElement PADDING_ELEMENT = new VertexFormatElement(0, VertexFormatElement__Type.BYTE, VertexFormatElement__Usage.PADDING, 1);

    static {
        BLOCK.add(POSITION_ELEMENT);
        BLOCK.add(COLOR_ELEMENT);
        BLOCK.add(UV0_ELEMENT);
        BLOCK.add(UV1_ELEMENT);
        BLOCK_NORMALS.add(POSITION_ELEMENT);
        BLOCK_NORMALS.add(COLOR_ELEMENT);
        BLOCK_NORMALS.add(UV0_ELEMENT);
        BLOCK_NORMALS.add(NORMAL_ELEMENT);
        BLOCK_NORMALS.add(PADDING_ELEMENT);
    }
}

