package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public interface class_7775$class_12356 {
    default Vector3fc method_76675(float f, float g, float h) {
        return this.method_76676(new Vector3f(f, g, h));
    }

    Vector3fc method_76676(Vector3fc vector3fc);
}

