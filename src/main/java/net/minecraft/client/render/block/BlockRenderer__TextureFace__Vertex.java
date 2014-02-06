package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockRenderer__TextureFace__Vertex {
    protected BlockRenderer__SizeData vertex1;
    protected BlockRenderer__SizeData vertex3;
    protected BlockRenderer__SizeData vertex2;
    protected BlockRenderer__SizeData vertex4;

    private BlockRenderer__TextureFace__Vertex(
        BlockRenderer__SizeData var1, BlockRenderer__SizeData var2, BlockRenderer__SizeData var3, BlockRenderer__SizeData var4
    ) {
        this.vertex1 = var1;
        this.vertex3 = var2;
        this.vertex2 = var3;
        this.vertex4 = var4;
    }
}

