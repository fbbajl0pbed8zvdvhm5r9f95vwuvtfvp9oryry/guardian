package net.minecraft;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
class class_1088$class_12357 implements class_7775$class_12356 {
    private final Interner<Vector3fc> field_64599 = Interners.newStrongInterner();

    @Override
    public Vector3fc method_76676(Vector3fc vector3fc) {
        return this.field_64599.intern(vector3fc);
    }
}

