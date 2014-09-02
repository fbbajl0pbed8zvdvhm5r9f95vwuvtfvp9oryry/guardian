package net.minecraft.client.render.model.json;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Transformation {
    public static final Transformation DEFAULT = new Transformation(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));
    public final Vector3f field_10969;
    public final Vector3f field_10970;
    public final Vector3f field_10971;

    public Transformation(Vector3f var1, Vector3f var2, Vector3f var3) {
        this.field_10969 = new Vector3f(var1);
        this.field_10970 = new Vector3f(var2);
        this.field_10971 = new Vector3f(var3);
    }
}

