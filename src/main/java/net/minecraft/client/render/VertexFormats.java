package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2524;
import net.minecraft.class_2525;

@Environment(EnvType.CLIENT)
public class VertexFormats {
    public static final VertexFormat BLOCK = new VertexFormat();
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat();

    static {
        BLOCK.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.POSITION, 3));
        BLOCK.method_10334(new VertexFormatElement(0, class_2524.UBYTE, class_2525.COLOR, 4));
        BLOCK.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.UV, 2));
        BLOCK.method_10334(new VertexFormatElement(1, class_2524.SHORT, class_2525.UV, 2));
        BLOCK_NORMALS.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.POSITION, 3));
        BLOCK_NORMALS.method_10334(new VertexFormatElement(0, class_2524.UBYTE, class_2525.COLOR, 4));
        BLOCK_NORMALS.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.UV, 2));
        BLOCK_NORMALS.method_10334(new VertexFormatElement(0, class_2524.BYTE, class_2525.NORMAL, 3));
        BLOCK_NORMALS.method_10334(new VertexFormatElement(0, class_2524.BYTE, class_2525.PADDING, 1));
    }
}

