package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormatElement;

@Environment(EnvType.CLIENT)
public class RealmsDefaultVertexFormat {
    public static final VertexFormat BLOCK = new VertexFormat();
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat();
    public static final VertexFormat ENTITY = new VertexFormat();
    public static final VertexFormat PARTICLE = new VertexFormat();
    public static final VertexFormat POSITION = new VertexFormat();
    public static final VertexFormat POSITION_COLOR = new VertexFormat();
    public static final VertexFormat POSITION_TEX = new VertexFormat();
    public static final VertexFormat POSITION_NORMAL = new VertexFormat();
    public static final VertexFormat POSITION_TEX_COLOR = new VertexFormat();
    public static final VertexFormat POSITION_TEX_NORMAL = new VertexFormat();
    public static final VertexFormat POSITION_TEX2_COLOR = new VertexFormat();
    public static final VertexFormat POSITION_TEX_COLOR_NORMAL = new VertexFormat();
    public static final VertexFormatElement ELEMENT_POSITION = new VertexFormatElement(
        0, VertexFormatElement.Format.FLOAT, VertexFormatElement.Type.POSITION, 3
    );
    public static final VertexFormatElement ELEMENT_COLOR = new VertexFormatElement(
        0, VertexFormatElement.Format.UNSIGNED_BYTE, VertexFormatElement.Type.COLOR, 4
    );
    public static final VertexFormatElement ELEMENT_UV0 = new VertexFormatElement(0, VertexFormatElement.Format.FLOAT, VertexFormatElement.Type.UV, 2);
    public static final VertexFormatElement ELEMENT_UV1 = new VertexFormatElement(1, VertexFormatElement.Format.SHORT, VertexFormatElement.Type.UV, 2);
    public static final VertexFormatElement ELEMENT_NORMAL = new VertexFormatElement(0, VertexFormatElement.Format.BYTE, VertexFormatElement.Type.NORMAL, 3);
    public static final VertexFormatElement ELEMENT_PADDING = new VertexFormatElement(0, VertexFormatElement.Format.BYTE, VertexFormatElement.Type.PADDING, 1);

    static {
        BLOCK.addElement(ELEMENT_POSITION);
        BLOCK.addElement(ELEMENT_COLOR);
        BLOCK.addElement(ELEMENT_UV0);
        BLOCK.addElement(ELEMENT_UV1);
        BLOCK_NORMALS.addElement(ELEMENT_POSITION);
        BLOCK_NORMALS.addElement(ELEMENT_COLOR);
        BLOCK_NORMALS.addElement(ELEMENT_UV0);
        BLOCK_NORMALS.addElement(ELEMENT_NORMAL);
        BLOCK_NORMALS.addElement(ELEMENT_PADDING);
        ENTITY.addElement(ELEMENT_POSITION);
        ENTITY.addElement(ELEMENT_UV0);
        ENTITY.addElement(ELEMENT_NORMAL);
        ENTITY.addElement(ELEMENT_PADDING);
        PARTICLE.addElement(ELEMENT_POSITION);
        PARTICLE.addElement(ELEMENT_UV0);
        PARTICLE.addElement(ELEMENT_COLOR);
        PARTICLE.addElement(ELEMENT_UV1);
        POSITION.addElement(ELEMENT_POSITION);
        POSITION_COLOR.addElement(ELEMENT_POSITION);
        POSITION_COLOR.addElement(ELEMENT_COLOR);
        POSITION_TEX.addElement(ELEMENT_POSITION);
        POSITION_TEX.addElement(ELEMENT_UV0);
        POSITION_NORMAL.addElement(ELEMENT_POSITION);
        POSITION_NORMAL.addElement(ELEMENT_NORMAL);
        POSITION_NORMAL.addElement(ELEMENT_PADDING);
        POSITION_TEX_COLOR.addElement(ELEMENT_POSITION);
        POSITION_TEX_COLOR.addElement(ELEMENT_UV0);
        POSITION_TEX_COLOR.addElement(ELEMENT_COLOR);
        POSITION_TEX_NORMAL.addElement(ELEMENT_POSITION);
        POSITION_TEX_NORMAL.addElement(ELEMENT_UV0);
        POSITION_TEX_NORMAL.addElement(ELEMENT_NORMAL);
        POSITION_TEX_NORMAL.addElement(ELEMENT_PADDING);
        POSITION_TEX2_COLOR.addElement(ELEMENT_POSITION);
        POSITION_TEX2_COLOR.addElement(ELEMENT_UV0);
        POSITION_TEX2_COLOR.addElement(ELEMENT_UV1);
        POSITION_TEX2_COLOR.addElement(ELEMENT_COLOR);
        POSITION_TEX_COLOR_NORMAL.addElement(ELEMENT_POSITION);
        POSITION_TEX_COLOR_NORMAL.addElement(ELEMENT_UV0);
        POSITION_TEX_COLOR_NORMAL.addElement(ELEMENT_COLOR);
        POSITION_TEX_COLOR_NORMAL.addElement(ELEMENT_NORMAL);
        POSITION_TEX_COLOR_NORMAL.addElement(ELEMENT_PADDING);
    }
}

