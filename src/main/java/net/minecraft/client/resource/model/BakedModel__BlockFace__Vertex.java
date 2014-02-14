package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedModel__BlockFace__Vertex {
    protected int x;
    protected int y;
    protected int z;

    private BakedModel__BlockFace__Vertex(Direction var1, Direction var2, Direction var3) {
        this.x = var1.getId();
        this.y = var2.getId();
        this.z = var3.getId();
    }
}

