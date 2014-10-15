package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public class ModelTransformation {
    public static final ModelTransformation NONE = new ModelTransformation(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));
    public final Vector3f rotation;
    public final Vector3f translation;
    public final Vector3f scale;

    public ModelTransformation(Vector3f var1, Vector3f var2, Vector3f var3) {
        this.rotation = new Vector3f(var1);
        this.translation = new Vector3f(var2);
        this.scale = new Vector3f(var3);
    }
}

