package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultVertexFormat {
    public static final VertexFormat BLOCK = new VertexFormat();
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat();

    static {
        BLOCK.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.POSITION, 3));
        BLOCK.add(new VertexFormatElement(0, VertexFormatElement__Type.UBYTE, VertexFormatElement__Usage.COLOR, 4));
        BLOCK.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.UV, 2));
        BLOCK.add(new VertexFormatElement(1, VertexFormatElement__Type.SHORT, VertexFormatElement__Usage.UV, 2));
        BLOCK_NORMALS.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.POSITION, 3));
        BLOCK_NORMALS.add(new VertexFormatElement(0, VertexFormatElement__Type.UBYTE, VertexFormatElement__Usage.COLOR, 4));
        BLOCK_NORMALS.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.UV, 2));
        BLOCK_NORMALS.add(new VertexFormatElement(0, VertexFormatElement__Type.BYTE, VertexFormatElement__Usage.NORMAL, 3));
        BLOCK_NORMALS.add(new VertexFormatElement(0, VertexFormatElement__Type.BYTE, VertexFormatElement__Usage.PADDING, 1));
    }
}

