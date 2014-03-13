package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class FaceBakery__BlockFace__Vertex {
    protected final int x;
    protected final int y;
    protected final int z;

    private FaceBakery__BlockFace__Vertex(Direction var1, Direction var2, Direction var3) {
        this.x = var1.getId();
        this.y = var2.getId();
        this.z = var3.getId();
    }
}

