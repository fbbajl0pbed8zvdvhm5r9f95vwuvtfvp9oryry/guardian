package net.minecraft.client.render.model.block;

import java.util.Map;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockElement {
    public final Vector3f from;
    public final Vector3f to;
    public final Map faces;
    public final BlockElementRotation rotation;

    public BlockElement(Vector3f var1, Vector3f var2, Map var3, BlockElementRotation var4) {
        this.from = var1;
        this.to = var2;
        this.faces = var3;
        this.rotation = var4;
    }
}

