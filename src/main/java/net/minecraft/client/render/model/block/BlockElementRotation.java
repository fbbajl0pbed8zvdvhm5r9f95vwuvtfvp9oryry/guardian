package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction__Axis;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public class BlockElementRotation {
    public final Vector3f origin;
    public final Direction__Axis axis;
    public final float angle;
    public final boolean rescale;

    public BlockElementRotation(Vector3f var1, Direction__Axis var2, float var3, boolean var4) {
        this.origin = var1;
        this.axis = var2;
        this.angle = var3;
        this.rescale = var4;
    }
}

