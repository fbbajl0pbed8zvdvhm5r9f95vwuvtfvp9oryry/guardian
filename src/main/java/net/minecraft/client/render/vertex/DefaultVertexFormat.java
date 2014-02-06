package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultVertexFormat {
    public static final VertexFormat BLOCK = new VertexFormat();
    public static final VertexFormat BLOCK_NORMALS = new VertexFormat();

    static {
        BLOCK.add(new VertexFormatElement(0, 0, 0, 3));
        BLOCK.add(new VertexFormatElement(0, 1, 2, 4));
        BLOCK.add(new VertexFormatElement(0, 0, 3, 2));
        BLOCK.add(new VertexFormatElement(1, 4, 3, 2));
        BLOCK_NORMALS.add(new VertexFormatElement(0, 0, 0, 3));
        BLOCK_NORMALS.add(new VertexFormatElement(0, 1, 2, 4));
        BLOCK_NORMALS.add(new VertexFormatElement(0, 0, 3, 2));
        BLOCK_NORMALS.add(new VertexFormatElement(0, 2, 1, 3));
        BLOCK_NORMALS.add(new VertexFormatElement(0, 2, 6, 1));
    }
}

