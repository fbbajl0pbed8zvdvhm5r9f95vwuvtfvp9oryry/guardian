package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormat;
import net.minecraft.client.render.vertex.VertexFormatElement;

@Environment(EnvType.CLIENT)
public class RealmsDefaultVertexFormat {
    public static final RealmsVertexFormat BLOCK = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat BLOCK_NORMALS = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat ENTITY = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat PARTICLE = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_COLOR = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_TEX = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_NORMAL = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_TEX_COLOR = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_TEX_NORMAL = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_TEX2_COLOR = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormat POSITION_TEX_COLOR_NORMAL = new RealmsVertexFormat(new VertexFormat());
    public static final RealmsVertexFormatElement POSITION_ELEMENT = new RealmsVertexFormatElement(
        new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.POSITION, 3)
    );
    public static final RealmsVertexFormatElement COLOR_ELEMENT = new RealmsVertexFormatElement(
        new VertexFormatElement(0, VertexFormatElement.Type.UBYTE, VertexFormatElement.Usage.COLOR, 4)
    );
    public static final RealmsVertexFormatElement UV0_ELEMENT = new RealmsVertexFormatElement(
        new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.UV, 2)
    );
    public static final RealmsVertexFormatElement UV1_ELEMENT = new RealmsVertexFormatElement(
        new VertexFormatElement(1, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.UV, 2)
    );
    public static final RealmsVertexFormatElement NORMAL_ELEMENT = new RealmsVertexFormatElement(
        new VertexFormatElement(0, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.NORMAL, 3)
    );
    public static final RealmsVertexFormatElement PADDING_ELEMENT = new RealmsVertexFormatElement(
        new VertexFormatElement(0, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.PADDING, 1)
    );

    static {
        BLOCK.addElement(POSITION_ELEMENT);
        BLOCK.addElement(COLOR_ELEMENT);
        BLOCK.addElement(UV0_ELEMENT);
        BLOCK.addElement(UV1_ELEMENT);
        BLOCK_NORMALS.addElement(POSITION_ELEMENT);
        BLOCK_NORMALS.addElement(COLOR_ELEMENT);
        BLOCK_NORMALS.addElement(UV0_ELEMENT);
        BLOCK_NORMALS.addElement(NORMAL_ELEMENT);
        BLOCK_NORMALS.addElement(PADDING_ELEMENT);
        ENTITY.addElement(POSITION_ELEMENT);
        ENTITY.addElement(UV0_ELEMENT);
        ENTITY.addElement(NORMAL_ELEMENT);
        ENTITY.addElement(PADDING_ELEMENT);
        PARTICLE.addElement(POSITION_ELEMENT);
        PARTICLE.addElement(UV0_ELEMENT);
        PARTICLE.addElement(COLOR_ELEMENT);
        PARTICLE.addElement(UV1_ELEMENT);
        POSITION.addElement(POSITION_ELEMENT);
        POSITION_COLOR.addElement(POSITION_ELEMENT);
        POSITION_COLOR.addElement(COLOR_ELEMENT);
        POSITION_TEX.addElement(POSITION_ELEMENT);
        POSITION_TEX.addElement(UV0_ELEMENT);
        POSITION_NORMAL.addElement(POSITION_ELEMENT);
        POSITION_NORMAL.addElement(NORMAL_ELEMENT);
        POSITION_NORMAL.addElement(PADDING_ELEMENT);
        POSITION_TEX_COLOR.addElement(POSITION_ELEMENT);
        POSITION_TEX_COLOR.addElement(UV0_ELEMENT);
        POSITION_TEX_COLOR.addElement(COLOR_ELEMENT);
        POSITION_TEX_NORMAL.addElement(POSITION_ELEMENT);
        POSITION_TEX_NORMAL.addElement(UV0_ELEMENT);
        POSITION_TEX_NORMAL.addElement(NORMAL_ELEMENT);
        POSITION_TEX_NORMAL.addElement(PADDING_ELEMENT);
        POSITION_TEX2_COLOR.addElement(POSITION_ELEMENT);
        POSITION_TEX2_COLOR.addElement(UV0_ELEMENT);
        POSITION_TEX2_COLOR.addElement(UV1_ELEMENT);
        POSITION_TEX2_COLOR.addElement(COLOR_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.addElement(POSITION_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.addElement(UV0_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.addElement(COLOR_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.addElement(NORMAL_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.addElement(PADDING_ELEMENT);
    }
}

