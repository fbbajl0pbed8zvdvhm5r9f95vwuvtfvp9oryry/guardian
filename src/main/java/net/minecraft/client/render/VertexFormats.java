package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2524;
import net.minecraft.class_2525;

@Environment(EnvType.CLIENT)
public class VertexFormats {
    public static final VertexFormat BLOCK = new VertexFormat();
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat();
    public static final VertexFormatElement POSITION_ELEMENT = new VertexFormatElement(0, class_2524.FLOAT, class_2525.POSITION, 3);
    public static final VertexFormatElement COLOR_ELEMENT = new VertexFormatElement(0, class_2524.UBYTE, class_2525.COLOR, 4);
    public static final VertexFormatElement TEXTURE_FLOAT_ELEMENT = new VertexFormatElement(0, class_2524.FLOAT, class_2525.UV, 2);
    public static final VertexFormatElement TEXTURE_SHORT_ELEMENT = new VertexFormatElement(1, class_2524.SHORT, class_2525.UV, 2);
    public static final VertexFormatElement NORMAL_ELEMENT = new VertexFormatElement(0, class_2524.BYTE, class_2525.NORMAL, 3);
    public static final VertexFormatElement PADDING_ELEMENT = new VertexFormatElement(0, class_2524.BYTE, class_2525.PADDING, 1);

    static {
        BLOCK.method_10334(POSITION_ELEMENT);
        BLOCK.method_10334(COLOR_ELEMENT);
        BLOCK.method_10334(TEXTURE_FLOAT_ELEMENT);
        BLOCK.method_10334(TEXTURE_SHORT_ELEMENT);
        BLOCK_NORMALS.method_10334(POSITION_ELEMENT);
        BLOCK_NORMALS.method_10334(COLOR_ELEMENT);
        BLOCK_NORMALS.method_10334(TEXTURE_FLOAT_ELEMENT);
        BLOCK_NORMALS.method_10334(NORMAL_ELEMENT);
        BLOCK_NORMALS.method_10334(PADDING_ELEMENT);
    }
}

