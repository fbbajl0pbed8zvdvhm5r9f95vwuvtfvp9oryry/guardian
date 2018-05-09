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
        BLOCK.m_05115759(POSITION_ELEMENT);
        BLOCK.m_05115759(COLOR_ELEMENT);
        BLOCK.m_05115759(UV0_ELEMENT);
        BLOCK.m_05115759(UV1_ELEMENT);
        BLOCK_NORMALS.m_05115759(POSITION_ELEMENT);
        BLOCK_NORMALS.m_05115759(COLOR_ELEMENT);
        BLOCK_NORMALS.m_05115759(UV0_ELEMENT);
        BLOCK_NORMALS.m_05115759(NORMAL_ELEMENT);
        BLOCK_NORMALS.m_05115759(PADDING_ELEMENT);
        ENTITY.m_05115759(POSITION_ELEMENT);
        ENTITY.m_05115759(UV0_ELEMENT);
        ENTITY.m_05115759(NORMAL_ELEMENT);
        ENTITY.m_05115759(PADDING_ELEMENT);
        PARTICLE.m_05115759(POSITION_ELEMENT);
        PARTICLE.m_05115759(UV0_ELEMENT);
        PARTICLE.m_05115759(COLOR_ELEMENT);
        PARTICLE.m_05115759(UV1_ELEMENT);
        POSITION.m_05115759(POSITION_ELEMENT);
        POSITION_COLOR.m_05115759(POSITION_ELEMENT);
        POSITION_COLOR.m_05115759(COLOR_ELEMENT);
        POSITION_TEX.m_05115759(POSITION_ELEMENT);
        POSITION_TEX.m_05115759(UV0_ELEMENT);
        POSITION_NORMAL.m_05115759(POSITION_ELEMENT);
        POSITION_NORMAL.m_05115759(NORMAL_ELEMENT);
        POSITION_NORMAL.m_05115759(PADDING_ELEMENT);
        POSITION_TEX_COLOR.m_05115759(POSITION_ELEMENT);
        POSITION_TEX_COLOR.m_05115759(UV0_ELEMENT);
        POSITION_TEX_COLOR.m_05115759(COLOR_ELEMENT);
        POSITION_TEX_NORMAL.m_05115759(POSITION_ELEMENT);
        POSITION_TEX_NORMAL.m_05115759(UV0_ELEMENT);
        POSITION_TEX_NORMAL.m_05115759(NORMAL_ELEMENT);
        POSITION_TEX_NORMAL.m_05115759(PADDING_ELEMENT);
        POSITION_TEX2_COLOR.m_05115759(POSITION_ELEMENT);
        POSITION_TEX2_COLOR.m_05115759(UV0_ELEMENT);
        POSITION_TEX2_COLOR.m_05115759(UV1_ELEMENT);
        POSITION_TEX2_COLOR.m_05115759(COLOR_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.m_05115759(POSITION_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.m_05115759(UV0_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.m_05115759(COLOR_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.m_05115759(NORMAL_ELEMENT);
        POSITION_TEX_COLOR_NORMAL.m_05115759(PADDING_ELEMENT);
    }
}

