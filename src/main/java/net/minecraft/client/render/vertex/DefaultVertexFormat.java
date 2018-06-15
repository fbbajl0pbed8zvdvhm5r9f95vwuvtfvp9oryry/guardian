package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultVertexFormat {
    public static final VertexFormatElement POSITION_ELEMENT = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.POSITION, 3);
    public static final VertexFormatElement COLOR_ELEMENT = new VertexFormatElement(0, VertexFormatElement.Type.UBYTE, VertexFormatElement.Usage.COLOR, 4);
    public static final VertexFormatElement UV0_ELEMENT = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.UV, 2);
    public static final VertexFormatElement UV1_ELEMENT = new VertexFormatElement(1, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.UV, 2);
    public static final VertexFormatElement NORMAL_ELEMENT = new VertexFormatElement(0, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.NORMAL, 3);
    public static final VertexFormatElement PADDING_ELEMENT = new VertexFormatElement(0, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.PADDING, 1);
    public static final VertexFormat BLOCK = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(COLOR_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(UV1_ELEMENT);
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(COLOR_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(NORMAL_ELEMENT)
        .addElement(PADDING_ELEMENT);
    public static final VertexFormat ENTITY = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(NORMAL_ELEMENT)
        .addElement(PADDING_ELEMENT);
    public static final VertexFormat PARTICLE = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(COLOR_ELEMENT)
        .addElement(UV1_ELEMENT);
    public static final VertexFormat POSITION = new VertexFormat().addElement(POSITION_ELEMENT);
    public static final VertexFormat POSITION_COLOR = new VertexFormat().addElement(POSITION_ELEMENT).addElement(COLOR_ELEMENT);
    public static final VertexFormat POSITION_TEX = new VertexFormat().addElement(POSITION_ELEMENT).addElement(UV0_ELEMENT);
    public static final VertexFormat POSITION_NORMAL = new VertexFormat().addElement(POSITION_ELEMENT).addElement(NORMAL_ELEMENT).addElement(PADDING_ELEMENT);
    public static final VertexFormat POSITION_TEX_COLOR = new VertexFormat().addElement(POSITION_ELEMENT).addElement(UV0_ELEMENT).addElement(COLOR_ELEMENT);
    public static final VertexFormat POSITION_TEX_NORMAL = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(NORMAL_ELEMENT)
        .addElement(PADDING_ELEMENT);
    public static final VertexFormat POSITION_TEX2_COLOR = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(UV1_ELEMENT)
        .addElement(COLOR_ELEMENT);
    public static final VertexFormat POSITION_TEX_COLOR_NORMAL = new VertexFormat()
        .addElement(POSITION_ELEMENT)
        .addElement(UV0_ELEMENT)
        .addElement(COLOR_ELEMENT)
        .addElement(NORMAL_ELEMENT)
        .addElement(PADDING_ELEMENT);
}

