package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockFace__Vertex {
    public final int x;
    public final int y;
    public final int z;

    private BlockFace__Vertex(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }
}

