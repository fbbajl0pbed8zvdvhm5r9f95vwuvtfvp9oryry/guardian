package net.minecraft.client.render.model.json;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public class ModelRotation {
    public final Vector3f rotation;
    public final class_2558 field_10922;
    public final float angle;
    public final boolean rescale;

    public ModelRotation(Vector3f var1, class_2558 var2, float var3, boolean var4) {
        this.rotation = var1;
        this.field_10922 = var2;
        this.angle = var3;
        this.rescale = var4;
    }
}

