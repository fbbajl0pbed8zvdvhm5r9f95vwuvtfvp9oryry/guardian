package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BlockRenderer__BlockFace__Vertex {
    protected int[] data = new int[4];

    private BlockRenderer__BlockFace__Vertex(Direction var1, Direction var2, Direction var3, int var4) {
        this.data[0] = var1.getId();
        this.data[1] = var2.getId();
        this.data[2] = var3.getId();
        this.data[3] = var4;
    }
}

